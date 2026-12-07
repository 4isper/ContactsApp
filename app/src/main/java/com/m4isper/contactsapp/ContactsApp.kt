package com.m4isper.contactsapp

import android.app.Application
import com.m4isper.contactsapp.di.AppGraph
import com.m4isper.contactsapp.presentation.widget.WidgetContentTriggers
import dev.zacsweers.metro.createGraphFactory

class ContactsApp : Application() {
    val appGraph: AppGraph by lazy {
        createGraphFactory<AppGraph.Factory>().create(this)
    }

    override fun onCreate() {
        super.onCreate()
        // Процесс мог подняться не из виджета: держим задачу на изменения контактов.
        WidgetContentTriggers.schedule(this)
    }
}
