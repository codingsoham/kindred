package com.example.kindred.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

class CloudinaryImageDataSource @Inject constructor(
) {
    private val client= OkHttpClient()
    private val cloudName = com.example.kindred.BuildConfig.CLOUDINARY_CLOUD_NAME
    private val uploadPreset = com.example.kindred.BuildConfig.CLOUDINARY_UPLOAD_PRESET

    suspend fun uploadChatImage(imageBytes: ByteArray): String{
        return withContext(Dispatchers.IO){
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart(
                    "file",
                    "chat_image.jpg",
                    imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                )
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: throw Exception("Empty response from Cloudinary")

                val jsonObject = JSONObject(responseBody)

                return@withContext jsonObject.getString("secure_url")
            } else {
                throw Exception("Failed to upload image: ${response.message}")
            }
        }
    }
}