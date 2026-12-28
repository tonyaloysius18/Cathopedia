package com.ynotlabs.cathopedia.share

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShareCardCreditTest {
    private fun verse(credit: String) = ShareCard.Verse("text", "Mt 2:13", credit, "title")

    @Test
    fun onlyALicensedBibleIsCreditedOnTheCard() {
        assertFalse(verse("Douay-Rheims American Edition (1899)").creditRequired)
        assertFalse(verse("").creditRequired)
        assertTrue(verse("இந்திய திருத்திய பதிப்பு (IRV) © 2017, 2019 Bridge Connectivity Solutions, CC BY-SA 4.0").creditRequired)
    }
}
