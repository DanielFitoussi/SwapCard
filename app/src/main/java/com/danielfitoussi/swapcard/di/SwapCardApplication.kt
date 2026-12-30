package com.danielfitoussi.swapcard.di

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dev.zacsweers.metro.createGraphFactory

// One graph for the whole process, so it outlives a rotation.
class SwapCardApplication : Application(), SingletonImageLoader.Factory {
    val graph: AppGraph by lazy { createGraphFactory<AppGraph.Factory>().create(this) }

    // Coil calls this once, for the first image.
    override fun newImageLoader(context: PlatformContext): ImageLoader = graph.imageLoader
}
