package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Firebase Analytics initialization and event logging.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    execute {
        FirebaseAnalyticsGetInstanceFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
