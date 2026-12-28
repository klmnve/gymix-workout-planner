package kz.team.gymplanner.workout

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*

/** Келесі сөздің нөмірі: мақсаттың сөздері кезекпен шығады, қатар қайталанбайды */
fun nextQuote(context: Context, goal: String): Int {
    val prefs = context.getSharedPreferences("app", 0)
    val i = (prefs.getInt("quote_$goal", -1) + 1) % quotesFor(goal).size
    prefs.edit().putInt("quote_$goal", i).apply()
    return i
}

/** Жаттығу басталғанда бір рет шығады */
@Composable
fun QuoteDialog(goal: String, number: Int, onClose: () -> Unit) {
    val list = quotesFor(goal)
    val q = list[number % list.size]
    Dialog(onClose) {
        HomeCard {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(6.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text(
                        "“",
                        Modifier.height(44.dp),
                        style =
                            TextStyle(
                                brush = GlowGradient,
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Serif,
                                lineHeight = 72.sp,
                            ),
                    )
                    Art(R.drawable.art_flame, 84.dp)
                }
                Text(
                    q.text.here(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    q.author.here(),
                    Modifier.padding(top = 16.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    q.source.here(),
                    Modifier.padding(top = 2.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                GoalChip(goal)
                BrandButton(
                    tr("Бастадық!", "Поехали!", "Let's go!"),
                    Modifier.padding(top = 16.dp),
                    onClick = onClose,
                )
            }
        }
    }
}
