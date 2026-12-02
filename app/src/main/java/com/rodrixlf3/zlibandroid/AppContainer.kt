package com.rodrixlf3.zlibandroid

import android.content.Context
import com.rodrixlf3.zlibandroid.data.remote.EapiClient
import com.rodrixlf3.zlibandroid.data.session.SessionStore

class AppContainer(context: Context) {

    val sessionStore = SessionStore(context.applicationContext)
    val eapiClient = EapiClient()

    init {
        sessionStore.load()?.let {
            eapiClient.domain = it.domain
            eapiClient.session = it.session
        }
    }
}
