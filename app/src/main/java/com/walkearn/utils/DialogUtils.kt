package com.walkearn.utils

import android.content.Context
import com.google.android.material.datepicker.MaterialDatePicker
import com.walkearn.R
import com.walkearn.utils.Formatter.DD_MMM_YYYY
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object DialogUtils {
    fun getDatePickerDialog(
        context: Context,
        timeInMillis: Long? = null,
        onDateSelected: (formattedDate: String, timeInMillis: Long?) -> Unit
    ): MaterialDatePicker<Long> {
        val materialDatePickerBuilder = MaterialDatePicker.Builder.datePicker()
        materialDatePickerBuilder.setTitleText(context.getString(R.string.label_select_date))
        timeInMillis?.let {
            materialDatePickerBuilder.setSelection(it)
        } ?: run {
            //materialDatePickerBuilder.setSelection(MaterialDatePicker.todayInUtcMilliseconds())
        }

        val materialDatePicker = materialDatePickerBuilder.build()
        materialDatePicker.addOnPositiveButtonClickListener {
            val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            utc.timeInMillis = it
            val format = SimpleDateFormat(DD_MMM_YYYY, Locale.ENGLISH)
            val formatted: String = format.format(utc.time)
            onDateSelected(formatted, it)
        }
        return materialDatePicker
    }
}