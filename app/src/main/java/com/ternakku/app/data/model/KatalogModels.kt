package com.ternakku.app.data.model

import com.google.gson.annotations.SerializedName

data class KatalogDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("jenis") val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String = "",
    @SerializedName("harga") val harga: Long = 0L,
    @SerializedName("status") val status: String = "tersedia",
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class KatalogRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    @SerializedName("harga") val harga: Long,
    @SerializedName("status") val status: String
)

data class KatalogListResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<KatalogDto>? = null
)

data class KatalogDetailResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: KatalogDto? = null
)

data class BaseResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null
)