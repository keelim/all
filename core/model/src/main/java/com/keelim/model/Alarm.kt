package com.keelim.model

import kotlin.time.Clock

data class Alarm(
    val title: String,
    val subTitle: String,
    val receiveDate: String = Clock.System.now().toString(),
)
