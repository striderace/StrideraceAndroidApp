package com.walkearn.ui.base

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.app.ProgressDialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.walkearn.R
import com.walkearn.core.Session
import com.walkearn.exception.ApplicationException
import com.walkearn.exception.AuthenticationException
import com.walkearn.exception.ServerException
import com.walkearn.ui.activity.AuthActivity
import com.walkearn.ui.manager.ActivityBuilder
import com.walkearn.ui.manager.ActivityStarter
import com.walkearn.ui.manager.FragmentActionPerformer
import com.walkearn.ui.manager.FragmentNavigationFactory
import com.walkearn.ui.manager.Navigator
import com.walkearn.utils.hideView
import com.walkearn.utils.showView
import com.walkearn.utils.textdecorator.TextDecorator
import com.walkearn.utils.toolbar.CustomToolbar
import com.walkearn.utils.toolbar.MenuItem
import dagger.hilt.android.AndroidEntryPoint
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.inject.Inject

@AndroidEntryPoint
abstract class BaseActivity : AppCompatActivity(), HasToolbar, Navigator {

    @Inject
    lateinit var navigationFactory: FragmentNavigationFactory

    @Inject
    lateinit var activityStarter: ActivityStarter

    @Inject
    lateinit var appSession: Session

    private var toolbar: CustomToolbar? = null
    internal var progressDialog: ProgressDialog? = null
    internal var alertDialog: AlertDialog? = null

    private val view by lazy {
        createViewBinding()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(view)

        /*WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(view) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/

        FirebaseApp.initializeApp(this)
        createFirebaseToken()

        /*if (toolbar != null)
            setSupportActionBar(toolbar)*/

        setUpAlertDialog()

        progressDialog = ProgressDialog(this)
        progressDialog!!.setMessage("Please wait...")
        progressDialog!!.setCancelable(false)
        progressDialog!!.setCanceledOnTouchOutside(false)

    }


    private fun setUpAlertDialog() {
        alertDialog =
            AlertDialog.Builder(this).setPositiveButton("ok", null).setTitle(R.string.app_name)
                .create()
    }

    fun <F : BaseFragment<*>> getCurrentFragment(): F? {
        return if (findFragmentPlaceHolder() == 0) null else supportFragmentManager.findFragmentById(
            findFragmentPlaceHolder()
        ) as F?
    }

    abstract fun findFragmentPlaceHolder(): Int

    abstract fun createViewBinding(): View


    fun showErrorMessage(message: String?) {/*val f = getCurrentFragment<BaseFragment<*, *>>()
        if (f != null)
            Snackbar.make(f.getView()!!, message!!, BaseTransientBottomBar.LENGTH_SHORT).show()*/

    }

    fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun toggleLoader(show: Boolean) {

        if (show) {
            if (!progressDialog!!.isShowing) progressDialog!!.show()
        } else {
            if (progressDialog!!.isShowing) progressDialog!!.dismiss()
        }
    }

    protected fun shouldGoBack(): Boolean {
        return true
    }

    override fun onBackPressed() {
        hideKeyboard()


        val currentFragment = getCurrentFragment<BaseFragment<*>>()
        if (currentFragment == null) super.onBackPressed()
        else if (currentFragment.onBackActionPerform() && shouldGoBack()) super.onBackPressed()

        // pending animation
        // overridePendingTransition(R.anim.pop_enter, R.anim.pop_exit);

    }

    fun hideKeyboard() {
        // Check if no view has focus:

        val view = this.currentFocus
        if (view != null) {
            val inputManager =
                this.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputManager.hideSoftInputFromWindow(
                view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS
            )
        }

    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {

        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }

        return super.onOptionsItemSelected(item)
    }

    override fun setToolbar(toolbar: CustomToolbar) {
        this.toolbar = toolbar
    }

    override fun showToolbar(isVisible: Boolean): HasToolbar {
        toolbar?.let { toolbar ->
            if (isVisible) showView(toolbar)
            else hideView(toolbar)

            toolbar.reset()
        }

        return this
    }

    override fun setToolbarTitle(title: String): HasToolbar {
        toolbar?.setToolbarTitle(title)

        return this
    }

