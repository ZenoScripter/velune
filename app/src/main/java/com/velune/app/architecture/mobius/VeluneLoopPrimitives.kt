package com.velune.app.architecture.mobius

data class VeluneNext<Model, Effect>(
    val model: Model,
    val effects: Set<Effect> = emptySet()
) {
    companion object {
        fun <Model, Effect> next(model: Model): VeluneNext<Model, Effect> = VeluneNext(model)

        fun <Model, Effect> dispatch(model: Model, vararg effects: Effect): VeluneNext<Model, Effect> =
            VeluneNext(model, effects.toSet())
    }
}

fun interface VeluneInit<Model, Effect> {
    fun init(model: Model): VeluneNext<Model, Effect>
}

fun interface VeluneUpdate<Model, Event, Effect> {
    fun update(model: Model, event: Event): VeluneNext<Model, Effect>
}

fun interface VeluneViewMapper<Model, ViewData> {
    fun map(model: Model): ViewData
}
