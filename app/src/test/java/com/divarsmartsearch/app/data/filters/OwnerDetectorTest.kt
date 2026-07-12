package com.divarsmartsearch.app.data.filters

import com.divarsmartsearch.app.data.local.entity.KeywordFilterEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mirrors the four built-in filters seeded by DatabaseModule
 * (see [com.divarsmartsearch.app.di.DatabaseModule]) — kept in sync by hand
 * since the real ones live in the on-device DB, not in code.
 */
private val defaultFilters = listOf(
    KeywordFilterEntity(id = 1, label = "دفتر", keyword = "دفتر", category = "office", isBuiltIn = true),
    KeywordFilterEntity(id = 2, label = "املاک", keyword = "املاک", category = "real_estate", isBuiltIn = true),
    KeywordFilterEntity(id = 3, label = "مشاور", keyword = "مشاور", category = "consultant", isBuiltIn = true),
    KeywordFilterEntity(id = 4, label = "کلید", keyword = "کلید", category = "key", isBuiltIn = true),
)

class KeywordFilterEngineTest {

    @Test
    fun `detects moshaver as its own filter`() {
        val match = KeywordFilterEngine.findFirstMatch("این ملک از طریق مشاور معرفی شده", null, defaultFilters)
        assertNotNull(match)
        assertEquals("مشاور", match?.label)
    }

    @Test
    fun `detects amlak as its own filter`() {
        val match = KeywordFilterEngine.findFirstMatch("دفتر املاک تهران", null, defaultFilters)
        // Two filters both match here ("دفتر" and "املاک") — findFirstMatch
        // returns whichever comes first in filter order, findAllMatches
        // returns both.
        assertNotNull(match)
        val all = KeywordFilterEngine.findAllMatches("دفتر املاک تهران", null, defaultFilters)
        assertEquals(2, all.size)
    }

    @Test
    fun `detects daftar as its own filter`() {
        val match = KeywordFilterEngine.findFirstMatch("جهت هماهنگی با دفتر تماس بگیرید", null, defaultFilters)
        assertEquals("دفتر", match?.label)
    }

    @Test
    fun `detects kelid as its own filter`() {
        val match = KeywordFilterEngine.findFirstMatch("کلید نزد همسایه است", null, defaultFilters)
        assertEquals("کلید", match?.label)
    }

    @Test
    fun `detects daftar inflected form`() {
        assertTrue(KeywordFilterEngine.matchesRoot("این فایل در دفترهای متعدد ثبت شده", "دفتر"))
    }

    @Test
    fun `title alone is enough to flag`() {
        val match = KeywordFilterEngine.findFirstMatch("مشاور املاک رضایی", "بدون توضیحات", defaultFilters)
        assertNotNull(match)
    }

    @Test
    fun `does not falsely flag unrelated text`() {
        val match = KeywordFilterEngine.findFirstMatch("فروش بدون واسطه توسط مالک مستقیم", null, defaultFilters)
        assertNull(match)
    }

    @Test
    fun `disabled filter no longer blocks`() {
        val filtersWithConsultantOff = defaultFilters.map {
            if (it.category == "consultant") it.copy(isEnabled = false) else it
        }
        val match = KeywordFilterEngine.findFirstMatch("لطفا با مشاور تماس بگیرید", null, filtersWithConsultantOff)
        assertNull(match)
    }

    @Test
    fun `empty or null text`() {
        assertNull(KeywordFilterEngine.findFirstMatch("", null, defaultFilters))
        assertNull(KeywordFilterEngine.findFirstMatch(null, null, defaultFilters))
    }

    @Test
    fun `even negated mention is still excluded`() {
        // Per explicit user request, this is unconditional.
        assertNotNull(KeywordFilterEngine.findFirstMatch("لطفا مشاورین تماس نگیرند", null, defaultFilters))
    }

    @Test
    fun `custom filter word works exactly like a built-in one`() {
        val withCustom = defaultFilters + KeywordFilterEntity(
            id = 99, label = "فوری", keyword = "فوری", category = "custom", isBuiltIn = false,
        )
        val match = KeywordFilterEngine.findFirstMatch("فروش فوری آپارتمان", null, withCustom)
        assertEquals("فوری", match?.label)
    }
}

class OwnerDetectorTest {

    @Test
    fun `agency keywords increase heuristic score`() {
        val text = "این ملک کد ملکی ۱۲۳ دارد، جهت هماهنگی بازدید با مشاور املاک تماس بگیرید"
        assertTrue(OwnerDetector.heuristicAgencyProbability(text) > 0.7)
    }

    @Test
    fun `owner keywords decrease heuristic score`() {
        val text = "فروش بدون واسطه توسط مالک مستقیم، لطفا مشاورین تماس نگیرند"
        assertTrue(OwnerDetector.heuristicAgencyProbability(text) < 0.2)
    }

    @Test
    fun `empty description is neutral`() {
        assertEquals(0.5, OwnerDetector.heuristicAgencyProbability(null), 0.001)
        assertEquals(0.5, OwnerDetector.heuristicAgencyProbability(""), 0.001)
    }

    @Test
    fun `falls back to heuristic when no api key configured`() = runTest {
        val text = "فروش بدون واسطه توسط مالک مستقیم"
        val result = OwnerDetector.agencyProbability(text, apiKey = null, model = "claude-haiku-4-5-20251001")
        assertEquals(OwnerDetector.heuristicAgencyProbability(text), result, 0.001)
    }
}
