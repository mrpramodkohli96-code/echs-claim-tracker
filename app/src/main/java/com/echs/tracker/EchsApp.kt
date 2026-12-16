package com.echs.tracker

import android.app.Application
import com.echs.tracker.data.EchsPortalClient
import com.echs.tracker.data.EchsRepository

class EchsApp : Application() {
    lateinit var repository: EchsRepository
        private set
    lateinit var portalClient: EchsPortalClient
        private set

    override fun onCreate() {
        super.onCreate()
        repository = EchsRepository(this)
        portalClient = EchsPortalClient()
    }
}
