package com.ynotlabs.cathopedia.rosary

import com.ynotlabs.cathopedia.ui.centredFrame
import com.ynotlabs.cathopedia.ui.screens.rosary.DesignPart
import com.ynotlabs.cathopedia.ui.screens.rosary.partAt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RosaryDesignTest {
    private val known = listOf("en", "fr", "ta", "la")

    @Test
    fun everyPresetSurvivesSaving() {
        RosaryPreset.entries.forEach { assertEquals(it.design, RosaryDesign.decode(it.design.encode())) }
    }

    @Test
    fun everyPartIsSavedUnderItsOwnName() {
        listOf(
            HailMaryBead.entries.map { it.tag },
            OurFatherBead.entries.map { it.tag },
            RosaryCrucifix.entries.map { it.tag },
            RosaryMedal.entries.map { it.tag },
            RosaryChain.entries.map { it.tag },
        ).forEach { assertEquals(it.size, it.toSet().size) }
        assertEquals(RosaryPreset.entries.size, RosaryPreset.entries.map { it.design }.toSet().size)
    }

    @Test
    fun nothingSavedOrUnknownPartsGiveTheOriginalBeads() {
        assertEquals(RosaryDesign(), RosaryDesign.decode(null))
        assertEquals(RosaryDesign(), RosaryDesign.decode(""))
        assertEquals(
            RosaryDesign(ourFather = OurFatherBead.RUBY),
            RosaryDesign.decode("diamond,ruby,blue_enamel"),
        )
    }

    @Test
    fun anOwnDesignJoinsTheCarouselWithoutMovingTheOthers() {
        val own = RosaryDesign(medal = RosaryMedal.BENEDICT)
        val before = rosaryDesignPages(null)
        val after = rosaryDesignPages(own)
        assertEquals(RosaryPreset.entries.size, before.size)
        assertEquals(before.size + 1, after.size)
        assertEquals(RosaryDesignPage(own, null), after.first())
        assertEquals(before.drop(1), after.subList(1, before.size))
        assertEquals(before.first(), after.last())
    }

    @Test
    fun aReadyMadeDesignInUseIsNotAnOwnOne() {
        val own = RosaryDesign(medal = RosaryMedal.BENEDICT)
        assertEquals(null, ownRosaryDesign(null, RosaryPreset.ROSE.design))
        assertEquals(own, ownRosaryDesign(null, own))
        assertEquals(own, ownRosaryDesign(own.encode(), RosaryPreset.ROSE.design))
    }

    @Test
    fun tappingTheRosaryFindsThePart() {
        rosaryPreviewLayout.forEach { assertEquals(it.kind, partAt(it.x, it.y).kind) }
        // The middle of the loop.
        assertEquals(DesignPart.CHAIN, partAt(0.5f, 0.325f))
    }

    @Test
    fun oneLanguageIsUsedThroughout() {
        val languages = RosaryLanguages(main = "la")
        assertEquals("la", languages.forDecade(null, "en"))
        assertEquals("la", languages.forDecade(3, "en"))
        assertEquals("en", RosaryLanguages().forDecade(3, "en"))
    }

    @Test
    fun eachDecadeCanHaveItsOwnLanguage() {
        val languages = RosaryLanguages(main = "fr").withPerDecade(true).withDecade(2, "ta").withDecade(3, null)
        assertTrue(languages.perDecade)
        assertEquals(listOf("fr", "ta", "en", "fr", "fr"), (1..5).map { languages.forDecade(it, "en") })
        // The opening and closing prayers.
        assertEquals("fr", languages.forDecade(null, "en"))
        assertEquals(languages, RosaryLanguages.decode(languages.encode(), known))
        assertFalse(languages.withPerDecade(false).perDecade)
    }

    @Test
    fun languagesThatNoLongerExistFallBackToTheAppLanguage() {
        assertEquals(RosaryLanguages(), RosaryLanguages.decode(null, known))
        assertEquals(RosaryLanguages(), RosaryLanguages.decode("xx", known))
    }

    @Test
    fun previewShowsOneWholeDecade() {
        assertEquals(10, rosaryPreviewLayout.count { it.kind == BeadKind.HAIL_MARY })
        val indices = rosaryPreviewLayout.map { it.index }.toSet()
        assertTrue(rosaryPreviewLinks.all { (from, to) -> from in indices && to in indices })
    }

    @Test
    fun largePictureIsCutToTheShapeOfTheSmallOne() {
        val frame = centredFrame(900, 1200, 600f / 993f)
        assertEquals(1200, frame.height)
        assertEquals(725, frame.width)
        val same = centredFrame(1200, 900, 640f / 480f)
        assertEquals(1200 to 900, same.width to same.height)
    }
}
