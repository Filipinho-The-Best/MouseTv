package com.mousetv.core.model

/** Platform-neutral events emitted by device adapters. Coordinates are in screen pixels. */
sealed interface InputEvent {
    val deviceId: Int
    val eventTimeMillis: Long

    data class PointerButton(
        override val deviceId: Int,
        override val eventTimeMillis: Long,
        val x: Float,
        val y: Float,
        val button: PointerButtonType,
        val pressed: Boolean
    ) : InputEvent

    data class PointerMove(
        override val deviceId: Int,
        override val eventTimeMillis: Long,
        val x: Float,
        val y: Float
    ) : InputEvent

    data class Key(
        override val deviceId: Int,
        override val eventTimeMillis: Long,
        val keyCode: Int,
        val pressed: Boolean,
        val repeatCount: Int = 0,
        val modifiers: Set<KeyModifier> = emptySet()
    ) : InputEvent

    data class GamepadButton(
        override val deviceId: Int,
        override val eventTimeMillis: Long,
        val buttonCode: Int,
        val pressed: Boolean
    ) : InputEvent

    data class GamepadAxis(
        override val deviceId: Int,
        override val eventTimeMillis: Long,
        val axisCode: Int,
        val value: Float
    ) : InputEvent
}

enum class PointerButtonType { PRIMARY, SECONDARY, MIDDLE, BACK, FORWARD, UNKNOWN }
enum class KeyModifier { SHIFT, CTRL, ALT, META }
