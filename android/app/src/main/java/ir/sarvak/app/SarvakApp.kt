package ir.sarvak.app

import android.app.Application
import ir.sarvak.app.data.repo.SarvakRepository

class SarvakApp : Application() {
    lateinit var repository: SarvakRepository
        private set
    val ledger by lazy { ir.sarvak.app.data.Ledger(repository.db, repository.prefs) }

    override fun onCreate() {
        super.onCreate()
        repository = SarvakRepository(this)
    }
}