    override fun setToolbarTitle(@StringRes title: Int): HasToolbar {
        toolbar?.setToolbarTitle(title)

        return this
    }

    override fun showBackButton(isVisible: Boolean): HasToolbar {
        toolbar?.apply {
            showBackButton(isVisible)
            setOnBackButtonClickListener {
                goBack()
            }
        }

        return this
    }

    override fun setBackButtonIcon(@DrawableRes backButtonIcon: Int): HasToolbar {
        toolbar?.setBackButtonIcon(backButtonIcon)

        return this
    }

    override fun showHamburgerIcon(isVisible: Boolean): HasToolbar {
        toolbar?.showHamburgerIcon(isVisible)
        return this
    }

    override fun setOnHamburgerIconClickListener(onMenuIconClick: () -> Unit) {
        toolbar?.setOnHamburgerIconClickListener(onMenuIconClick)
    }

    override fun setHamburgerIcon(@DrawableRes hamburgerIcon: Int): HasToolbar {
        toolbar?.setHamburgerIcon(hamburgerIcon)

        return this
    }

    override fun setToolbarColor(@ColorRes color: Int): HasToolbar {
        toolbar?.setToolbarColor(color)
        return this
    }

    override fun setToolbarTitleColor(color: Int): HasToolbar {
        toolbar?.setToolbarTitleColor(color)
        return this
    }

    /**
     * This method is use to set title on the toolbar and then it will decorate the title with the help of [TextDecorator]
     *
     * Note: It has higher priority than [setToolbarTitle].
     *
     * @param title Title which you want to set on toolbar
     * @param decorateToolbarTitle It will give you [TextDecorator] instance. Call the appropriate method on it.
     * Do not call build method on it, it will be called automatically.
     * @see TextDecorator
     * */
    override fun setAndDecorateToolbarTitle(
        title: String, decorateToolbarTitle: (textDecorator: TextDecorator) -> TextDecorator
    ): HasToolbar {
        toolbar?.setAndDecorateToolbarTitle(title, decorateToolbarTitle)

        return this
    }

    override fun addMenuItems(vararg menuItems: MenuItem): HasToolbar {
        toolbar?.addMenuItems(*menuItems)

        return this
    }

    override fun updateMenuItem(
        menuItem: MenuItem, predicate: (MenuItem) -> Boolean
    ): HasToolbar {
        toolbar?.updateMenuItem(menuItem = menuItem, predicate = predicate)

        return this
    }

    override fun updateMenuItem(
        predicate: (MenuItem) -> Boolean, menuItemToUpdate: (MenuItem) -> Unit
    ): HasToolbar {
        toolbar?.updateMenuItem(predicate = predicate, menuItemToUpdate = menuItemToUpdate)

        return this
    }

    override fun setOnMenuItemClickListener(onMenuItemClick: (menuItem: MenuItem) -> Unit) {
        toolbar?.setOnMenuItemClickListener(onMenuItemClick)
    }

    override fun setMoreOptionIcon(moreOptionIcon: Int): HasToolbar {
        toolbar?.setMoreOptionIcon(moreOptionIcon)

        return this
    }

    override fun setMaxItemAllowed(maxItemAllowed: Int): HasToolbar {
        toolbar?.setMaxItemAllowed(maxItemAllowed)

        return this
    }

    override fun setPopupMenuElevation(@DimenRes popupMenuElevation: Int): HasToolbar {
        toolbar?.setPopupMenuElevation(popupMenuElevation)

        return this
    }

    override fun setPopupMenuCornerRadius(@DimenRes popupMenuCornerRadius: Int): HasToolbar {
        toolbar?.setPopupMenuCornerRadius(popupMenuCornerRadius)

        return this
    }

    override fun setPopupMenuBackgroundColor(popupMenuBackgroundColor: Int): HasToolbar {
        toolbar?.setPopupMenuBackgroundColor(popupMenuBackgroundColor)

        return this
    }

    override fun setToolbarElevation(elevation: Int): HasToolbar {
        toolbar?.setToolbarElevation(elevation)

        return this
    }

