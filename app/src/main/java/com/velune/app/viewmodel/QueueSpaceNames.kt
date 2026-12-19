package com.velune.app.viewmodel

import com.velune.app.ui.i18n.VeluneStrings
import com.velune.app.player.queue.QueueSpaceSummary

internal fun queueSpaceDisplayName(space: QueueSpaceSummary?, strings: VeluneStrings): String =
    space?.name?.trim()?.takeIf { it.isNotEmpty() } ?: strings.queueSpaceDefaultName

internal fun duplicatedQueueSpaceName(name: String): String = "$name 2"
