package eu.kanade.tachiyomi.animeextension.id.contohanime

import eu.kanade.tachiyomi.animesource.model.*
import eu.kanade.tachiyomi.animesource.online.ParsedAnimeHttpSource
import eu.kanade.tachiyomi.network.GET
import okhttp3.Request
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

class ContohAnime : ParsedAnimeHttpSource() {

    override val name = "Anichin"
    override val baseUrl = "https://anichin.moe/"
    override val lang = "id"
    override val supportsLatest = true

    // ===== Populer =====
    override fun popularAnimeRequest(page: Int): Request =
        GET("$baseUrl/populer?page=$page", headers)

    override fun popularAnimeSelector() = "div.anime-item"

    override fun popularAnimeFromElement(element: Element) = SAnime.create().apply {
        setUrlWithoutDomain(element.selectFirst("a")!!.attr("href"))
        title = element.selectFirst("h3")!!.text()
        thumbnail_url = element.selectFirst("img")?.attr("src")
    }

    override fun popularAnimeNextPageSelector() = "a.next"

    // ===== Terbaru =====
    override fun latestUpdatesRequest(page: Int): Request =
        GET("$baseUrl/terbaru?page=$page", headers)
    override fun latestUpdatesSelector() = popularAnimeSelector()
    override fun latestUpdatesFromElement(element: Element) = popularAnimeFromElement(element)
    override fun latestUpdatesNextPageSelector() = popularAnimeNextPageSelector()

    // ===== Pencarian =====
    override fun searchAnimeRequest(page: Int, query: String, filters: AnimeFilterList): Request =
        GET("$baseUrl/cari?q=$query&page=$page", headers)
    override fun searchAnimeSelector() = popularAnimeSelector()
    override fun searchAnimeFromElement(element: Element) = popularAnimeFromElement(element)
    override fun searchAnimeNextPageSelector() = popularAnimeNextPageSelector()

    // ===== Detail =====
    override fun animeDetailsParse(document: Document) = SAnime.create().apply {
        title = document.selectFirst("h1")!!.text()
        description = document.selectFirst("div.sinopsis")?.text()
        genre = document.select("div.genre a").joinToString { it.text() }
        status = SAnime.UNKNOWN
    }

    // ===== Episode =====
    override fun episodeListSelector() = "ul.episode-list li"

    override fun episodeFromElement(element: Element) = SEpisode.create().apply {
        setUrlWithoutDomain(element.selectFirst("a")!!.attr("href"))
        name = element.selectFirst("a")!!.text()
    }

    // ===== Video =====
    override fun videoListSelector() = "video source, iframe"

    override fun videoFromElement(element: Element) =
        Video(element.attr("src"), "Default", element.attr("src"))

    override fun videoUrlParse(document: Document) =
        document.selectFirst("video source")!!.attr("src")
}
