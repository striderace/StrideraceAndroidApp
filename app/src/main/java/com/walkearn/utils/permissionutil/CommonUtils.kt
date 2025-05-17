import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object CommonUtils {
    const val REQUEST_PERMISSION_SETTING = 2

    @JvmStatic
    fun openSettingForPermission(context: Activity) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", context.packageName, null)
        intent.data = uri
        context.startActivityForResult(intent, REQUEST_PERMISSION_SETTING)
    }
}
