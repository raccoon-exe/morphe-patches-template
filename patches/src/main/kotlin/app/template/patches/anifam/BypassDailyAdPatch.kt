package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM

@Suppress("unused")
val bypassDailyAdPatch = patch(
    name = "Bypass daily ad gate",
    description = "Bypasses the once-a-day Support AniFam ad requirement.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    execute {
        SupportGateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
