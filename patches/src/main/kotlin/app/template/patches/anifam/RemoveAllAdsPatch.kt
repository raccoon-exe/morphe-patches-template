package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removeAllAdsPatch = patch(
    name = "Remove all ads",
    description = "Disables app-open, interstitial, native, and preroll ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    execute {
        val match = AdsConfigResolverFingerprint.instructionMatches.last()
        val register = (match.instruction as OneRegisterInstruction).registerA

        AdsConfigResolverFingerprint.method.replaceInstruction(
            match.index,
            "const/4 v$register, 0x0"
        )
    }
}
