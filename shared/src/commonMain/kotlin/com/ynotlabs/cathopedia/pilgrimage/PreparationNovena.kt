package com.ynotlabs.cathopedia.pilgrimage

import com.ynotlabs.cathopedia.prayer.Novena
import com.ynotlabs.cathopedia.prayer.NovenaStore
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The day to begin [novena] so that it ends on the eve of the pilgrimage. */
fun Pilgrimage.novenaStart(novena: Novena): LocalDate = start.minus(DatePeriod(days = novena.days))

/** The novenas there is still time to pray to the end before setting out. */
fun Pilgrimage.novenasInTime(today: LocalDate): List<Novena> =
    Novena.all.filter { it.canStartAnyDay && novenaStart(it) >= today }

/** After the dates of [plan] changed: moves its novena with them, unless it has already begun or there is no time. */
fun NovenaStore.alignNovena(plan: Pilgrimage, today: LocalDate) {
    val novena = plan.novena?.let(Novena::byId) ?: return
    val progress = progress(novena) ?: return
    val begins = plan.novenaStart(novena)
    if (progress.prayed.isEmpty() && progress.start > today && begins >= today) start(novena, begins)
}
