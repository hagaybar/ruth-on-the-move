package io.github.hagaybar.ruthonthemove.domain

import java.time.LocalDate

/**
 * The confetti rule: celebrate once per day, the first time the app sees that today's goal has
 * been reached. [lastCelebrated] is the day it last happened, or null if never.
 */
object Celebration {
    fun shouldCelebrate(today: LocalDate, todaySteps: Long, goal: Long, lastCelebrated: LocalDate?): Boolean =
        goal > 0 && todaySteps >= goal && lastCelebrated != today
}
