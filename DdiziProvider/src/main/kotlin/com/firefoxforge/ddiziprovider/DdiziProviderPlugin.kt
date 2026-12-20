package com.firefoxforge.ddiziprovider

import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class DdiziProviderPlugin : Plugin() {
    override fun load() {
        registerMainAPI(DdiziProvider())
    }
}