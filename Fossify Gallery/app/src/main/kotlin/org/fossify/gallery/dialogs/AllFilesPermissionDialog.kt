package org.fossify.gallery.dialogs

import android.util.TypedValue
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.getAlertDialogBuilder
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.setupDialogStuff
import org.fossify.gallery.R

class AllFilesPermissionDialog(
    val activity: BaseSimpleActivity, message: String = "", val callback: (result: Boolean) -> Unit, val neutralPressed: () -> Unit
) {
    private var dialog: AlertDialog? = null

    init {
        val view = activity.layoutInflater.inflate(R.layout.dialog_all_files_permission, null)
        val messageView = view.findViewById<TextView>(R.id.message)
        messageView.text = message
        val fontScale = activity.resources.configuration.fontScale
        if (fontScale > 1.25f) {
            messageView.setTextSize(TypedValue.COMPLEX_UNIT_PX, messageView.textSize * (1.25f / fontScale))
        }

        view.findViewById<Button>(R.id.all_files).apply {
            setTextColor(activity.getProperPrimaryColor())
            setOnClickListener { positivePressed() }
        }
        view.findViewById<Button>(R.id.media_only).apply {
            setTextColor(activity.getProperPrimaryColor())
            setOnClickListener {
                dialog?.dismiss()
                neutralPressed()
            }
        }

        activity.getAlertDialogBuilder().apply {
            activity.setupDialogStuff(view, this) { alertDialog ->
                dialog = alertDialog
            }
        }
    }

    private fun positivePressed() {
        dialog?.dismiss()
        callback(true)
    }
}
