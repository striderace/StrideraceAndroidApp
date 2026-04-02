package com.walkearn.utils.extension

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.graphics.LinearGradient
import android.graphics.Shader
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.viewbinding.ViewBinding
import com.bumptech.glide.Glide
import com.google.android.material.timepicker.MaterialTimePicker
import com.walkearn.R
import org.apache.commons.lang3.StringEscapeUtils
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

fun View.isVisible(isVisible: Boolean) {
    if (isVisible) {
        this.visibility = View.VISIBLE
    } else {
        this.visibility = View.GONE
    }
}

fun getFont(@FontRes resId: Int, context: Context) = ResourcesCompat.getFont(context, resId)

fun View.show() {
    this.visibility = View.VISIBLE
}

fun View.hide() {
    this.visibility = View.GONE
}

fun View.isVisible() = this.visibility == View.VISIBLE

fun View.isInVisible(isInVisible: Boolean) {
    if (isInVisible) {
        this.visibility = View.INVISIBLE
    } else {
        this.visibility = View.VISIBLE
    }
}

fun View.isInVisible() = this.visibility == View.INVISIBLE

fun View.setDrawable(drawable: Int?) {
    drawable?.let {
        this.background = ResourcesCompat.getDrawable(
            resources, drawable, null
        )
    } ?: run {
        this.background = null
    }
}

fun AppCompatEditText.clear() = this.setText("")

fun AppCompatTextView.setGradientTextColor(startColor: Int, endColor: Int) {
    paint.shader = LinearGradient(
        55f, 0f, 0f, textSize, context.getColor(startColor), context.getColor(
            endColor
        ), Shader.TileMode.CLAMP
    )
}

fun AppCompatEditText.setTextConstraint(
    allowAlphanumeric: Boolean = false, allowSpace: Boolean = true
) {
    val regex = when {
        allowAlphanumeric && allowSpace -> {
            "[a-zA-Z0-9 ]*"
        }

        allowAlphanumeric && !allowSpace -> {
            "[a-zA-Z0-9]*"
        }

        !allowAlphanumeric && allowSpace -> {
            "[a-zA-Z ]*"
        }

        else -> {
            "[a-zA-Z]*"
        }
    }

    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

        }

        override fun afterTextChanged(p0: Editable?) {
            if (!p0.toString().matches(Regex(regex))) {
                text?.let {
                    setText(it.dropLast(1).toString())
                }
                text?.length?.let { setSelection(it) }
            }
        }
    })
}

val TextView.trimmedText get() = text.toString().trim()
val TextView.textWithoutTrim get() = text.toString()

fun Number?.numberFormatter(
    prefix: String = "", format: String = "#0.00", formatWithoutSuffix: String = "#,##0.00"
): String {
    val suffix = charArrayOf(' ', 'k', 'M', 'B', 'T', 'P', 'E')
    val numValue = this?.toLong() ?: 0
    val value = floor(log10(numValue.toDouble())).toInt()
    val base = value / 3
    return if (value >= 3 && base < suffix.size) {
        (DecimalFormat(if (prefix == "") format else "$prefix $format").format(
            numValue / 10.0.pow((base * 3).toDouble())
        ) + suffix[base]).also { return it }
    } else {
        DecimalFormat(if (prefix == "") formatWithoutSuffix else "$prefix $formatWithoutSuffix").format(
            this ?: 0.00
        )
    }
}


/*fun Number?.currencyNumberFormatter(
    format: String = "#0.00",
    formatWithoutSuffix: String = "#,##0",
): String {
    return this.numberFormatter(
        prefix = "BDT", format = format, formatWithoutSuffix = formatWithoutSuffix
    )
}*/

fun Number?.currencyNumberFormatter(
    format: String = "#0.00", formatWithoutSuffix: String = "#,##0"
): String {
    if (this == null) return ""

    val value = BigDecimal(this.toString()).setScale(2, RoundingMode.DOWN)

    val decimalFormatSymbols = DecimalFormatSymbols(Locale.US)
    val decimalFormat = DecimalFormat(format, decimalFormatSymbols)
    decimalFormat.roundingMode = RoundingMode.DOWN

    return "BDT ${decimalFormat.format(value)}"
}

/**
 * This method is used to format number.
 * Example: $ 5.0k
 * */
