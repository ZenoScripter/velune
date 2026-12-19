package com.velune.app.domain

import org.json.JSONArray
import org.json.JSONObject

enum class HomeCompositionMode(val storageId: String) {
    Original("original"),
    Custom("custom"),
    Velune("velune");

    companion object {
        fun from(value: String?): HomeCompositionMode =
            entries.firstOrNull { it.storageId == value } ?: Original
    }
}

sealed interface HomeBlock {
    val storageId: String

    data class Section(val id: HomeSectionId) : HomeBlock {
        override val storageId: String get() = id.storageId
    }

    data object SkinFeed : HomeBlock {
        override val storageId: String = "skin_feed"
    }

    companion object {
        fun from(value: String?): HomeBlock? =
            if (value == SkinFeed.storageId) SkinFeed else HomeSectionId.from(value)?.let(::Section)
    }
}

object VeluneHomeCatalog {
    private val SkinsWithOwnFeed = setOf(
        VeluneSkin.AppleMusicStyle,
        VeluneSkin.YouTubeMusicStyle,
        VeluneSkin.QobuzStyle,
        VeluneSkin.Atelier,
        VeluneSkin.Mono
    )

    fun hasOwnFeed(skin: VeluneSkin): Boolean = skin in SkinsWithOwnFeed

    fun availableBlocks(skin: VeluneSkin): List<HomeBlock> = buildList {
        if (hasOwnFeed(skin)) add(HomeBlock.SkinFeed)
        addAll(veluneBlocks(skin))
    }

    fun veluneBlocks(skin: VeluneSkin): List<HomeBlock> =
        VeluneHomeStudioSettings.defaultLayout(HomeStyle.Original).order
            .filterNot { skin == VeluneSkin.SpotifyStyle && it == HomeSectionId.GenreChips }
            .map(HomeBlock::Section)

    fun originalBlocks(skin: VeluneSkin, studio: VeluneHomeStudioSettings): List<HomeBlock> {
        if (hasOwnFeed(skin)) return listOf(HomeBlock.SkinFeed)
        val supported = veluneBlocks(skin).toSet()
        val layout = studio.activeLayout()
        return layout.renderOrder()
            .filterNot(layout::isHidden)
            .map(HomeBlock::Section)
            .filter { it in supported }
    }
}

data class SkinHomeComposition(
    val mode: HomeCompositionMode = HomeCompositionMode.Original,
    val customBlocks: List<HomeBlock>? = null
) {
    fun isDefault(): Boolean = mode == HomeCompositionMode.Original && customBlocks == null
}

data class VeluneHomeCompositionSettings(
    val skins: Map<VeluneSkin, SkinHomeComposition> = emptyMap()
) {
    fun forSkin(skin: VeluneSkin): SkinHomeComposition = skins[skin] ?: SkinHomeComposition()

    fun modeFor(skin: VeluneSkin): HomeCompositionMode = forSkin(skin).mode

    fun resolvedBlocks(skin: VeluneSkin, studio: VeluneHomeStudioSettings): List<HomeBlock>? {
        val composition = forSkin(skin)
        return when (composition.mode) {
            HomeCompositionMode.Original -> null
            HomeCompositionMode.Velune -> VeluneHomeCatalog.veluneBlocks(skin)
            HomeCompositionMode.Custom ->
                sanitize(skin, composition.customBlocks ?: VeluneHomeCatalog.originalBlocks(skin, studio))
        }
    }

    fun withMode(skin: VeluneSkin, mode: HomeCompositionMode): VeluneHomeCompositionSettings =
        updated(skin, forSkin(skin).copy(mode = mode))

    fun withCustomBlocks(skin: VeluneSkin, blocks: List<HomeBlock>): VeluneHomeCompositionSettings =
        updated(skin, SkinHomeComposition(HomeCompositionMode.Custom, sanitize(skin, blocks)))

    fun reset(skin: VeluneSkin): VeluneHomeCompositionSettings = copy(skins = skins - skin)

    fun normalized(): VeluneHomeCompositionSettings = copy(
        skins = skins
            .mapValues { (skin, value) -> value.copy(customBlocks = value.customBlocks?.let { sanitize(skin, it) }) }
            .filterValues { !it.isDefault() }
    )

    fun encode(): String = JSONObject().apply {
        put("version", STORAGE_VERSION)
        put("skins", JSONObject().apply {
            normalized().skins.forEach { (skin, value) ->
                put(skin.name, JSONObject().apply {
                    put("mode", value.mode.storageId)
                    value.customBlocks?.let { blocks -> put("blocks", JSONArray(blocks.map { it.storageId })) }
                })
            }
        })
    }.toString()

    private fun updated(skin: VeluneSkin, value: SkinHomeComposition): VeluneHomeCompositionSettings =
        copy(skins = if (value.isDefault()) skins - skin else skins + (skin to value))

    private fun sanitize(skin: VeluneSkin, blocks: List<HomeBlock>): List<HomeBlock> {
        val supported = VeluneHomeCatalog.availableBlocks(skin).toSet()
        return blocks.distinct().filter { it in supported }
    }

    companion object {
        const val STORAGE_VERSION = 1

        fun decode(raw: String?): VeluneHomeCompositionSettings {
            if (raw.isNullOrBlank()) return VeluneHomeCompositionSettings()
            return runCatching {
                val skinsJson = JSONObject(raw).optJSONObject("skins") ?: JSONObject()
                val skins = buildMap {
                    skinsJson.keys().forEach { key ->
                        val skin = VeluneSkin.entries.firstOrNull { it.name == key } ?: return@forEach
                        val json = skinsJson.optJSONObject(key) ?: return@forEach
                        val blocks = json.optJSONArray("blocks")?.let { array ->
                            (0 until array.length()).mapNotNull { HomeBlock.from(array.optString(it)) }
                        }
                        put(skin, SkinHomeComposition(HomeCompositionMode.from(json.optString("mode")), blocks))
                    }
                }
                VeluneHomeCompositionSettings(skins).normalized()
            }.getOrDefault(VeluneHomeCompositionSettings())
        }
    }
}
