package kz.team.gymplanner.plan

import java.util.concurrent.TimeUnit
import kz.team.gymplanner.core.Exercise
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// Wger жауабының құрылымы. Сервер кез келген жолды жібермей қоюы мүмкін, сондықтан олар null
// болады.

class WgerPage(val count: Int?, val next: String?, val results: List<WgerExercise>?)

class WgerExercise(
    val id: Int,
    val muscles: List<WgerName>?,
    val equipment: List<WgerName>?,
    val images: List<WgerImage>?,
    val translations: List<WgerTranslation>?,
)

class WgerName(val id: Int, val name: String?, val name_en: String?)

class WgerImage(val image: String?)

class WgerTranslation(val language: Int, val name: String?, val description: String?)

interface WgerApi {
    /** https://wger.de/api/v2/exerciseinfo/?limit=100&offset=0 */
    @GET("api/v2/exerciseinfo/")
    suspend fun exercises(@Query("limit") limit: Int, @Query("offset") offset: Int): WgerPage
}

/** Сервер 10 секундта жауап бермесе, күту тоқтап, экранға қатенің себебі шығады */
fun createWgerApi(baseUrl: String = "https://wger.de/"): WgerApi =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WgerApi::class.java)

private const val ENGLISH = 2
private val tags = Regex("<[^>]*>")

/** Ағылшынша атауы жоқ жаттығу алынбайды (null) */
fun WgerExercise.toExercise(): Exercise? {
    val text = translations?.firstOrNull { it.language == ENGLISH } ?: return null
    val name =
        text.name?.trim().orEmpty().ifEmpty {
            return null
        }
    return Exercise(
        id,
        name,
        text.description.orEmpty().replace(tags, "").trim(),
        images?.firstOrNull()?.image,
    )
}
