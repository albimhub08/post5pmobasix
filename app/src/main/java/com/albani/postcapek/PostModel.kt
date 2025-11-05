package com.albani.postcapek

import android.net.Uri

data class PostModel(
    val id: String,
    val username: String,
    val profileImageResId: Int,
    val caption: String,
    val postImageResId: Int? = null,
    val postImageUri: Uri? = null
)