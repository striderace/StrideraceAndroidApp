package com.walkearn.data.pojo.request

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TutorialContent(
    var image: Int? = null,
    var tutorialTextTitle: String? = null,
    var tutorialTextDetails: String? = null
) : Parcelable
