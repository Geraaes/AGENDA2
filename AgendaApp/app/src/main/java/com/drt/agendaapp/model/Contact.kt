package com.drt.agendaapp.model

data class Image(
    val id: Int,
    val url: String,
    val imageable_id: Int,
    val imageable_type: String
)

data class Contact(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val images: List<Image> = emptyList() // ahora nullable
)
