package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/template/extension/RacanimeExtension;"

@Suppress("unused")
val fixSubDubPatch = bytecodePatch(
    name = "Fix Sub/Dub audio & subtitles",
    description = "Automatically selects Japanese audio + English subtitles for Sub, and English audio + subtitles Off for Dub on multi-audio streams (while keeping manual subtitle selection available)."
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Locate track field on PlayerUiState via toString().
        val toStringInsns = PlayerUiStateToStringFingerprint.method.implementation!!.instructions
        var trackField: FieldReference? = null
        for (i in toStringInsns.indices) {
            val insn = toStringInsns[i]
            if (insn.opcode == Opcode.CONST_STRING) {
                val str = ((insn as ReferenceInstruction).reference as StringReference).string
                if (str == ", track=") {
                    trackField = (i + 1 until minOf(toStringInsns.size, i + 6)).firstNotNullOfOrNull { j ->
                        if (toStringInsns[j].opcode == Opcode.IGET_OBJECT) {
                            (toStringInsns[j] as ReferenceInstruction).reference as FieldReference
                        } else null
                    }
                    break
                }
            }
        }
        if (trackField == null) {
            error("Could not locate PlayerUiState.track field")
        }

        // 2. Hook C0949g2.q(PlaybackSourceDto, boolean) to record current track ("sub"/"dub") before loading ExoPlayer.
        val playSourceMethod = PlayerViewModelPlaySourceFingerprint.method
        val playInsns = playSourceMethod.implementation!!.instructions
        val getValueInsn = playInsns.first { insn ->
            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_VIRTUAL) &&
                ((insn as ReferenceInstruction).reference as MethodReference).let {
                    it.name == "getValue" && it.parameterTypes.isEmpty()
                }
        }
        val getValueRef = (getValueInsn as ReferenceInstruction).reference as MethodReference
        val getValueInvoke = if (getValueInsn.opcode == Opcode.INVOKE_VIRTUAL) "invoke-virtual" else "invoke-interface"
        val stateFlowField = playInsns.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == playSourceMethod.definingClass && ref.type == getValueRef.definingClass) ref else null
            } else null
        }
        playSourceMethod.addInstructions(
            0,
            """
                iget-object v0, p0, ${stateFlowField.definingClass}->${stateFlowField.name}:${stateFlowField.type}
                $getValueInvoke { v0 }, ${getValueRef.definingClass}->${getValueRef.name}()${getValueRef.returnType}
                move-result-object v0
                check-cast v0, ${trackField.definingClass}
                iget-object v0, v0, ${trackField.definingClass}->${trackField.name}:${trackField.type}
                invoke-static { v0 }, $EXTENSION_CLASS->setCurrentTrack(Ljava/lang/String;)V
            """
        )

        // 3. Hook U7.i.f(o, long, boolean) to set preferred audio/subtitle languages and initial subtitle disable state.
        val loadMethod = ExoControllerMatchTrackFingerprint.classDef.methods.first {
            it.returnType == "V" &&
                it.parameters.size == 3 &&
                it.parameters[0].type.startsWith("L") &&
                it.parameters[1].type == "J" &&
                it.parameters[2].type == "Z"
        }
        val loadInsns = loadMethod.implementation!!.instructions
        val stringIputIndices = loadInsns.indices.filter { idx ->
            loadInsns[idx].opcode == Opcode.IPUT_OBJECT &&
                ((loadInsns[idx] as ReferenceInstruction).reference as FieldReference).type == "Ljava/lang/String;"
        }
        if (stringIputIndices.size < 2) {
            error("Could not locate preferred audio/subtitle fields in ExoController.f")
        }
        val subIputIdx = stringIputIndices[0]
        val audioIputIdx = stringIputIndices[1]

        // Find jVar.h(false) — the single (Z)L...; call on the TrackSelectionParameters.Builder before audio/sub fields.
        val disableTextIdx = (0 until subIputIdx).firstOrNull { idx ->
            val insn = loadInsns[idx]
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((insn as ReferenceInstruction).reference as MethodReference).let {
                    it.parameterTypes.size == 1 && it.parameterTypes[0] == "Z"
                }
        }

        // Insert from highest index to lowest index.
        val audioReg = (loadInsns[audioIputIdx] as OneRegisterInstruction).registerA
        loadMethod.addInstructions(
            audioIputIdx,
            """
                invoke-static/range { v$audioReg .. v$audioReg }, $EXTENSION_CLASS->getPreferredAudioLang(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$audioReg
            """
        )

        val subReg = (loadInsns[subIputIdx] as OneRegisterInstruction).registerA
        loadMethod.addInstructions(
            subIputIdx,
            """
                invoke-static/range { v$subReg .. v$subReg }, $EXTENSION_CLASS->getPreferredSubLang(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$subReg
            """
        )

        if (disableTextIdx != null) {
            val hInsn = loadInsns[disableTextIdx] as Instruction35c
            val boolReg = hInsn.registerD
            loadMethod.addInstructions(
                disableTextIdx,
                """
                    invoke-static/range { v$boolReg .. v$boolReg }, $EXTENSION_CLASS->shouldDisableSubtitlesInitially(Z)Z
                    move-result v$boolReg
                """
            )
        }

        // 4. Hook U7.i.a(i, ArrayList, String)Integer for flexible language/label matching ("ja"/"jpn"/"Japanese", "en"/"eng"/"English").
        val matchMethod = ExoControllerMatchTrackFingerprint.method
        val matchInsns = matchMethod.implementation!!.instructions
        val fmtCall = matchInsns.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                if (ref.parameterTypes.size == 1 && ref.parameterTypes[0] == "I") ref else null
            } else null
        }
        val fmtStringFields = matchInsns.mapNotNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == fmtCall.returnType && ref.type == "Ljava/lang/String;") ref.name else null
            } else null
        }.distinct()

        val langFieldName = fmtStringFields.getOrNull(0) ?: "b"
        val labelFieldName = fmtStringFields.getOrNull(1) ?: "d"

        // Configure track fields and check flexible match at index 0 of matchMethod (where v0..v2 and p1..p2 are clean).
        val firstMatchInsn = matchInsns.first()
        matchMethod.addInstructionsWithLabels(
            0,
            """
                const-string v0, "${fmtCall.name}"
                const-string v1, "$langFieldName"
                const-string v2, "$labelFieldName"
                invoke-static { v0, v1, v2 }, $EXTENSION_CLASS->configureTrackFields(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->findPreferredTrackOrNull(Ljava/util/ArrayList;Ljava/lang/String;)Ljava/lang/Integer;
                move-result-object v0
                if-eqz v0, :original_match
                return-object v0
            """,
            ExternalLabel("original_match", firstMatchInsn)
        )
    }
}
