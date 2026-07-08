package ir.abdolahi.cement

import android.app.Application
import ir.abdolahi.cement.di.AppContainer

class AbdolahiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
