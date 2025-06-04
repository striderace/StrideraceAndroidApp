package com.walkearn.utils

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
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

    fun Activity.showEnableNotificationDialog(
        onPositiveClick: () -> Unit = {},
        onNegativeClick: () -> Unit = {},
    ) {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(getString(R.string.label_notification_permission))
        builder.setMessage(getString(R.string.label_please_enable_notification_permission_to_receive_notifications))
        builder.setPositiveButton(getString(R.string.label_open_settings)) { _: DialogInterface, _: Int ->
            this.let { onPositiveClick.invoke() }
        }
        builder.setNegativeButton(getString(R.string.label_cancel)) { _: DialogInterface, _: Int ->
            //showMessage(getString(R.string.message_please_enable_the_notification_permission_to_receive_important_events_or_any_comments))
            onNegativeClick.invoke()
        }
        builder.setCancelable(false)
        builder.show()
    }

}