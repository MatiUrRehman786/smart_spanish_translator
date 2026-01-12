package com.spanish.english.learn.spanish.extMethod

import android.content.Context
import android.widget.Toast

fun Context.ShowToastMessage(message: CharSequence, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}
