package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableUpdaterPatch = patch(
    name = "Disable in-app updater",
    description = "Disables update banners and forced update prompts that fail on re-signed patched APKs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    execute {
        val matches = UpdateCheckerFingerprint.instructionMatches
        val appConfigMatch = matches[0]
        val forceFlagMatch = matches[1]

        val appConfigReg = (appConfigMatch.instruction as OneRegisterInstruction).registerA
        val forceFlagReg = (forceFlagMatch.instruction as OneRegisterInstruction).registerA

        UpdateCheckerFingerprint.method.apply {
            replaceInstruction(appConfigMatch.index, "const/4 v$appConfigReg, 0x0")
            replaceInstruction(forceFlagMatch.index, "const/4 v$forceFlagReg, 0x0")
        }
    }
}
