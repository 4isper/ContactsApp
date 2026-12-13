package com.m4isper.contactsapp.presentation.widget

import androidx.glance.appwidget.AppWidgetId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Хранилище состояния экземпляров: ключ — id виджета, поэтому проверяем
 * на вымышленном id, чтобы не тронуть настоящие виджеты на устройстве.
 */
@RunWith(AndroidJUnit4::class)
class QuickDialWidgetStateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val id = AppWidgetId(TEST_APP_WIDGET_ID)

    @Test
    fun storesSelectionInOrderAndClearsIt() =
        runBlocking {
            QuickDialWidgetState.setContactIds(context, id, listOf(18L, 17L, 20L))
            assertEquals(listOf(18L, 17L, 20L), QuickDialWidgetState.contactIds(context, id))

            QuickDialWidgetState.clear(context, id)
            assertTrue(QuickDialWidgetState.contactIds(context, id).isEmpty())
        }

    @Test
    fun emptySelectionReadsAsEmptyList() =
        runBlocking {
            QuickDialWidgetState.clear(context, id)
            assertTrue(QuickDialWidgetState.contactIds(context, id).isEmpty())
        }

    private companion object {
        const val TEST_APP_WIDGET_ID = 999_001
    }
}
