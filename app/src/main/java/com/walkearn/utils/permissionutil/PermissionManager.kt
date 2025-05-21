import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.text.TextUtils
import android.util.Log
import androidx.annotation.StringRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

object PermissionManager {

    const val RUNTIME_PERMISSION = 23
    var dialog: AlertDialog? = null

    interface PermissionListener {
        fun onPermissionsGranted(perms: List<String>)
        fun onPermissionsDenied(perms: List<String>)
        fun onPermissionNeverAsked(perms: List<String>)
    }

    @JvmStatic
    fun hasPermissions(context: Context?, vararg perms: String): Boolean {
        try {
            perms.forEach { perm ->
                if (context != null) {
                    val hasPerm = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
                    if (!hasPerm) return false
                }
            }
        } catch (_: Exception) {
        }
        return true
    }

    @JvmStatic
    fun requestPermissions(
        obj: Any,
        listener: PermissionListener,
        rationale: String,
        vararg perms: String
    ) {
        requestPermissions(obj, listener, rationale, android.R.string.ok, android.R.string.cancel, *perms)
    }

    @JvmStatic
    fun requestPermissions(
        obj: Any,
        listener: PermissionListener,
        rationale: String,
        @StringRes positiveButton: Int,
        @StringRes negativeButton: Int,
        vararg perms: String
    ) {
        checkCallingObjectSuitability(obj)

        val activity = getActivity(obj) ?: return
        val sharedPreferences = activity.getSharedPreferences("permission_preference", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        var shouldShowRationale = false
        perms.forEach { perm ->
            shouldShowRationale = shouldShowRationale || shouldShowRequestPermissionRationale(obj, perm)
        }

        if (shouldShowRationale && !TextUtils.isEmpty(rationale)) {
            executePermissionsRequest(obj, perms, RUNTIME_PERMISSION)
        } else {
            var grantedCount = 0
            var neverAskedCount = 0
            val neverAskedPerms = mutableListOf<String>()

            perms.forEach { perm ->
                if (!hasPermissions(activity, perm)) {
                    val isRational = shouldShowRequestPermissionRationale(obj, perm)
                    if (!isRational) {
                        if (sharedPreferences.getBoolean(perm, false)) {
                            neverAskedPerms.add(perm)
                            neverAskedCount++
                        } else {
                            editor.putBoolean(perm, true).apply()
                        }
                    }
                } else {
                    grantedCount++
                }
            }

            if (grantedCount + neverAskedCount == perms.size) {
                // Uncomment if you want to notify about never asked permissions
                // listener.onPermissionNeverAsked(neverAskedPerms)
            } else {
                executePermissionsRequest(obj, perms, RUNTIME_PERMISSION)
            }
        }
    }

    @JvmStatic
    fun onRequestPermissionsResult(
        obj: Any,
        callbacks: PermissionListener,
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        Log.i("PermissionManager", "Allow   $requestCode")
        if (requestCode == RUNTIME_PERMISSION) {
            checkCallingObjectSuitability(obj)

            val granted = mutableListOf<String>()
            val denied = mutableListOf<String>()
            val activity = getActivity(obj)

            permissions.forEachIndexed { i, perm ->
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    Log.i("PermissionManager", "Allow")
                    granted.add(perm)
                } else {
                    Log.i("PermissionManager", "Deny")
                    if (activity != null && hasPermissions(activity, perm)) {
                        granted.add(perm)
                    } else {
                        denied.add(perm)
                    }
                }
            }

            if (granted.isNotEmpty()) {
                callbacks.onPermissionsGranted(granted)
            }
            if (denied.isNotEmpty()) {
                callbacks.onPermissionsDenied(denied)
            }
        }
    }

    private fun shouldShowRequestPermissionRationale(obj: Any, perm: String): Boolean {
        return when (obj) {
            is Activity -> ActivityCompat.shouldShowRequestPermissionRationale(obj, perm)
            is Fragment -> obj.shouldShowRequestPermissionRationale(perm)
            else -> false
        }
    }

    private fun executePermissionsRequest(obj: Any, perms: Array<out String>, requestCode: Int) {
        checkCallingObjectSuitability(obj)
        when (obj) {
            is Activity -> ActivityCompat.requestPermissions(obj, perms, requestCode)
            is Fragment -> obj.requestPermissions(perms, requestCode)
        }
    }

    private fun getActivity(obj: Any): Activity? {
        return when (obj) {
            is Activity -> obj
            is Fragment -> obj.activity
            else -> null
        }
    }

    private fun checkCallingObjectSuitability(obj: Any) {
        if (obj !is Fragment && obj !is Activity) {
            throw IllegalArgumentException("Caller must be an Activity or a Fragment.")
        }
    }
}
