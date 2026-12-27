package app.template.patches.anifam

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import org.w3c.dom.Element
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private val CUSTOM_STRING_OVERRIDES = mapOf(
    "login_subtitle" to "Use your account",
    "player_premium_benefit_sync" to "Progress synced with your account",
    "register_subtitle" to "Create an account to sync your list and progress",
    "settings_accent_hint" to "Site default follows your account colour.",
    "settings_community_links" to "Links",
    "settings_playback_guest" to "Sign in to sync playback preferences.",
    "update_failed_install" to "Updates are disabled in this build.",
    "welcome_tagline" to "Your anime, synced across devices. Watch anywhere, even offline.",
    "profile_guest_message" to "Sign in to sync your list and unlock downloads.",
    "profile_points" to "",
    "profile_points_to_rank" to "",
    "profile_top_rank" to ""
)

@Suppress("unused")
val rebrandPatch = resourcePatch(
    name = "Rebrand to racanime",
    description = "Rebrands the app name, removes AniFam branding from UI strings, and replaces the header logo with racanime.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIFAM)

    val appName by stringOption(
        key = "appName",
        default = "racanime",
        title = "App name",
        description = "Custom name used to rebrand the app."
    )

    execute {
        val targetName = appName ?: "racanime"

        document("res/values/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val node = strings.item(i) as? Element ?: continue
                val key = node.getAttribute("name")
                if (key == "app_name" || key == "player_main_server") {
                    node.textContent = targetName
                } else if (key in CUSTOM_STRING_OVERRIDES) {
                    node.textContent = CUSTOM_STRING_OVERRIDES[key]
                } else if (key != "google_storage_bucket" && key != "project_id") {
                    val text = node.textContent
                    if (text.contains("AniFam", ignoreCase = true)) {
                        node.textContent = text
                            .replace("AniFam", targetName)
                            .replace("anifam.net", targetName)
                            .replace("anifam", targetName)
                    }
                }
            }
        }

        val logoFile = get("res/drawable-nodpi/anifam_logo.webp", copy = true)
        if (logoFile.exists()) {
            val loader = object {}.javaClass.classLoader
            val stream = loader?.getResourceAsStream("anifam/racanime_logo.webp")
            if (stream != null) {
                stream.use { input ->
                    Files.copy(input, logoFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }
    }
}
