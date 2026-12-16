package app.morphe.patches.all.misc.processtext

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val PROCESS_TEXT_ACTION = "android.intent.action.PROCESS_TEXT"

@Suppress("unused")
val removeProcessTextPatch = resourcePatch(
    name = "Remove text selection menu entry",
    description = "Removes the app's integration from Android's text selection context menu (PROCESS_TEXT).",
    default = false,
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val actions = document.getElementsByTagName("action")

            val processTextActions = (0 until actions.length)
                .map { actions.item(it) }
                .filterIsInstance<Element>()
                .filter { it.getAttribute("android:name") == PROCESS_TEXT_ACTION }

            if (processTextActions.isEmpty()) {
                throw PatchException("No PROCESS_TEXT intent filter found in AndroidManifest.xml.")
            }

            for (action in processTextActions) {
                val intentFilter = action.parentNode as? Element ?: continue
                if (intentFilter.tagName != "intent-filter") continue

                val siblingActions = intentFilter.getElementsByTagName("action")
                if (siblingActions.length > 1) {
                    intentFilter.removeChild(action)
                } else {
                    intentFilter.parentNode?.removeChild(intentFilter)
                }
            }
        }
    }
}
