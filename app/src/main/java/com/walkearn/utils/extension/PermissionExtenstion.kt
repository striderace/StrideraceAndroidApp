package com.walkearn.utils.extension

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.fragment.app.Fragment
import com.walkearn.R
import com.walkearn.ui.base.BaseFragment
import com.fondesa.kpermissions.extension.onAccepted
import com.fondesa.kpermissions.extension.onDenied
import com.fondesa.kpermissions.extension.onPermanentlyDenied
import com.fondesa.kpermissions.extension.permissionsBuilder

fun Fragment.commandDialogYesNo(title: String, message: String, callback: (Int) -> Unit) {

    try {
        val alertDialog: android.app.AlertDialog.Builder =
            android.app.AlertDialog.Builder(requireContext())
        alertDialog.setTitle("CelebSounds")
        alertDialog.setMessage("Please allow access to record audio.")

        alertDialog.setPositiveButton(
            resources.getString(R.string.btn_ok)
        ) { dialog, which ->
            callback(1)
        }
        alertDialog.setNegativeButton(
            resources.getString(R.string.btn_cancel)
        ) { dialog, which ->
            dialog.dismiss()
            callback(0)
        }
        alertDialog.show()
    } catch (e: Exception) {

    }

}

fun BaseFragment<*>.requirePermission(message: String, permission: String, callback: () -> Unit) {
    val request = this.permissionsBuilder(permission).build()
    request.onAccepted {
        callback()
    }
    request.onDenied {
        /*Toast.makeText(requireContext(), "Permission Denied", Toast.LENGTH_SHORT).show()*/
        commandDialogYesNo("You have to give microphone permission for record the audio", message) {
            if (it == 1) {
                val intent = Intent()
                intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                val uri = Uri.fromParts("package", requireActivity().packageName, null)
                intent.data = uri
                requireActivity().startActivity(intent)
            } else {
                //val bundle = Bundle()
                //navigator.load(StartRecordingFragment::class.java).setBundle(bundle).replace(false)
            }

        }
    }.onPermanentlyDenied {
        commandDialogYesNo("You have to give microphone permission for record the audio", message) {
            if (it == 1) {
                val intent = Intent()
                intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                val uri = Uri.fromParts("package", requireActivity().packageName, null)
                intent.data = uri
                requireActivity().startActivity(intent)
            } else {/*val bundle = Bundle()
               navigator.load(StartRecordingFragment::class.java).setBundle(bundle).replace(false)*/
            }

        }
    }
    request.send()
}
