package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.ArabicCurriculum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("نور الحروف", appName)
    }

    @Test
    fun `curriculum has all 28 letters and 11 numbers`() {
        assertEquals(28, ArabicCurriculum.letters.size)
        assertEquals(11, ArabicCurriculum.numbers.size)
        assertTrue(ArabicCurriculum.words.isNotEmpty())
    }
}
