package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/template/extension/RacanimeExtension;"

@Suppress("unused")
val removeZrcAndBenefitsPatch = patch(
    name = "Remove ZRC & Benefits",
    description = "Removes 'How to earn ZRC', ZRC points/ranks, and the 'Your benefits' section while keeping sign-in and sign-up intact.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    extendWith("extensions/extension.mpe")

    execute {
        val lazyMethod = ProfileLazyColumnFingerprint.method
        val lazyInstructions = lazyMethod.implementation!!.instructions

        // 1. Remove the "benefits" LazyColumn item in Profile by nulling f0Var before the null check.
        val benefitsStrIdx = lazyInstructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as? StringReference)?.string == "benefits"
        }
        for (i in benefitsStrIdx downTo maxOf(0, benefitsStrIdx - 12)) {
            val insn = lazyInstructions[i]
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val reg = (insn as OneRegisterInstruction).registerA
                lazyMethod.replaceInstruction(i, "const/4 v$reg, 0x0")
                break
            }
        }

        // 2. Remove "PointsGuide" ("How to earn ZRC") from the Profile menu ArrayList.
        val updatedInstructions = lazyMethod.implementation!!.instructions
        for (i in updatedInstructions.indices) {
            val insn = updatedInstructions[i]
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val fieldRef = (insn as ReferenceInstruction).reference as? FieldReference
                if (fieldRef?.type == "Ljava/util/ArrayList;") {
                    val reg = (insn as OneRegisterInstruction).registerA
                    lazyMethod.addInstructions(
                        i + 1,
                        """
                            invoke-static { v$reg }, $EXTENSION_CLASS->removePointsGuide(Ljava/util/List;)V
                        """
                    )
                    break
                }
            }
        }
    }
}
