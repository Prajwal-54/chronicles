package com.personal.chronicles.utils

const val APP_TAG = "Chronicles_Logging"
fun log(tag: String? = null, message: String) =
	println("$APP_TAG:: ${tag ?: ""} :$message")

fun log(message: String) = log(null, message)
