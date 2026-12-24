package com.evolencol.vilyuslauncher

import android.app.Application
import com.evolencol.vilyuslauncher.data.LauncherRepository
import com.evolencol.vilyuslauncher.data.SystemStateRepository

class VilyusApp : Application() {
    lateinit var launcherRepo: LauncherRepository
        private set
    lateinit var systemState: SystemStateRepository
        private set

    override fun onCreate() {
        super.onCreate()
        launcherRepo = LauncherRepository(this)
        systemState = SystemStateRepository(this)
    }
}
