package com.firefoxforge.ddizi

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*

class Ddizi : MainAPI() {
    override var mainUrl = "https://www.ddizi.tel"
    override var name = "Ddizi"
    override val hasMainPage = true
    override var lang = "tr"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
}