    override fun build() {
        toolbar?.build()
    }

    fun showKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val inputManager =
                this.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputManager.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
        }
    }


    override fun <T : BaseFragment<*>> load(tClass: Class<T>): FragmentActionPerformer<T> {
        return navigationFactory.make(tClass)
    }

    override fun loadActivity(aClass: Class<out BaseActivity>): ActivityBuilder {
        return activityStarter.make(aClass)
    }

    override fun <T : BaseFragment<*>> loadActivity(
        aClass: Class<out BaseActivity>, pageTClass: Class<T>
    ): ActivityBuilder {
        return activityStarter.make(aClass).setPage(pageTClass)
    }

    fun onError(throwable: Throwable) {
        try {
            when (throwable) {
                is ServerException -> showErrorSnackBar(throwable.message.toString())
                is ConnectException -> showErrorSnackBar(getString(R.string.connection_exception))
                is AuthenticationException -> {
                    logout()
                }

                is ApplicationException -> {
                    showErrorSnackBar(throwable.toString())
                }

                is SocketTimeoutException -> showErrorSnackBar(getString(R.string.socket_time_out_exception))
                else -> showErrorSnackBar(getString(R.string.other_exception) + throwable.message)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun logout() {
        appSession.isInitial = false
        appSession.user = null
        appSession.isLoggedIn = false
        appSession.clearSession()
        loadActivity(AuthActivity::class.java).byFinishingAll().start()
    }

    private fun showErrorSnackBar(message: String) {
        if (view != null) {
            val snackbar = Snackbar.make(view, message, Snackbar.LENGTH_INDEFINITE)
            snackbar.duration = 2000
            snackbar.setActionTextColor(Color.WHITE)
            snackbar.setAction("OK") {
                val snackView = snackbar.view
                val slideOut = ObjectAnimator.ofFloat(
                    snackView, "translationY", 0f, -snackView.height.toFloat()
                )
                slideOut.duration = 300
                slideOut.start()
                slideOut.addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        snackbar.dismiss()
                    }
                })
            }

            val snackView = snackbar.view
            val textView: TextView = snackView.findViewById(com.google.android.material.R.id.snackbar_text)
            textView.maxLines = 4

            val params = snackView.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.TOP
            snackView.layoutParams = params
            snackView.setBackgroundColor(resources.getColor(R.color.colorError))
            snackView.post {
                val slideIn = ObjectAnimator.ofFloat(
                    snackView, "translationY", -snackView.height.toFloat(), 0f
                )
                slideIn.duration = 300
                slideIn.start()
            }

            snackbar.show()
        }
    }

    private fun createFirebaseToken() {
        try {
            Log.e("FCM_TOKEN", "TRY")
            FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
                Log.e("FCM_TOKEN SUCCESS", task.isSuccessful.toString())
                if (!task.isSuccessful) {
                    Log.e("FCM_TOKEN", task.isSuccessful.toString())
                    return@OnCompleteListener
                }
                //Get new Instance ID token
                val token = task.result
                Log.e("FCM_TOKEN", token)
                try {
                    Log.e("FCM_TOKEN TRY", token)

                    appSession.deviceToken = token
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            })
        } catch (e: Exception) {
            Log.e("FCM_TOKEN", "CATCH")
            Log.e("FCM_TOKEN ERROR", e.message.toString())
            e.printStackTrace()
        }
    }

    override fun goBack() {
        onBackPressed()
    }

    override fun attachBaseContext(newBase: Context?) {
        val newOverride = Configuration(newBase?.resources?.configuration)
        newOverride.fontScale = 1.0f
        applyOverrideConfiguration(newOverride)

        super.attachBaseContext(newBase)
    }

    /*override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (v is AppCompatEditText) {
                val outRect = Rect()
                v.getGlobalVisibleRect(outRect)
                if (!outRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                    v.clearFocus()
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(v.windowToken, 0)
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }*/
}

fun FragmentActivity.updateStatusBarColor(color: Int) {
    window.run {
        if (color == R.color.white) decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        else decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }
    window.statusBarColor = ContextCompat.getColor(this, color)
}
