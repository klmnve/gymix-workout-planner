package kz.team.gymplanner.core

import java.time.*
import java.time.temporal.ChronoUnit

/** Есептің аралығы */
enum class Span {
    DAY,
    WEEK,
    MONTH,
    YEAR,
}

fun Span.start(d: LocalDate): LocalDate =
    when (this) {
        Span.DAY -> d
        Span.WEEK -> d.minusDays(d.dayOfWeek.value - 1L)
        Span.MONTH -> d.withDayOfMonth(1)
        Span.YEAR -> d.withDayOfYear(1)
    }

fun Span.plus(start: LocalDate, n: Long): LocalDate =
    when (this) {
        Span.DAY -> start.plusDays(n)
        Span.WEEK -> start.plusWeeks(n)
        Span.MONTH -> start.plusMonths(n)
        Span.YEAR -> start.plusYears(n)
    }

/** Графиктің бағандары: апта мен айда әр күн, жылда әр ай */
fun Span.bars(start: LocalDate): List<LocalDate> =
    if (this == Span.YEAR) (0L..11L).map { start.plusMonths(it) }
    else (0L until ChronoUnit.DAYS.between(start, plus(start, 1))).map { start.plusDays(it) }

/**
 * Салыстырылатын бұрынғы бөлік: аралық әлі бітпесе, алдыңғысының да дәл сондай бөлігі ғана алынады.
 * Соңғы күні кірмейді.
 */
fun Span.before(start: LocalDate, today: LocalDate): Pair<LocalDate, LocalDate> {
    val from = plus(start, -1)
    val passed = ChronoUnit.DAYS.between(start, today) + 1
    return from to
        if (today in start..<plus(start, 1)) minOf(from.plusDays(passed), start) else start
}

val spans
    get() =
        listOf(
            Span.DAY to tr("Күн", "День", "Day"),
            Span.WEEK to tr("Апта", "Неделя", "Week"),
            Span.MONTH to tr("Ай", "Месяц", "Month"),
            Span.YEAR to tr("Жыл", "Год", "Year"),
        )

fun Span.title(start: LocalDate) =
    when (this) {
        Span.DAY ->
            dayNames()[start.dayOfWeek.value - 1] +
                ", " +
                shortDate(start) +
                if (start.year == LocalDate.now().year) "" else " ${start.year}"
        Span.WEEK -> weekText(start)
        Span.MONTH -> YearMonth.from(start).let { "${monthName(it)} ${it.year}" }
        Span.YEAR -> "${start.year}"
    }
