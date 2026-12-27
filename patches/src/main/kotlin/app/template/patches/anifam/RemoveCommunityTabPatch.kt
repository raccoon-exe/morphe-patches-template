package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/RacanimeExtension;"

@Suppress("unused")
val removeCommunityTabPatch = patch(
    name = "Remove Community tab",
    description = "Removes the Community tab from the bottom navigation bar.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    extendWith("extensions/extension.mpe")

    execute {
        val method = BottomNavTabsFingerprint.method
        val instructions = method.implementation!!.instructions
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val returnReg = (instructions[returnIndex] as OneRegisterInstruction).registerA

        method.addInstructions(
            returnIndex,
            """
                invoke-static { v$returnReg }, $EXTENSION_CLASS->filterCommunityTab(Ljava/util/List;)Ljava/util/List;
                move-result-object v$returnReg
            """
        )
    }
}
