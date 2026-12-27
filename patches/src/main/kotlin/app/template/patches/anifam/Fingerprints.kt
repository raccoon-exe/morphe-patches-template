package app.template.patches.anifam

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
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

object BottomNavTabsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf("L"),
    filters = listOf(
        literal(2138859973),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lnet/anifam/app/core/network/dto/FeaturesDto;",
            type = "Ljava/lang/Boolean;"
        )
    )
)

object ProfileLazyColumnFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$LazyColumn"),
        string("header"),
        string("benefits"),
        string("check_updates")
    )
)

object ProfileMenuFilterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lnet/anifam/app/core/network/dto/FeaturesDto;"
        ),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            parameters = listOf("Ljava/lang/Object;")
        )
    )
)

object AppOnCreateFingerprint : Fingerprint(
    definingClass = "Lnet/anifam/app/App;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList()
)

object ThemeColorsClassFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(4294710302L),
        literal(4279308561L)
    )
)

object ThemePaletteInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "J", "J", "J", "J", "J", "J", "J", "J", "J", "J", "J")
)

object SettingsMainListFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        literal(-2141037443),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("L", "L", "I")
        )
    )
)

object SettingsItemClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "name",
            returnType = "Ljava/lang/String;"
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            name = "setValue",
            parameters = listOf("Ljava/lang/Object;")
        )
    )
)
