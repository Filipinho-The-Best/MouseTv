package com.mousetv.core.mapping

import com.mousetv.core.model.InputTrigger
import com.mousetv.core.model.MappingBinding
import com.mousetv.core.model.MappingProfile
import com.mousetv.core.model.OutputAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MappingValidatorTest {
    @Test
    fun acceptsTapCoordinatesWithinScreenPercentages() {
        val profile = MappingProfile(
            id = "default",
            name = "Default",
            bindings = listOf(
                MappingBinding(
                    id = "jump",
                    trigger = InputTrigger.Key(keyCode = 62),
                    action = OutputAction.Tap(50f, 95f)
                )
            )
        )

        assertTrue(MappingValidator.validate(profile).isEmpty())
    }

    @Test
    fun rejectsCoordinatesOutsideScreenPercentages() {
        val profile = MappingProfile(
            id = "default",
            name = "Default",
            bindings = listOf(
                MappingBinding(
                    id = "bad",
                    trigger = InputTrigger.MouseButton(
                        com.mousetv.core.model.PointerButtonType.PRIMARY
                    ),
                    action = OutputAction.Tap(-1f, 120f)
                )
            )
        )

        assertEquals(1, MappingValidator.validate(profile).size)
    }

    @Test
    fun rejectsBlankProfileName() {
        val profile = MappingProfile(id = "default", name = " ")

        assertTrue(MappingValidator.validate(profile).any { it.contains("name") })
    }
}
