package com.example.ratewise.ui.components

data class Choice(
    val id: String,
    val name: String,
    val code: String? = null,
    val available: Boolean = true
)
