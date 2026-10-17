package com.masrofy.app.di

import android.app.Application
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.app.data.repository.RoomMasrofyRepository
import com.masrofy.core.data.MasrofyRepository

/**
 * AppComponent — Container الرئيسي للـ Dependency Injection.
 *
 * يطبق نفس مبادئ Hilt لكن بدون plugin Gradle:
 *
 * ┌─────────────────────────────────────────┐
 * │ Singleton Scope (= SingletonComponent)  │
 * │  ├── AppDatabase (thread-safe Room DB)  │
 * │  └── MasrofyRepository (Singleton)      │
 * └──────────────────────┬──────────────────┘
 *                        │ يُمرَّر إلى Factory
 * ┌──────────────────────▼──────────────────┐
 * │ ViewModelScoped (= ViewModelComponent)  │
 * │  └── ViewModelUseCases (مجمَّع)          │
 * └─────────────────────────────────────────┘
 *
 * كل ViewModel يحصل على instances جديدة من UseCases عبر Factory،
 * وتُتلف تلقائياً عند تدمير الـ ViewModel.
 *
 * @see ViewModelUseCases
 */
class AppComponent(application: Application) {

    // ─── Singleton Scope ────────────────────────────────────────────────────

    /** قاعدة البيانات — Singleton واحد لكامل التطبيق عبر AppDatabase.getInstance */
    val database: AppDatabase = AppDatabase.getInstance(application)

    /** Repository — Singleton، يعيش طوال عمر التطبيق */
    val repository: MasrofyRepository = RoomMasrofyRepository(database)

    // ─── ViewModelScoped Factory ─────────────────────────────────────────────

    /**
     * يُنشئ مجموعة UseCases جديدة مرتبطة بـ Repository الـ Singleton.
     * كل ViewModel يستدعي هذا لإنشاء UseCases خاصة به (ViewModelScoped).
     */
    fun createUseCases(): ViewModelUseCases = ViewModelUseCases(repository)
}
