package app.template.patches.anifam

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object SupportGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L", "Z", "Z", "L", "J", "Ljava/lang/String;"),
    filters = listOf(
        string("progress"),
        literal(86400000L)
    )
)

object AdsConfigResolverFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L",
    parameters = listOf(
        "Lnet/anifam/app/core/network/dto/AdsConfigDto;",
        "Lnet/anifam/app/core/network/dto/AdEntitlementsDto;"
    ),
    filters = listOf(
        string("config"),
        string("entitlements"),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "Lnet/anifam/app/core/network/dto/AdsConfigDto;",
            type = "Z"
        )
    )
)

object UpdateCheckerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Lnet/anifam/app/core/network/dto/AppConfigDto;"
        ),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z"
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lnet/anifam/app/core/network/dto/AppConfigDto;",
            type = "Lnet/anifam/app/core/network/dto/LatestVersionDto;"
        ),
        fieldAccess(
            opcode = Opcode.IGET,
            definingClass = "Lnet/anifam/app/core/network/dto/LatestVersionDto;",
            type = "I"
        )
    )
)

object FirebaseAnalyticsGetInstanceFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "getInstance",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
)
