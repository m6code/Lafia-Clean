package com.example.data.remote

import com.example.data.local.MonitoredOutlet
import com.example.data.local.SourceCategory

object OutletCatalog {
    val monitoredFeeds: List<MonitoredOutlet> = listOf(
        MonitoredOutlet(
            id = "gnews_nasarawa_exempt",
            name = "Nigeria News · Exemption Watch",
            subtitle = "Monitors cancellations, suspensions, waivers, and holiday exemptions in Nasarawa",
            category = SourceCategory.NEWS_FEED,
            feedUrl = "https://news.google.com/rss/search?q=Nasarawa+sanitation+(cancelled+OR+exempted+OR+suspended+OR+waived+OR+postponed)&hl=en-NG&gl=NG&ceid=NG:en",
            webUrl = "https://news.google.com/search?q=Nasarawa+environmental+sanitation&hl=en-NG&gl=NG&ceid=NG:en",
        ),
        MonitoredOutlet(
            id = "gnews_lafia_sanitation",
            name = "Nigeria News · Lafia Sanitation",
            subtitle = "Press coverage mentioning Lafia and Nasarawa monthly environmental sanitation",
            category = SourceCategory.NEWS_FEED,
            feedUrl = "https://news.google.com/rss/search?q=Nasarawa+environmental+sanitation+Lafia&hl=en-NG&gl=NG&ceid=NG:en",
            webUrl = "https://news.google.com/search?q=Lafia+sanitation+Nasarawa&hl=en-NG&gl=NG&ceid=NG:en",
        ),
        MonitoredOutlet(
            id = "nbs_lafia_feed",
            name = "NBS 97.1 FM Lafia",
            subtitle = "Nasarawa Broadcasting Service public radio portal — Tudun Kauri, Makurdi Rd",
            category = SourceCategory.RADIO,
            feedUrl = "https://nbs.na.gov.ng/feed/",
            webUrl = "https://nbs.na.gov.ng",
            frequencyTag = "97.1 FM",
        ),
        MonitoredOutlet(
            id = "nasarawa_gov_feed",
            name = "Nasarawa State Portal",
            subtitle = "Public news feed for state notices, Ministry of Environment & NASWAMSA",
            category = SourceCategory.GOVERNMENT,
            feedUrl = "https://nasarawastate.gov.ng/feed/",
            webUrl = "https://nasarawastate.gov.ng",
        ),
        MonitoredOutlet(
            id = "gnews_naswamsa",
            name = "NASWAMSA & Radio Watch",
            subtitle = "Mentions of NASWAMSA directives, NBS Lafia, and Precious FM announcements",
            category = SourceCategory.RADIO,
            feedUrl = "https://news.google.com/rss/search?q=NASWAMSA+OR+%22NBS+Lafia%22+OR+%22Precious+FM+Lafia%22+sanitation&hl=en-NG&gl=NG&ceid=NG:en",
            webUrl = "https://nbs.na.gov.ng",
        ),
    )

    val quickRadioStations: List<MonitoredOutlet> = listOf(
        MonitoredOutlet(
            id = "radio_nbs",
            name = "NBS 97.1 FM Lafia",
            subtitle = "Main state radio broadcast — typically airs sanitation reminders Thursday & Friday evenings",
            category = SourceCategory.RADIO,
            feedUrl = "https://nbs.na.gov.ng/feed/",
            webUrl = "https://nbs.na.gov.ng",
            frequencyTag = "97.1 FM",
        ),
        MonitoredOutlet(
            id = "radio_precious",
            name = "Precious FM Lafia",
            subtitle = "Radio Nigeria Lafia — broadcasts public service notices and morning announcements",
            category = SourceCategory.RADIO,
            feedUrl = "",
            webUrl = "https://radionigeria.gov.ng",
            frequencyTag = "102.5 FM",
        ),
        MonitoredOutlet(
            id = "portal_state",
            name = "Nasarawa State Govt News",
            subtitle = "Public press releases from Ministry of Environment & NASWAMSA",
            category = SourceCategory.GOVERNMENT,
            feedUrl = "https://nasarawastate.gov.ng/feed/",
            webUrl = "https://nasarawastate.gov.ng",
        ),
    )

    val knownBroadcastLabels: List<String> = listOf(
        "NBS 97.1 FM Lafia",
        "Precious FM 102.5 Lafia",
        "Nasarawa State Govt Portal",
        "NASWAMSA Circular",
        "Official Newspaper / Press",
        "Other Local Announcement",
    )
}