fun AppCompatTextView.numberFormatter(
    number: Number?,
    prefix: String = "",
    format: String = "#0.00",
    formatWithoutSuffix: String = "#,##0.00"
) {
    text = number.numberFormatter(prefix, format, formatWithoutSuffix)
}

fun AppCompatTextView.numberFormatterWithoutDecimal(number: Number?, prefix: String = "") {
    text = number.numberFormatter(format = "#0", formatWithoutSuffix = "#,##0", prefix = prefix)
}

fun Float.numberFormatterWithoutDecimal(prefix: String = ""): String {
    return this.numberFormatter(format = "#0", formatWithoutSuffix = "#,##0", prefix = prefix)
}

fun ArrayList<String>.commaSeparatedString(): String {
    return this.joinToString().replace(" ", "")
}

val Int.booleanValue get() = this != 0

/**
 * This method is used to set icon. Do not pass any arguments if you want to remove icon.
 * */
fun TextView.setIcon(
    @DrawableRes startIcon: Int = 0,
    @DrawableRes topIcon: Int = 0,
    @DrawableRes endIcon: Int = 0,
    @DrawableRes bottomIcon: Int = 0
) {
    setCompoundDrawablesWithIntrinsicBounds(
        startIcon, topIcon, endIcon, bottomIcon
    )
}

fun TextView.removeIcon() {
    setIcon()
}

fun TextView.setColorToText(@ColorRes color: Int) {
    setTextColor(
        ResourcesCompat.getColor(
            resources, color, null
        )
    )
}

/*fun Resources.dpToPx(dp: Int): Int {
    return Math.round(
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), displayMetrics
        )
    )
}*/

fun Resources.dpToPx(dp: Int): Int {
    return (displayMetrics.density * getDimension(dp)).toInt()
}

inline fun <reified V : ViewBinding> ViewGroup.toBinding(): V {
    return V::class.java.getMethod(
        "inflate", LayoutInflater::class.java, ViewGroup::class.java, Boolean::class.java
    ).invoke(null, LayoutInflater.from(context), this, false) as V
}

fun MaterialTimePicker.setOnPositiveButtonClickListener(onPositiveButtonClick: (selectedTime: String) -> Unit) {
    addOnPositiveButtonClickListener {
        val selectedTime = StringBuilder()
        selectedTime.append(
            when {
                hour > 12 -> {
                    if (minute < 10) {
                        "${hour - 12}:0${minute} PM"
                    } else {
                        "${hour - 12}:${minute} PM"
                    }
                }

                hour == 12 -> {
                    if (minute < 10) {
                        "${hour}:0${minute} PM"
                    } else {
                        "${hour}:${minute} PM"
                    }
                }

                hour == 0 -> {
                    if (minute < 10) {
                        "${hour + 12}:0${minute} AM"
                    } else {
                        "${hour + 12}:${minute} AM"
                    }
                }

                else -> {
                    if (minute < 10) {
                        "${hour}:0${minute} AM"
                    } else {
                        "${hour}:${minute} AM"
                    }
                }
            }
        )

        if (hour > 12 && hour - 12 < 10) {
            selectedTime.insert(0, '0')
        } else if (hour in 1..9) {
            selectedTime.insert(0, '0')
        }

        // It will call this lambda function after formatting the time.
        onPositiveButtonClick(selectedTime.toString())
    }
}

fun TextView.setColorOnText(@ColorRes color: Int) {
    setTextColor(
        ResourcesCompat.getColor(
            resources, color, null
        )
    )
}

fun ImageView?.loadImageFromServerWithPlaceHolder(path: String?) {
    this?.context?.let {
        Glide.with(it).load(path).placeholder(R.color.colorPrimary).into(this)
    }
}

fun AppCompatEditText.setEmojiText(str: String) {
    this.setText(StringEscapeUtils.unescapeJava(str))
}

fun ImageView?.loadImageFromServerAny(path: Any?) {
    this?.context?.let {
        Glide.with(it).load(path).placeholder(R.drawable.image_app_logo).into(this)
    }
}

fun ImageView?.loadImageFromServerAnyProfile(path: Any?) {
    this?.context?.let {
        Glide.with(it).load(path).placeholder(R.drawable.user_dummy).into(this)
    }
}

fun Activity.changeStatusBarColor(color: Int, isLight: Boolean) {
    window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
    window.statusBarColor = color
    WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = isLight
}