package kz.team.gymplanner.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import java.io.File
import kotlinx.coroutines.launch
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Тіркелу кезіндегі сурет. onPick(null) - таңдалған файл сурет болып ашылмады. */
@Composable
fun PhotoField(
    login: String,
    photo: String?,
    problem: Boolean,
    busy: Boolean,
    onPick: (String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val now by rememberUpdatedState(photo)
    val picker =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            if (uri != null)
                scope.launch {
                    val copy = copyPhoto(context, uri)
                    if (copy != null) now?.let { File(it).delete() }
                    onPick(copy)
                }
        }
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(!busy, role = Role.Button) {
                picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            }
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (photo != null) Avatar(login, photo, 72.dp) else NoPhoto()
        Column(Modifier.padding(start = 14.dp)) {
            Text(
                if (photo == null) tr("Сурет қосу", "Добавить фото", "Add a photo")
                else tr("Суретті ауыстыру", "Сменить фото", "Change photo"),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            if (problem) Problem(AuthError.PHOTO)
            else if (photo == null)
                Soft(
                    tr("міндетті емес", "по желанию", "optional"),
                    style = MaterialTheme.typography.bodySmall,
                )
        }
    }
}

@Composable
private fun NoPhoto() =
    Box(
        Modifier.size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, GlowGradient, CircleShape),
        Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_photo),
            null,
            Modifier.size(28.dp),
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

/** Осы телефондағы аккаунттар: басылғанының логині өзі жазылады */
@Composable
fun KnownAccounts(known: List<Account>, login: String, busy: Boolean, onPick: (String) -> Unit) =
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        Arrangement.spacedBy(8.dp),
    ) {
        known.forEach { a ->
            Column(
                Modifier.width(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(!busy, role = Role.Button) { onPick(a.login) }
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Avatar(
                    a.login,
                    a.photo,
                    60.dp,
                    if (cleanLogin(login) == a.login)
                        Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .padding(5.dp)
                    else Modifier,
                )
                Text(
                    a.login,
                    Modifier.padding(top = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }

@Composable
fun LoginField(login: String, busy: Boolean, error: AuthError?, onChange: (String) -> Unit) {
    val problem = error.takeIf { it == AuthError.LOGIN || it == AuthError.TAKEN }
    OutlinedTextField(
        login,
        { if (!busy) onChange(it.take(30)) },
        Modifier.fillMaxWidth(),
        label = { Text(tr("Логин", "Логин", "Login")) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(painterResource(R.drawable.ic_person), null) },
        isError = problem != null,
        supportingText = problem?.let { { Problem(it) } },
        keyboardOptions =
            KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next,
            ),
    )
}

/**
 * busy кезінде өріс өшірілмейді, тек өзгермейді: өшсе, фокус «Артқа» батырмасына көшіп, Enter соны
 * басып жіберер еді
 */
@Composable
fun PasswordField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    busy: Boolean,
    action: ImeAction,
    problem: AuthError?,
    onDone: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    OutlinedTextField(
        value,
        { if (!busy) onChange(it.take(64)) },
        Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        isError = problem != null,
        leadingIcon = { Icon(painterResource(R.drawable.ic_lock), null) },
        supportingText = problem?.let { { Problem(it) } },
        visualTransformation =
            if (open) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions =
            KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Password,
                imeAction = action,
            ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        trailingIcon = {
            IconButton({ open = !open }, Modifier.focusProperties { canFocus = false }) {
                Icon(
                    painterResource(if (open) R.drawable.ic_eye_off else R.drawable.ic_eye),
                    if (open) tr("Парольді жасыру", "Скрыть пароль", "Hide password")
                    else tr("Парольді көрсету", "Показать пароль", "Show password"),
                )
            }
        },
    )
}

/** Қате жазуы: экраннан тыс жерде шықса, бет өзі соған жылжиды */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Problem(error: AuthError) {
    val place = remember { BringIntoViewRequester() }
    LaunchedEffect(error) { place.bringIntoView() }
    Text(
        error.text(),
        Modifier.bringIntoViewRequester(place),
        MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Кіру мен тіл таңдау экрандарының жоғарғы суреті: логотип және қызыл-көк жарықтағы екі спортшы */
@Composable
fun Hero(modifier: Modifier = Modifier) {
    val height = (LocalConfiguration.current.screenHeightDp * 0.34f).coerceIn(190f, 290f).dp
    Box(
        modifier.fillMaxWidth().height(height).drawBehind {
            glow(Accent, 0.24f)
            glow(Sky, 0.78f)
        }
    ) {
        Image(
            painterResource(R.drawable.hero),
            null,
            Modifier.fillMaxSize().padding(top = 46.dp),
            Alignment.BottomCenter,
        )
        Box(Modifier.fillMaxWidth().height(64.dp), Alignment.Center) {
            Wordmark(Modifier.height(20.dp))
        }
    }
}

/** Суреттің артындағы дөңгелек жарық. x - көлденеңінен орны, 0..1 */
private fun DrawScope.glow(color: Color, x: Float) {
    val at = Offset(size.width * x, size.height * 0.56f)
    val r = size.height * 0.62f
    val light = color.copy(alpha = if (dark) 0.42f else 0.26f)
    drawCircle(Brush.radialGradient(listOf(light, Color.Transparent), at, r), r, at)
}
