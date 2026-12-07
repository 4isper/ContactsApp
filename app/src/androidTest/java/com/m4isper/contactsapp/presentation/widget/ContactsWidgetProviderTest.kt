package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.m4isper.contactsapp.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Виджет избранного на главном экране. */
@RunWith(AndroidJUnit4::class)
class ContactsWidgetProviderTest {
    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun provider_is_registered_in_the_manifest() {
        val info =
            context.packageManager.getReceiverInfo(
                ComponentName(context, ContactsWidgetProvider::class.java),
                0,
            )

        assertTrue(info.exported.not())
    }

    @Test
    fun layout_has_title_and_empty_state() {
        // Статический макет — превью в списке виджетов и initialLayout: пустое состояние
        // без строк-заглушек, поэтому строки списка здесь не проверяются.
        val views = RemoteViews(context.packageName, R.layout.widget_contacts)

        views.setTextViewText(R.id.widget_empty, "No favorites")

        val root = FrameLayout(context)
        val inflated = views.apply(context, root)
        val title = inflated.findViewById<TextView>(R.id.widget_title)
        val empty = inflated.findViewById<TextView>(R.id.widget_empty)
        assertNotNull(title)
        assertNotNull(empty)
        assertEquals("No favorites", empty.text)
    }

    @Test
    fun update_with_empty_ids_does_not_create_instances() {
        // Считаем до/после: на устройстве виджет может уже стоять на главном экране.
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, ContactsWidgetProvider::class.java)
        val before = manager.getAppWidgetIds(component).size

        context.sendBroadcast(
            Intent(context, ContactsWidgetProvider::class.java)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf()),
        )

        assertEquals(before, manager.getAppWidgetIds(component).size)
    }
}
