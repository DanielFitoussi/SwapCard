package com.danielfitoussi.swapcard.di

import android.app.Application
import dev.zacsweers.metro.createGraphFactory

// One graph for the whole process, so it outlives a rotation.
class SwapCardApplication : Application() {
    val graph: AppGraph by lazy { createGraphFactory<AppGraph.Factory>().create(this) }
}
