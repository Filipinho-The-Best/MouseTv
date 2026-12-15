package com.mousetv.core.mapping

import com.mousetv.core.model.MappingProfile
import com.mousetv.core.model.OutputAction

object MappingValidator {
    fun validate(profile: MappingProfile): List<String> = buildList {
        if (profile.id.isBlank()) add("Profile ID cannot be blank.")
        if (profile.name.isBlank()) add("Profile name cannot be blank.")

        profile.bindings.forEachIndexed { index, binding ->
            when (val action = binding.action) {
                is OutputAction.Tap -> {
                    if (!action.xPercent.isPercent() || !action.yPercent.isPercent()) {
                        add("Binding $index: tap coordinates must be between 0 and 100.")
                    }
                }
                is OutputAction.LongPress -> {
                    if (!action.xPercent.isPercent() || !action.yPercent.isPercent()) {
                        add("Binding $index: long-press coordinates must be between 0 and 100.")
                    }
                    if (action.durationMillis <= 0) add("Binding $index: duration must be positive.")
                }
                is OutputAction.Swipe -> {
                    if (!action.startXPercent.isPercent() || !action.startYPercent.isPercent() ||
                        !action.endXPercent.isPercent() || !action.endYPercent.isPercent()
                    ) add("Binding $index: swipe coordinates must be between 0 and 100.")
                    if (action.durationMillis <= 0) add("Binding $index: duration must be positive.")
                }
                is OutputAction.VirtualButton -> {
                    if (!action.xPercent.isPercent() || !action.yPercent.isPercent()) {
                        add("Binding $index: virtual button coordinates must be between 0 and 100.")
                    }
                }
            }
        }
    }

    private fun Float.isPercent(): Boolean = isFinite() && this in 0f..100f
}
