package app.template.patches.anifam

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_ANIFAM
import org.w3c.dom.Element
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private val BRANDED_STRING_KEYS = setOf(
    "crash_subject",
    "crash_title",
    "profile_update_message",
    "support_gate_message",
    "support_gate_step_back",
    "support_gate_title",
    "update_failed_signature",
    "update_permission_message",
    "w2g_invite_code_text",
    "w2g_voice_guide_step5"
)

@Suppress("unused")
val rebrandPatch = resourcePatch(
    name = "Rebrand to racanime",
    description = "Rebrands the app name, UI strings, and header logo to racanime.",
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
                if (key == "app_name") {
                    node.textContent = targetName
                } else if (key in BRANDED_STRING_KEYS) {
                    node.textContent = node.textContent.replace("AniFam", targetName)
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
