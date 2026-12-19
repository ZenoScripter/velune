package com.velune.app.ui.i18n

import com.velune.app.data.editorial.EditorialPick

internal fun editorialPickTitle(pick: EditorialPick, code: String): String =
    VeluneL10n.app(code)["editorial_pick_title_${pick.key}"]

internal fun editorialPickLabel(pick: EditorialPick, code: String): String =
    VeluneL10n.app(code)["editorial_pick_label_${pick.key}"]
