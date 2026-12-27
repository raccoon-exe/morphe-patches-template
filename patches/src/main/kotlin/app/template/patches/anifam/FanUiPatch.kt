package app.template.patches.anifam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/template/extension/RacanimeExtension;"

@Suppress("unused")
val fanUiPatch = patch(
    name = "fanui",
    description = "Adds a Settings toggle to switch the entire UI to a Netflix + Apple Glass design.",
    default = false
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Initialize FanUI state from SharedPreferences on App.onCreate().
        AppOnCreateFingerprint.method.addInstructions(
            1,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->initFanUi(Landroid/content/Context;)V
            """
        )

        // 2. Hook ThemeColors class (p207x7/c) to return Netflix + Apple Glass colors when enabled.
        val themeClass = ThemeColorsClassFingerprint.classDef
        val clinitInstructions = ThemeColorsClassFingerprint.method.implementation!!.instructions
        val accentStateField = clinitInstructions.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.SPUT_OBJECT) {
                (insn as ReferenceInstruction).reference as? FieldReference
            } else null
        }

        // Identify palette fields from the first (L)J methods in ThemeColors class.
        // Map each (L)J method by the field it reads from ThemePalette (p207x7/d).
        val paletteMethods = themeClass.methods.filter {
            it.returnType == "J" && it.parameters.size == 1 && it.parameters[0].type.startsWith("L")
        }
        var paletteClassType: String? = null
        val methodToField = mutableMapOf<String, String>()
        for (m in paletteMethods) {
            val insns = m.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.IGET_WIDE) {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    paletteClassType = ref.definingClass
                    methodToField[m.name] = ref.name
                    break
                }
            }
        }

        // Determine field order from ThemePalette.<init>(ZJJJJJJJJJJJ)V.
        val orderedFields = mutableListOf<String>()
        val initMethod = ThemePaletteInitFingerprint.method
        for (insn in initMethod.implementation!!.instructions) {
            if (insn.opcode == Opcode.IPUT_WIDE) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                orderedFields.add(ref.name)
            }
        }

        // Field order in ThemePalette.<init>:
        // 0: background, 1: surface, 2: surfaceVariant, 3: border, 4: elevated,
        // 5: textPrimary, 6: textSecondary, 7: textMuted, 8: divider, 9: dark, 10: accent
        val fieldIndexToGetter = mapOf(
            0 to "getFanUiBackground",
            1 to "getFanUiSurface",
            2 to "getFanUiSurfaceElevated",
            3 to "getFanUiBorder",
            4 to "getFanUiSurfaceElevated",
            5 to "getFanUiTextPrimary",
            6 to "getFanUiTextSecondary",
            7 to "getFanUiTextMuted",
            8 to "getFanUiDivider",
            10 to "getFanUiAccent"
        )

        for (m in themeClass.methods) {
            val getter: String? = when {
                m.returnType == "J" && m.parameters.isEmpty() -> {
                    // Only hook a() (reads MutableState via SGET_OBJECT), NOT d() (contrast text color).
                    val isAccentGetter = m.implementation?.instructions?.any { it.opcode == Opcode.SGET_OBJECT } == true
                    if (isAccentGetter) "getFanUiAccent" else null
                }
                m.returnType == "J" && m.parameters.size == 1 -> {
                    val fName = methodToField[m.name]
                    val idx = if (fName != null) orderedFields.indexOf(fName) else -1
                    fieldIndexToGetter[idx]
                }
                else -> null
            }
            if (getter != null) {
                val firstInsn = m.implementation!!.instructions.first()
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $EXTENSION_CLASS->isFanUiEnabled()Z
                        move-result v0
                        if-eqz v0, :original
                        invoke-static {}, $EXTENSION_CLASS->$getter()J
                        move-result-wide v0
                        return-wide v0
                    """,
                    ExternalLabel("original", firstInsn)
                )
            }
        }

        // 3. Hook the exact click handler class (T7/p) instantiated by SettingsMainListFingerprint.
        val settingsMethod = SettingsMainListFingerprint.method
        val initCallMatch = SettingsMainListFingerprint.instructionMatches[1]
        val initRef = (initCallMatch.instruction as ReferenceInstruction).reference as MethodReference
        val clickFp = app.morphe.patcher.Fingerprint(
            definingClass = initRef.definingClass,
            returnType = "Ljava/lang/Object;",
            parameters = emptyList()
        )
        val clickClassDef = clickFp.classDef
        val clickMethod = clickFp.method
        val intField = clickClassDef.instanceFields.first { it.type == "I" }
        val objFields = clickClassDef.instanceFields.filter { it.type == "Ljava/lang/Object;" }
        val firstObjField = objFields[0]
        val clickInsns = clickMethod.implementation!!.instructions
        val unitFieldRef = clickInsns.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.SGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass != "Ljava/lang/Boolean;" && ref.type == ref.definingClass) ref else null
            } else null
        }
        val firstClickInsn = clickInsns.first()
        clickMethod.addInstructionsWithLabels(
            0,
            """
                iget v0, p0, ${intField.definingClass}->${intField.name}:I
                const/4 v1, 0x5
                if-ne v0, v1, :continue_normal
                iget-object v0, p0, ${firstObjField.definingClass}->${firstObjField.name}:Ljava/lang/Object;
                if-nez v0, :continue_normal
                invoke-static {}, $EXTENSION_CLASS->toggleFanUi()Z
                move-result v0
                sget-object v1, ${accentStateField.definingClass}->${accentStateField.name}:${accentStateField.type}
                invoke-static { v1, v0 }, $EXTENSION_CLASS->nudgeColorState(Ljava/lang/Object;Z)V
                sget-object v0, ${unitFieldRef.definingClass}->${unitFieldRef.name}:${unitFieldRef.type}
                return-object v0
            """,
            ExternalLabel("continue_normal", firstClickInsn)
        )

        // 4. Inject the "Netflix + Apple Glass UI" row into the main Settings list (Z7/m).
        val settingsInsns = settingsMethod.implementation!!.instructions
        // Find the SettingsRow d(C2542f, String, String, L6.a, C1315o, int) call right after initCallMatch
        var rowCallIdx = -1
        for (i in initCallMatch.index until minOf(settingsInsns.size, initCallMatch.index + 35)) {
            if (settingsInsns[i].opcode == Opcode.INVOKE_STATIC || settingsInsns[i].opcode == Opcode.INVOKE_STATIC_RANGE) {
                val ref = (settingsInsns[i] as ReferenceInstruction).reference as MethodReference
                if (ref.parameterTypes.size == 6 && ref.parameterTypes[1] == "Ljava/lang/String;") {
                    rowCallIdx = i
                    break
                }
            }
        }
        if (rowCallIdx < 0) {
            error("Could not locate SettingsRow call in SettingsMainListFingerprint")
        }
        val rowInsn = settingsInsns[rowCallIdx]
        val rowRef = (rowInsn as ReferenceInstruction).reference as MethodReference
        val startReg = when (rowInsn) {
            is com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc -> rowInsn.startRegister
            is com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c -> rowInsn.registerC
            else -> error("Unexpected instruction format for settings row call: ${rowInsn.opcode}")
        }
        val clickClassName = initRef.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
        val clickInterfaceType = rowRef.parameterTypes[3]
        settingsMethod.addInstructionsWithLabels(
            rowCallIdx + 1,
            """
                invoke-static/range { v$startReg .. v$startReg }, $EXTENSION_CLASS->isPlaybackIcon(Ljava/lang/Object;)Z
                move-result v${startReg + 1}
                if-eqz v${startReg + 1}, :skip_fanui_row
                invoke-static {}, $EXTENSION_CLASS->getFanUiTitle()Ljava/lang/String;
                move-result-object v${startReg + 1}
                invoke-static {}, $EXTENSION_CLASS->getFanUiStatusSubtitle()Ljava/lang/String;
                move-result-object v${startReg + 2}
                const-string v${startReg + 3}, "$clickClassName"
                invoke-static/range { v${startReg + 3} .. v${startReg + 3} }, $EXTENSION_CLASS->createClickHandler(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v${startReg + 3}
                check-cast v${startReg + 3}, $clickInterfaceType
                const/16 v${startReg + 5}, 0x0
                invoke-static/range { v$startReg .. v${startReg + 5} }, ${rowRef.definingClass}->${rowRef.name}(${rowRef.parameterTypes.joinToString("")})${rowRef.returnType}
            """,
            ExternalLabel("skip_fanui_row", settingsMethod.getInstruction(rowCallIdx + 1))
        )
    }
}
