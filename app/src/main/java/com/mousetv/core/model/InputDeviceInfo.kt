package com.mousetv.core.model

/** Describes a physical input device without assuming every device supports every control. */
data class InputDeviceInfo(
    val id: Int,
    val name: String,
    val sources: Set<InputSource>,
    val isExternal: Boolean,
    val isConnected: Boolean = true
)

enum class InputSource {
    MOUSE,
    KEYBOARD,
    GAMEPAD,
    JOYSTICK,
    DPAD,
    UNKNOWN
}
