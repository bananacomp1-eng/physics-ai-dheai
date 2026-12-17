package com.hash3.physicsai

import android.app.Application

class PhysicsAIApp : Application() {
    companion object {
        lateinit var instance: PhysicsAIApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
