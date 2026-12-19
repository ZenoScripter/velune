package com.velune.app.ui.i18n

enum class MusicExperienceText {
    RewindSubtitle, Chapters, Coverage, Private, HealthTitle, HealthSubtitle,
    Scan, Issues, Repair, RepairBody, Missing, Empty, Unreadable, Incomplete,
    Permission, Unavailable, ScanHint, ActiveDays
}

fun VeluneStrings.musicExperience(key: MusicExperienceText): String =
    VeluneL10n.app(code)[VeluneL10n.camelToXmlKey("music_experience", key.name)]
