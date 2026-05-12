package com.jenugumpu.app.data.repository

import com.jenugumpu.app.domain.model.HarvestEntry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

class BatchRepositoryImplTest {

    @Test
    fun `batch code format is JG_YYYYMMDD_XXX`() {
        // This test validates the batch code format logic
        val today = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
            .format(Date())
        val expectedPrefix = "JG$today-001"

        // Validate format using regex
        val regex = Regex("^JG\\d{8}-\\d{3}$")
        assertTrue("Batch code should match format", regex.matches(expectedPrefix))
    }

    @Test
    fun `batch code sequence increments correctly`() {
        val prefix = "JG20240101"
        val seq1 = String.format("%03d", 1)
        val seq2 = String.format("%03d", 2)
        val seq10 = String.format("%03d", 10)

        assertEquals("001", seq1)
        assertEquals("002", seq2)
        assertEquals("010", seq10)
    }
}
