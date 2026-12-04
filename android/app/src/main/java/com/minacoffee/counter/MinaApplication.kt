package com.minacoffee.counter

import android.app.Application
import android.os.StrictMode
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

// Hilt builds the app's dependency graph here, once, when the app starts.
// Configuration.Provider: WorkManager starts with Hilt's worker factory, when it is first used.
@HiltAndroidApp
class MinaApplication :
    Application(),
    Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // A log line for Logcat: what happened, with a tag to filter by. Never log personal data.
        Log.i("MinaCounter", "App started: version ${BuildConfig.VERSION_NAME}")
        if (BuildConfig.DEBUG) {
            // Debug builds report disk and network use on the main thread: causes of ANRs.
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build()
            )
        }
        // Keep start-up short: only schedule here; the work itself runs later.
        scheduleDailyBackup(WorkManager.getInstance(this))
    }
}
