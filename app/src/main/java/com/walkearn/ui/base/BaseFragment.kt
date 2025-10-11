package com.walkearn.ui.base

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.google.android.material.snackbar.Snackbar
import com.walkearn.R
import com.walkearn.core.Session
import com.walkearn.exception.ApplicationException
import com.walkearn.exception.AuthenticationException
import com.walkearn.exception.ServerException
import com.walkearn.ui.activity.AuthActivity
import com.walkearn.ui.manager.Navigator
import com.walkearn.utils.Validator
import com.walkearn.utils.extension.changeStatusBarColor
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.inject.Inject

abstract class BaseFragment<T : ViewBinding> : Fragment() {

    protected lateinit var toolbar: HasToolbar

    @Inject
    lateinit var navigator: Navigator

    @Inject
    lateinit var validator: Validator

    @Inject
    lateinit var session: Session

    private var _binding: T? = null

    protected val binding: T
        get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        _binding = createViewBinding(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpToolbar()
        bindData()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)

        if (activity is HasToolbar) toolbar = activity as HasToolbar
    }


    fun hideKeyBoard() {
        if (activity is BaseActivity) {
            (activity as BaseActivity).hideKeyboard()
        }
    }

    fun showKeyBoard() {
        if (activity is BaseActivity) {
            (activity as BaseActivity).showKeyboard()
        }
    }

    fun showLoader() {
        if (activity is BaseActivity)
            (activity as BaseActivity).toggleLoader(true)
    }

    fun hideLoader() {
        if (activity is BaseActivity)
            (activity as BaseActivity).toggleLoader(false)
    }

    fun <T : BaseFragment<*>> getParentFragment(targetFragment: Class<T>): T? {
        if (parentFragment == null) return null
        try {
            return targetFragment.cast(parentFragment)
        } catch (e: ClassCastException) {
            e.printStackTrace()
        }
        return null
    }


    open fun onShow() {

    }

    fun showMessage(message: String) {
        showSnackBar(message)

    }

    fun showErrorMessage(message: String) {
        showErrorSnackBar(message)
    }

    fun showErrorMessage(@StringRes stringId: Int) {
        showErrorSnackBar(getString(stringId))
    }

    fun showMessage(@StringRes stringId: Int) {
        showSnackBar(getString(stringId))
    }

    fun showMessage(applicationException: ApplicationException) {

        showSnackBar(applicationException.message)
    }

    private fun showSnackBar(message: String) {
        hideKeyBoard()
        if (view != null) {
            val snackbar = Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG)
            snackbar.duration = 2000

            snackbar.setActionTextColor(Color.WHITE)
            snackbar.setAction("OK") { snackbar.dismiss() }
            val snackView = snackbar.view
            val textView: TextView =
                snackView.findViewById(com.google.android.material.R.id.snackbar_text)
            textView.maxLines = 4

            val params = snackView.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.TOP
            snackView.layoutParams = params

            snackView.setBackgroundColor(requireActivity().resources.getColor(R.color.colorPrimary))
            snackbar.show()
        }
    }

    private fun showErrorSnackBar(message: String) {
        hideKeyBoard()
        if (view != null) {
            val snackbar = Snackbar.make(requireView(), message, Snackbar.LENGTH_INDEFINITE)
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
            val textView: TextView =
                snackView.findViewById(com.google.android.material.R.id.snackbar_text)
            textView.maxLines = 4

            val params = snackView.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.TOP
            snackView.layoutParams = params
            snackView.setBackgroundColor(requireActivity().resources.getColor(R.color.colorError))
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

    private fun showSnackBar(message: String, viewSet: View) {
        hideKeyBoard()
        if (viewSet != null) {
            val snackbar = Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG)
            snackbar.duration = 2000

            snackbar.setActionTextColor(Color.WHITE)
            snackbar.setAction("OK") { snackbar.dismiss() }
            val snackView = snackbar.view
            val textView: TextView =
                snackView.findViewById(com.google.android.material.R.id.snackbar_text)
            textView.maxLines = 4

            val params = snackView.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.TOP
            snackView.layoutParams = params

            snackView.setBackgroundColor(requireActivity().resources.getColor(R.color.colorPrimary))
            snackbar.show()
        }
    }


    open fun onBackActionPerform(): Boolean {
        return true
    }

    open fun onViewClick(view: View) {

    }

    fun onError(throwable: Throwable) {
        try {
            when (throwable) {
                is ServerException -> {
                    hideLoader()
                    showErrorMessage(throwable.message.toString())
                }
                is ConnectException -> {
                    hideLoader()
                    showErrorMessage(R.string.connection_exception)
                }
                is AuthenticationException -> {
                    logout()
                }

                is ApplicationException -> {
                    hideLoader()
                    showErrorMessage(throwable.toString())
                }

                is SocketTimeoutException -> {
                    hideLoader()
                    showErrorMessage(R.string.socket_time_out_exception)
                }
                else -> {
                    hideLoader()
                    showErrorMessage(getString(R.string.other_exception) + throwable.message)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    fun logout() {
        session.user = null
        session.isLoggedIn = false
        session.deviceToken = ""
        session.clearSession()
        navigator.loadActivity(AuthActivity::class.java).byFinishingAll().start()
    }

    /**
     * This method is used for binding view with your binding
     */
    protected abstract fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): T

    protected abstract fun bindData()

    protected abstract fun setUpToolbar()

    override fun onResume() {
        super.onResume()
        requireActivity().changeStatusBarColor(
            ContextCompat.getColor(requireContext(), R.color.black), false
        )
    }
}
