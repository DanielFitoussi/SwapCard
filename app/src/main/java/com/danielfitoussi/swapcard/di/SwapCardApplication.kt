package com.danielfitoussi.swapcard.di

import android.app.Application
import dev.zacsweers.metro.createGraph

// One graph for the whole process, so it outlives a rotation.
class SwapCardApplication : Application() {
    val graph: AppGraph by lazy { createGraph<AppGraph>() }
}
