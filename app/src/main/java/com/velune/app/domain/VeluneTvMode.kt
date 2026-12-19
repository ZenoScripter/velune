package com.velune.app.domain

enum class VeluneTvMode(val storageId: String) {
    Auto("auto"),
    Always("always"),
    Never("never");

    fun activeOn(television: Boolean): Boolean = when (this) {
        Auto -> television
        Always -> true
        Never -> false
    }

    companion object {
        fun from(value: String?): VeluneTvMode = entries.firstOrNull { it.storageId == value } ?: Auto
    }
}
