package com.evolencol.vilyuslauncher.data

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager

object AppCategories {
    fun resolveCategory(pm: PackageManager, packageName: String, label: String): AppCategory {
        val pkg = packageName.lowercase()
        val lbl = label.lowercase()

        // Explicit package heuristics for accurate iOS App Library grouping
        when {
            pkg.contains("whatsapp") || pkg.contains("telegram") || pkg.contains("instagram") ||
                pkg.contains("facebook") || pkg.contains("snapchat") || pkg.contains("twitter") ||
                pkg.contains("threads") || pkg.contains("messenger") || pkg.contains("discord") ||
                pkg.contains("tiktok") || pkg.contains("signal") || pkg.contains("viber") ||
                pkg.contains("linkedin") || pkg.contains("reddit") || pkg.contains("messaging") ||
                pkg.contains("dialer") || pkg.contains("contacts") -> return AppCategory.SOCIAL

            pkg.contains("youtube") || pkg.contains("netflix") || pkg.contains("spotify") ||
                pkg.contains("twitch") || pkg.contains("disney") || pkg.contains("primevideo") ||
                pkg.contains("max") || pkg.contains("hbo") || pkg.contains("music") ||
                pkg.contains("soundcloud") || pkg.contains("podcast") || pkg.contains("vlc") ||
                pkg.contains("plex") || pkg.contains("crunchyroll") -> return AppCategory.ENTERTAINMENT

            pkg.contains("chrome") || pkg.contains("firefox") || pkg.contains("brave") ||
                pkg.contains("opera") || pkg.contains("gmail") || pkg.contains("outlook") ||
                pkg.contains("mail") || pkg.contains("docs") || pkg.contains("sheets") ||
                pkg.contains("slides") || pkg.contains("drive") || pkg.contains("notion") ||
                pkg.contains("slack") || pkg.contains("teams") || pkg.contains("zoom") ||
                pkg.contains("calendar") || pkg.contains("keep") || pkg.contains("notes") ||
                pkg.contains("office") || pkg.contains("bank") || pkg.contains("bancolombia") ||
                pkg.contains("nequi") || pkg.contains("daviplata") || pkg.contains("paypal") ||
                pkg.contains("nubank") || pkg.contains("wallet") || pkg.contains("finance") ->
                return AppCategory.PRODUCTIVITY

            pkg.contains("camera") || pkg.contains("photos") || pkg.contains("gallery") ||
                pkg.contains("snapseed") || pkg.contains("lightroom") || pkg.contains("photoshop") ||
                pkg.contains("canva") || pkg.contains("capcut") || pkg.contains("vsco") ||
                pkg.contains("figma") || pkg.contains("sketch") || pkg.contains("recorder") ->
                return AppCategory.CREATIVITY

            pkg.contains("uber") || pkg.contains("didi") || pkg.contains("cabify") ||
                pkg.contains("rappi") || pkg.contains("airbnb") || pkg.contains("booking") ||
                pkg.contains("maps") || pkg.contains("waze") || pkg.contains("tripadvisor") ||
                pkg.contains("flight") || pkg.contains("transit") -> return AppCategory.TRAVEL

            pkg.contains("amazon") || pkg.contains("mercadolibre") || pkg.contains("mercado") ||
                pkg.contains("shopee") || pkg.contains("aliexpress") || pkg.contains("temu") ||
                pkg.contains("shein") || pkg.contains("starbucks") || pkg.contains("mcdonald") ||
                pkg.contains("food") || pkg.contains("delivery") || pkg.contains("shop") ->
                return AppCategory.SHOPPING

            pkg.contains("health") || pkg.contains("fitness") || pkg.contains("strava") ||
                pkg.contains("nike") || pkg.contains("garmin") || pkg.contains("fitbit") ||
                pkg.contains("calm") || pkg.contains("headspace") || pkg.contains("sleep") ->
                return AppCategory.HEALTH

            pkg.contains("settings") || pkg.contains("calculator") || pkg.contains("clock") ||
                pkg.contains("alarm") || pkg.contains("weather") || pkg.contains("files") ||
                pkg.contains("compass") || pkg.contains("torch") || pkg.contains("flashlight") ||
                pkg.contains("authenticator") || pkg.contains("bitwarden") || pkg.contains("1password") ||
                pkg.contains("moto") || pkg.contains("translate") || pkg.contains("scan") ||
                pkg.startsWith("vilyus.builtin") -> return AppCategory.UTILITIES

            pkg.contains("game") || pkg.contains("clash") || pkg.contains("supercell") ||
                pkg.contains("roblox") || pkg.contains("minecraft") || pkg.contains("brawl") ||
                pkg.contains("cod") || pkg.contains("pubg") || pkg.contains("freefire") ||
                pkg.contains("epic") || pkg.contains("steam") || pkg.contains("play.games") ->
                return AppCategory.GAMES
        }

        // Fall back to Android's native app category
        try {
            val ai = pm.getApplicationInfo(packageName, 0)
            when (ai.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.CREATIVITY
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS -> return AppCategory.TRAVEL
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> return AppCategory.UTILITIES
            }
        } catch (_: Exception) {
        }

        if (lbl.contains("juego") || lbl.contains("game")) return AppCategory.GAMES
        if (lbl.contains("foto") || lbl.contains("cámara") || lbl.contains("camera")) return AppCategory.CREATIVITY
        if (lbl.contains("música") || lbl.contains("music") || lbl.contains("video")) return AppCategory.ENTERTAINMENT
        return AppCategory.OTHER
    }
}
