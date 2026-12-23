package ir.sarvak.app

import android.app.Application
import ir.sarvak.app.data.repo.SarvakRepository

class SarvakApp : Application() {
    lateinit var repository: SarvakRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = SarvakRepository(this)
    }
}
