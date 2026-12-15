package com.mousetv.core.model

data class MappingProfile(
    val id: String,
    val name: String,
    val targetPackageName: String? = null,
    val bindings: List<MappingBinding> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class MappingBinding(
    val id: String,
    val trigger: InputTrigger,
    val action: OutputAction,
    val enabled: Boolean = true
)

sealed interface InputTrigger {
    data class Key(val keyCode: Int, val requiredModifiers: Set<KeyModifier> = emptySet()) : InputTrigger
    data class MouseButton(val button: PointerButtonType) : InputTrigger
    data class GamepadButton(val buttonCode: Int) : InputTrigger
    data class GamepadAxis(
        val axisCode: Int,
        val direction: AxisDirection,
        val threshold: Float = 0.55f
    ) : InputTrigger
}

enum class AxisDirection { NEGATIVE, POSITIVE }

sealed interface OutputAction {
    data class Tap(val xPercent: Float, val yPercent: Float) : OutputAction
    data class LongPress(val xPercent: Float, val yPercent: Float, val durationMillis: Long = 600) : OutputAction
    data class Swipe(
        val startXPercent: Float,
        val startYPercent: Float,
        val endXPercent: Float,
        val endYPercent: Float,
        val durationMillis: Long = 250
    ) : OutputAction
    data class VirtualButton(val xPercent: Float, val yPercent: Float) : OutputAction
}

/** A capability is reported only after the selected backend has been checked on this device. */
data class OutputCapabilities(
    val tap: Boolean = false,
    val longPress: Boolean = false,
    val swipe: Boolean = false,
    val multiTouch: Boolean = false,
    val reasonUnavailable: String? = null
)
