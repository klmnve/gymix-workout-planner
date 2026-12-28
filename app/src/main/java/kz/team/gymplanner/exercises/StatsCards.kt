package kz.team.gymplanner.exercises

import androidx.compose.runtime.Composable
import java.time.LocalDate
import kz.team.gymplanner.core.*

/** Статистика карталары. Әзірге орны ғана, ішін 2-адам жазады. */
@Composable
fun SpanSum(g: Gym, span: Span, start: LocalDate, today: LocalDate) = Soft(span.title(start))

@Composable
fun MetricChart(
    sums: List<Sum>,
    metric: Metric,
    chosen: Int?,
    title: String,
    labels: List<String>,
    now: Int?,
    name: (Int) -> String,
    onPick: (Int?) -> Unit,
) = Soft(title)

@Composable
fun BalanceCard(
    now: List<Int>,
    old: List<Int>?,
    nowName: String,
    oldName: String,
    title: String? = null,
) = Soft(title.orEmpty())
