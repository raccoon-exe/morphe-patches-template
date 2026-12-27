package app.template.patches.anifam

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object SupportGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L", "Z", "Z", "L", "J", "Ljava/lang/String;"),
    filters = listOf(
        string("progress"),
        literal(86400000L)
    )
)
