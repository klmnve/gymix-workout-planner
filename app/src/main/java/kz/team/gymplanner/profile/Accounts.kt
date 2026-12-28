package kz.team.gymplanner.profile

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.security.*
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kz.team.gymplanner.core.*

/**
 * Осы телефондағы аккаунт. Парольдің өзі сақталмайды, тек тұздалған хеші. Сервер жоқ, сондықтан
 * басқа телефоннан кіруге болмайды.
 */
data class Account(
    val id: Int,
    val login: String,
    val salt: String,
    val hash: String,
    val rounds: Int,
    val photo: String? = null,
)

const val HASH_ROUNDS = 120_000

const val MIN_PASSWORD = 6

fun cleanLogin(s: String) = s.trim().lowercase()

fun loginOk(s: String) = cleanLogin(s).let { it.length in 3..30 && it.none(Char::isWhitespace) }

fun newSalt(): String =
    Base64.getEncoder().encodeToString(ByteArray(16).also { SecureRandom().nextBytes(it) })

fun hashPassword(password: String, salt: String, rounds: Int = HASH_ROUNDS): String {
    val spec = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), rounds, 256)
    return Base64.getEncoder()
        .encodeToString(
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        )
}

fun Account.accepts(password: String) =
    MessageDigest.isEqual(hashPassword(password, salt, rounds).toByteArray(), hash.toByteArray())

/**
 * Аккаунттар тізімі. Әр аккаунттың өз базасы мен өз сауалнамасы бар. Нөмірі 1 аккаунт бұрынғы
 * файлдарды (gym.db, app) пайдаланады: тіркелу қосылғанға дейінгі жаттығулар соған өтеді.
 */
object Accounts {
    /** null - ешкім кірмеген */
    val current = MutableStateFlow<Account?>(null)

    private fun file(context: Context) = context.getSharedPreferences("accounts", 0)

    fun all(context: Context): List<Account> =
        file(context).getString("list", null)?.let {
            Gson().fromJson(it, object : TypeToken<List<Account>>() {}.type)
        } ?: emptyList()

    fun load(context: Context) {
        val id = file(context).getInt("current", 0)
        current.value = all(context).firstOrNull { it.id == id }
    }

    private fun id(context: Context) = file(context).getInt("current", 0).coerceAtLeast(1)

    fun databaseName(context: Context) = id(context).let { if (it == 1) "gym.db" else "gym_$it.db" }

    fun settingsName(context: Context) = id(context).let { if (it == 1) "app" else "user_$it" }

    /** Аккаунттар бар, бірақ ешкім кірмеген: ескерту жіберілмейді */
    fun signedOut(context: Context) =
        file(context).getInt("current", 0) == 0 && all(context).isNotEmpty()

    /** Тіркелуге дейін жиналған дерек бар ма */
    fun hasOldData(context: Context) =
        all(context).isEmpty() && context.getSharedPreferences("app", 0).contains("name")

    /** false - бұл логин бос емес */
    suspend fun register(
        context: Context,
        login: String,
        password: String,
        photo: String?,
    ): Boolean {
        val salt = newSalt()
        val hash = withContext(Dispatchers.Default) { hashPassword(password, salt) }
        val list = all(context)
        if (list.any { it.login == cleanLogin(login) }) return false
        val account =
            Account(
                (list.maxOfOrNull { it.id } ?: 0) + 1,
                cleanLogin(login),
                salt,
                hash,
                HASH_ROUNDS,
                photo,
            )
        save(context, list + account)
        enter(context, account)
        return true
    }

    /** false - логин не пароль қате */
    suspend fun signIn(context: Context, login: String, password: String): Boolean {
        val account = all(context).firstOrNull { it.login == cleanLogin(login) } ?: return false
        if (!withContext(Dispatchers.Default) { account.accepts(password) }) return false
        enter(context, account)
        return true
    }

    /** false - қазіргі пароль қате */
    suspend fun changePassword(context: Context, old: String, new: String): Boolean {
        val account = current.value ?: return false
        val now =
            withContext(Dispatchers.Default) {
                if (!account.accepts(old)) null
                else
                    newSalt().let {
                        account.copy(salt = it, hash = hashPassword(new, it), rounds = HASH_ROUNDS)
                    }
            } ?: return false
        replace(context, now)
        return true
    }

    fun signOut(context: Context) {
        file(context).edit().putInt("current", 0).commit()
        current.value = null
    }

    fun setPhoto(context: Context, photo: String) {
        val old = current.value ?: return
        replace(context, old.copy(photo = photo))
        old.photo?.let { File(it).delete() }
    }

    private fun replace(context: Context, now: Account) {
        save(context, all(context).map { if (it.id == now.id) now else it })
        current.value = now
    }

    private fun save(context: Context, list: List<Account>) {
        file(context).edit().putString("list", Gson().toJson(list)).commit()
    }

    private fun enter(context: Context, account: Account) {
        file(context).edit().putInt("current", account.id).commit()
        ProfileStore.load(context) // алдымен сауалнамасы, содан кейін экран ауысады
        current.value = account
    }
}
