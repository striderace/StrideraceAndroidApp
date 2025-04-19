package com.walkearn.utils

import android.content.Context
import android.view.LayoutInflater
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import com.walkearn.R
import com.walkearn.databinding.SuccessDialogBinding

object DialogUtils {
    fun showCustomDialog(
        context: Context,
        lottieIcon: String? = null,
        @StringRes greetingText: Int,
        @StringRes message: Int? = null,
        positiveButtonText: Int,
        negativeButtonText: Int? = null,
        onPositiveButtonClick: () -> Unit,
        onNegativeButtonClick: () -> Unit,
    ) {
        val builder = AlertDialog.Builder(context, R.style.DialogStyle).create()

        val customDialogBinding = SuccessDialogBinding.inflate(LayoutInflater.from(context))

        with(customDialogBinding) {
            lottieTickAnimation.setAnimation(lottieIcon)
            textViewHello.text = context.getString(greetingText)
            textViewDialogDetails.text = message?.let { context.getString(it) }
            buttonPositive.text = context.getString(positiveButtonText)
            buttonPositive.text = context.getString(positiveButtonText)
            buttonNegative.text = negativeButtonText?.let { context.getString(it) }

            buttonPositive.setOnClickListener {
                builder.dismiss()
                onPositiveButtonClick()
            }

            buttonNegative.setOnClickListener {
                builder.dismiss()
                onNegativeButtonClick()
            }
        }

        builder.setView(customDialogBinding.root)
        builder.setCanceledOnTouchOutside(false)
        builder.setCancelable(false)
        builder.show()
    }
}