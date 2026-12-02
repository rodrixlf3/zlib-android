package com.rodrixlf3.zlibandroid

import android.app.Application

class ZlibApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
