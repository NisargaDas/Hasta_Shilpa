package com.hastashilpa.app.data

import com.google.gson.annotations.SerializedName

data class OpenAiRequest(
    @SerializedName("model") val model: String = "gpt-4o-mini",
    @SerializedName("messages") val messages: List<OpenAiMessage>,
    @SerializedName("temperature") val temperature: Double = 0.7
)

data class OpenAiMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

data class OpenAiResponse(
    @SerializedName("choices") val choices: List<OpenAiChoice>?
)

data class OpenAiChoice(
    @SerializedName("message") val message: OpenAiMessage?
)
