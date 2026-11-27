package com.artscope.app

import android.app.Application

class ArtScopeApp : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
