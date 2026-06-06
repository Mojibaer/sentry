package com.example.sentry

import android.app.Application
import com.example.sentry.data.BreachRepository
import com.example.sentry.data.local.SentryDatabase
import com.example.sentry.data.network.NetworkModule

class SentryApplication : Application() {

    val repository: BreachRepository by lazy {
        BreachRepository(
            api = NetworkModule.api,
            dao = SentryDatabase.get(this).breachCheckDao()
        )
    }
}
