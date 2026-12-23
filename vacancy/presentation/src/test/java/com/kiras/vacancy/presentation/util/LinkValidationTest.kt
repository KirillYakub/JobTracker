package com.kiras.vacancy.presentation.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkValidationTest {

    @Test
    fun `link without scheme gets https`() {
        assertEquals("https://linkedin.com/jobs/1", "  linkedin.com/jobs/1 ".toNormalizedLink())
    }

    @Test
    fun `link with scheme is kept`() {
        assertEquals("http://example.com", "http://example.com".toNormalizedLink())
    }

    @Test
    fun `link with a domain is valid`() {
        assertTrue("linkedin.com/jobs/view/123".isValidVacancyLink())
        assertTrue("https://careers.example.co.uk/job?id=7".isValidVacancyLink())
    }

    @Test
    fun `blank link is invalid`() {
        assertFalse("   ".isValidVacancyLink())
    }

    @Test
    fun `link without a top level domain is invalid`() {
        assertFalse("localhost".isValidVacancyLink())
    }

    @Test
    fun `link with spaces is invalid`() {
        assertFalse("not a link".isValidVacancyLink())
    }
}
