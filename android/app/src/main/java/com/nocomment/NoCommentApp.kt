package com.nocomment

import android.app.Application
import com.nocomment.data.RulesRepository

class NoCommentApp : Application() {
    lateinit var rulesRepository: RulesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        rulesRepository = RulesRepository(this)
    }
}
