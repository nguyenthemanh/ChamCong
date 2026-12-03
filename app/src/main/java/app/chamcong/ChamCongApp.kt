package app.chamcong

import android.app.Application

class ChamCongApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLocale.restore(this)
    }
}
