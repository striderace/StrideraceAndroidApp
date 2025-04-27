package com.walkearn.ui.home

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.os.bundleOf
import com.walkearn.R
import com.walkearn.databinding.WebviewFragmentBinding
import com.walkearn.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WebViewFragment : BaseFragment<WebviewFragmentBinding>() {

    companion object {
        private const val TITLE = "title"
        private const val URL = "url"

        fun createBundle(title: String, url: String) = bundleOf(TITLE to title, URL to url)
    }

    private val title by lazy {
        arguments?.getString(TITLE)
    }

    private val url by lazy {
        arguments?.getString(URL)
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): WebviewFragmentBinding {
        return WebviewFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setUpWebView()
        setUpData()
    }

    private fun setUpData() = with(binding) {
        url.let {
            url?.let { it1 -> webView.loadUrl(it1) }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setUpWebView() = with(binding) {
        webView.apply {
            webViewClient = MyWebView()
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.domStorageEnabled = true
        }
    }

    class MyWebView : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView?, request: WebResourceRequest?
        ): Boolean {
            return false
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back).setToolbarTitle(title.toString())
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}