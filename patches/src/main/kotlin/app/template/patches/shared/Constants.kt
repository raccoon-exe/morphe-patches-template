package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ANIFAM = Compatibility(
        name = "AniFam",
        packageName = "net.anifam.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE50914,
        targets = listOf(
            AppTarget(
                version = "0.2.20"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
