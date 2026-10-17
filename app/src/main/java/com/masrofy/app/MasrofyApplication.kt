package com.masrofy.app

import android.app.Application
import com.masrofy.app.di.AppComponent

/**
 * Application class — جذر شجرة DI للتطبيق.
 *
 * تحل محل @HiltAndroidApp وتضمن:
 * - Repository كـ Singleton على مستوى التطبيق
 * - AppComponent متاح لأي Activity/Fragment
 */
class MasrofyApplication : Application() {

    /** component الرئيسي — يعيش طوال عمر التطبيق (مكافئ SingletonComponent في Hilt). */
    lateinit var appComponent: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        appComponent = AppComponent(this)
    }
}
