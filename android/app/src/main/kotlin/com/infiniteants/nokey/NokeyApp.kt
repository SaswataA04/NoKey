package com.infiniteants.nokey

import android.app.Application
import com.infiniteants.nokey.data.History
import com.infiniteants.nokey.data.Settings
import com.infiniteants.nokey.speech.Packs
import com.infiniteants.nokey.speech.Speech

class NokeyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Settings.init(this)
        History.init(this)
        Packs.init(this)
        Speech.init(this)
    }
}
