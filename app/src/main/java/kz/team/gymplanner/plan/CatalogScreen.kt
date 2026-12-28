package kz.team.gymplanner.plan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import kz.team.gymplanner.R
import kz.team.gymplanner.core.*
import kz.team.gymplanner.exercises.*

/** Барлық танымал бағдарлама */
@Composable
fun CatalogScreen(g: Gym, go: Guide) =
    Column(Modifier.fillMaxSize()) {
        TopBar(tr("Танымал бағдарламалар", "Популярные программы", "Popular programs"), go::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(templates) { t ->
                TemplateCard(g, t, Modifier.fillMaxWidth()) { go.show(Kind.SETUP, key = t.id) }
            }
        }
    }

/** Танымал бағдарламаның картасы */
@Composable
fun TemplateCard(g: Gym, t: Template, modifier: Modifier = Modifier, onOpen: () -> Unit) =
    Column(
        modifier
            .card()
            .clickable(
                onClickLabel = tr("Күндерді таңдау", "Выбрать дни", "Choose days"),
                onClick = onOpen,
            )
            .padding(16.dp)
    ) {
        val names = remember(g) { g.byName() }
        val own = g.programs.filter { it.source == t.id }
        val muscles =
            remember(names) {
                t.days
                    .flatMap { it.exercises(g.street) }
                    .mapNotNull { names[it]?.id }
                    .let { g.musclesOf(it) }
            }
        Row {
            Column(Modifier.weight(1f)) {
                Tag(t.tag.here(), tone(t))
                Text(
                    t.name.here(),
                    Modifier.padding(top = 10.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Soft(t.about.here(), Modifier.padding(top = 3.dp), lines = 2)
            }
            BodyFigure(muscles, Modifier.size(84.dp, 104.dp))
        }
        Text(
            t.days.joinToString(" · ") {
                it.title().substringAfter(": ").replaceFirstChar { c -> c.uppercase() }
            },
            Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.weight(1f))
        Soft(
            bestText(t),
            Modifier.padding(top = 6.dp, bottom = 12.dp),
            MaterialTheme.typography.bodySmall,
        )
        if (own.isEmpty())
            SoftButton(
                tr("Күндерімді таңдау", "Выбрать мои дни", "Choose my days"),
                Modifier.fillMaxWidth(),
                MaterialTheme.colorScheme.primary,
                R.drawable.ic_plan,
                onClick = onOpen,
            )
        else
            SoftButton(
                tr("Тізімімде бар", "Уже в моих", "In my programs"),
                Modifier.fillMaxWidth(),
                Green,
                R.drawable.ic_check_circle,
                onClick = onOpen,
            )
    }

@Composable
private fun tone(t: Template) =
    listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary, Green, Amber)[
        templates.indexOf(t) % 4]

/** Аптасына 3–6 күнге қолайлы */
fun bestText(t: Template) =
    (if (t.best.first == t.best.last) "${t.best.first}" else "${t.best.first}–${t.best.last}").let {
        tr("Аптасына $it күн", "$it дн. в неделю", "$it days a week")
    }
