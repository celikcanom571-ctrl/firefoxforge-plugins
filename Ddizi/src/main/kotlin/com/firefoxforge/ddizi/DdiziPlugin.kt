package com.firefoxforge.ddizi

import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class DdiziPlugin : Plugin() {
    override fun load() {
        registerMainAPI(Ddizi())
    }
}