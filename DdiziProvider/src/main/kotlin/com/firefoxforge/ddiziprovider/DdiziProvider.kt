package com.firefoxforge.ddiziprovider

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element

/** DdiziProvider · FirefoxForge v5.2 · Yazar: celikcanom571-ctrl */
class DdiziProvider : MainAPI() {
    override var mainUrl = "https://www.ddizi.tel"
    override var name = "DdiziProvider"
    override val hasMainPage = true
    override var lang = "tr"
    override val hasDownloadSupport = true
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(
        "${mainUrl}/" to "Ana Sayfa"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val document = app.get(request.data + if (page > 1) "page/${page}/" else "").document
        val home = document.select("div.poster, article, .movie-item, .film").mapNotNull { it.toSearchResult() }
        return newHomePageResponse(request.name, home)
    }

    private fun Element.toSearchResult(): SearchResponse? {
        val title = this.selectFirst("h2, h3, .title, a, .name")?.text()?.trim() ?: return null
        val href = fixUrlNull(this.selectFirst("a")?.attr("href")) ?: return null
        val posterUrl = fixUrlNull(this.selectFirst("img")?.attr("src") ?: this.selectFirst("img")?.attr("data-src"))
        return newTvSeriesSearchResponse(title, href, TvType.TvSeries) { this.posterUrl = posterUrl }
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val document = app.get("${mainUrl}/?s=${query}").document
        return document.select("div.poster, article, .movie-item, .film").mapNotNull { it.toSearchResult() }
    }

    override suspend fun load(url: String): LoadResponse? {
        val document = app.get(url).document
        val title = document.selectFirst("h1, .title, .entry-title")?.text()?.trim() ?: return null
        val poster = fixUrlNull(document.selectFirst(".poster img, .summary_img img")?.attr("src"))
        val description = document.selectFirst(".description, .plot, .synopsis")?.text()?.trim()
        val year = Regex("""(\d{4})""").find(document.selectFirst(".year, .date, .info")?.text() ?: "")?.value?.toIntOrNull()
        return newTvSeriesLoadResponse(title, url, TvType.TvSeries, emptyList()) {
            this.posterUrl = poster; this.plot = description; this.year = year
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val document = app.get(data).document
        document.select("iframe[src]").forEach { iframe ->
            loadExtractor(fixUrl(iframe.attr("src")), data, subtitleCallback, callback)
        }
        return true
    }
}