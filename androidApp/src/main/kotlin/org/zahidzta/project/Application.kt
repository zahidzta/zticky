package org.zahidzta.project

import android.app.Application
import org.zahidzta.project.work.DailyRefreshScheduler

class ZtickyApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        DailyRefreshScheduler.schedule(this)
    }
}