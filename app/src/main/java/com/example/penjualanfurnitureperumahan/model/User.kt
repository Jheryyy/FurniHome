package com.example.penjualanfurnitureperumahan.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class User(
    @SerializedName("id")
    val id: Int = 0,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("housing_address")
    val housingAddress: String,
    @SerializedName("role")
    val role: String = "user",
    @SerializedName("token")
    val token: String = ""
) : Serializable
