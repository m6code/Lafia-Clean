package com.example.data.remote

import com.example.core.DateMath
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ClassificationTag
import com.example.data.local.MonitoredOutlet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

data class FeedFetchOutcome(
    val outlet: MonitoredOutlet,
    val httpCode: Int,
    val rawItemCount: Int,
    val relevantItems: List<AnnouncementEntity>,
    val errorMessage: String? = null,
)

class RssFetcherAndAnalyzer(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build(),
) {

    private val nasarawaTerms = listOf(
        "nasarawa", "lafia", "naswamsa", "nasepa", "keffi", "akwanga",
        "karu", "eggon", "doma", "wamba", "toto", "nbs lafia", "precious fm",
    )

    private val otherStates = listOf(
        "lagos", "anambra", "rivers", "oyo", "ibadan", "kano", "kaduna",
        "enugu", "edo", "benin city", "kwara", "ilorin", "ogun", "abeokuta",
        "abia", "imo", "owerri", "delta", "asaba", "plateau", "jos", "ondo",
        "osun", "ekiti", "ebonyi", "cross river", "calabar", "akwa ibom",
        "bayelsa", "katsina", "sokoto", "borno", "maiduguri", "bauchi",
        "benue", "makurdi", "kogi", "lokoja", "taraba", "adamawa",
    )

    private val sanitationTerms = listOf(
        "sanitation", "naswamsa", "nasepa", "movement restriction",
        "restriction of movement", "restriction on movement", "no movement",
        "environmental clean", "monthly clean", "clean-up exercise", "cleanup exercise",
        "clean up exercise", "last saturday", "vehicular movement",
    )

    private val exemptionTerms = listOf(
        "cancel", "suspend", "exempt", "waiv", "no sanitation", "called off",
        "postpon", "lift", "free movement", "movement allowed", "will not hold",
        "won't hold", "not hold", "put on hold", "reschedul", "halt", "scrapped",
        "no environmental sanitation", "no monthly sanitation", "excused",
        "public holiday", "eid", "sallah", "christmas", "new year", "easter",
        "utme", "jamb", "waec", "neco", "election", "democracy day", "workers day",
    )

    private val enforcementTerms = listOf(
        "enforc", "arrest", "impound", "mobile court", "sealed", "seal ",
        "defaulter", "comply", "compliance", "violator", "fine", "warning",
        "restrict movement", "prosecut", "observe", "task force", "tricycle",
    )

    suspend fun fetchOutlet(outlet: MonitoredOutlet): FeedFetchOutcome = withContext(Dispatchers.IO) {
        if (outlet.feedUrl.isBlank()) {
            return@withContext FeedFetchOutcome(outlet, 0, 0, emptyList(), "No RSS feed URL")
        }

        val request = Request.Builder()
            .url(outlet.feedUrl)
            .header("User-Agent", "LafiaCleanApp/1.0 (+https://nbs.na.gov.ng)")
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.8")
            .build()

        return@withContext try {
            client.newCall(request).execute().use { response ->
                val code = response.code
                if (!response.isSuccessful) {
                    return@use FeedFetchOutcome(
                        outlet = outlet,
                        httpCode = code,
                        rawItemCount = 0,
                        relevantItems = emptyList(),
                        errorMessage = "HTTP $code",
                    )
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@use FeedFetchOutcome(outlet, code, 0, emptyList(), "Empty response")
                }
                val parsed = parseFeedXml(body, outlet)
                val now = System.currentTimeMillis()
                val relevant = parsed.mapNotNull { raw -> classifyAndBuild(raw, outlet, now) }
                FeedFetchOutcome(
                    outlet = outlet,
                    httpCode = code,
                    rawItemCount = parsed.size,
                    relevantItems = relevant,
                )
            }
        } catch (e: Exception) {
            FeedFetchOutcome(
                outlet = outlet,
                httpCode = 0,
                rawItemCount = 0,
                relevantItems = emptyList(),
                errorMessage = e.localizedMessage?.take(90) ?: "Connection unavailable",
            )
        }
    }

    private data class RawFeedItem(
        val title: String,
        val summary: String,
        val link: String,
        val sourceLabel: String,
        val pubDateRaw: String,
    )

    private fun parseFeedXml(xml: String, outlet: MonitoredOutlet): List<RawFeedItem> {
        val items = mutableListOf<RawFeedItem>()
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml.trimStart('\uFEFF', ' ', '\n', '\r', '\t')))

        var inItem = false
        var currentTag = ""
        var title = ""
        var summary = ""
        var link = ""
        var sourceLabel = ""
        var pubDate = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name.lowercase(Locale.ENGLISH)
                    currentTag = name
                    if (name == "item" || name == "entry") {
                        inItem = true
                        title = ""
                        summary = ""
                        link = ""
                        sourceLabel = ""
                        pubDate = ""
                    } else if (inItem && name == "link") {
                        val href = parser.getAttributeValue(null, "href")
                        if (!href.isNullOrBlank()) link = href
                    }
                }

                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val txt = parser.text ?: ""
                        when (currentTag) {
                            "title" -> title += txt
                            "description", "summary", "content", "content:encoded" -> summary += txt
                            "link" -> if (link.isBlank()) link += txt
                            "source" -> sourceLabel += txt
                            "pubdate", "published", "updated", "dc:date" -> if (pubDate.isBlank()) pubDate += txt
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val name = parser.name.lowercase(Locale.ENGLISH)
                    if (name == "item" || name == "entry") {
                        inItem = false
                        val cleanTitle = cleanHtml(title)
                        val cleanLink = link.trim().ifBlank { outlet.webUrl }
                        if (cleanTitle.isNotBlank()) {
                            items.add(
                                RawFeedItem(
                                    title = cleanTitle,
                                    summary = cleanHtml(summary),
                                    link = cleanLink,
                                    sourceLabel = cleanHtml(sourceLabel).ifBlank { outlet.name },
                                    pubDateRaw = pubDate.trim(),
                                )
                            )
                        }
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun classifyAndBuild(
        raw: RawFeedItem,
        outlet: MonitoredOutlet,
        fetchedAtMillis: Long,
    ): AnnouncementEntity? {
        val combined = "${raw.title} ${raw.summary}".lowercase(Locale.ENGLISH)

        val isDirectStateFeed = outlet.id == "nbs_lafia_feed" || outlet.id == "nasarawa_gov_feed"
        val mentionsNasarawa = isDirectStateFeed || nasarawaTerms.any { combined.contains(it) }
        val mentionsSanitation = sanitationTerms.any { combined.contains(it) }

        // Require sanitation relevance on every feed so unrelated politics doesn't clutter notices.
        if (!mentionsSanitation) return null

        // Guard against other states' headlines leaking into Nasarawa alerts.
        if (!mentionsNasarawa) return null
        val mentionsAnotherState = otherStates.any { combined.contains(it) }
        val explicitLafiaOrNasarawa = combined.contains("nasarawa") || combined.contains("lafia") || combined.contains("naswamsa")
        if (mentionsAnotherState && !explicitLafiaOrNasarawa) return null

        val hasExemptionSignal = exemptionTerms.any { combined.contains(it) }
        val hasEnforcementSignal = enforcementTerms.any { combined.contains(it) }

        val tag = when {
            hasExemptionSignal -> ClassificationTag.EXEMPTION_SIGNAL
            hasEnforcementSignal -> ClassificationTag.ENFORCEMENT_NOTICE
            else -> ClassificationTag.GENERAL_UPDATE
        }

        val pubMillis = parseFeedDate(raw.pubDateRaw) ?: fetchedAtMillis
        val targetMonthKey = extractTargetMonthKey(raw.title + " " + raw.summary, pubMillis)
        val trimmedSummary = buildConciseSummary(raw.summary, raw.title)

        val stableId = sha256("${raw.link}|${raw.title.lowercase(Locale.ENGLISH)}")

        return AnnouncementEntity(
            id = stableId,
            title = raw.title,
            summary = trimmedSummary,
            sourceName = raw.sourceLabel,
            sourceId = outlet.id,
            articleUrl = raw.link,
            publishedAtMillis = pubMillis,
            fetchedAtMillis = fetchedAtMillis,
            classification = tag.name,
            targetMonthKey = targetMonthKey,
            isRead = false,
        )
    }

    private fun extractTargetMonthKey(text: String, pubMillis: Long): String {
        val monthRegex = Pattern.compile(
            "\\b(january|february|march|april|may|june|july|august|september|october|november|december)\\b(?:\\s+(20\\d{2}))?",
            Pattern.CASE_INSENSITIVE,
        )
        val matcher = monthRegex.matcher(text)
        if (matcher.find()) {
            val monthStr = matcher.group(1)
            val yearStr = matcher.group(2)
            val m = monthStr?.let { DateMath.monthNameToNumber(it) }
            if (m != null) {
                val fallbackYear = DateMath.parseMonthKey(DateMath.monthKeyFromMillis(pubMillis))?.first
                    ?: DateMath.currentYear()
                val year = yearStr?.toIntOrNull() ?: fallbackYear
                return DateMath.monthKey(year, m)
            }
        }
        return DateMath.monthKeyFromMillis(pubMillis)
    }

    private fun buildConciseSummary(summary: String, title: String): String {
        val cleaned = summary.replace(title, "", ignoreCase = true).trim()
        val candidate = if (cleaned.length >= 24) cleaned else summary
        return if (candidate.length > 220) {
            candidate.take(217).trimEnd() + "…"
        } else {
            candidate.ifBlank { "Open the source link to read the full announcement." }
        }
    }

    private fun cleanHtml(input: String): String {
        return input
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&#8217;", "'")
            .replace("&#8211;", "–")
            .replace("&#8212;", "—")
            .replace("&#8220;", "\"")
            .replace("&#8221;", "\"")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun parseFeedDate(raw: String): Long? {
        if (raw.isBlank()) return null
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, d MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd HH:mm:ss",
        )
        for (pattern in patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = fmt.parse(raw)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Try next format
            }
        }
        return null
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.take(16).joinToString("") { "%02x".format(it) }
    }
}
