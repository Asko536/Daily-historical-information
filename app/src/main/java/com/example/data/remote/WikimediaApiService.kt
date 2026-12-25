package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

interface WikimediaApiService {
    @GET("onthisday/all/{month}/{day}")
    suspend fun getOnThisDay(
        @Path("month") month: String,
        @Path("day") day: String,
    ): OnThisDayResponse
}

@JsonClass(generateAdapter = true)
data class OnThisDayResponse(
    val selected: List<OnThisDayItemDto> = emptyList(),
    val events: List<OnThisDayItemDto> = emptyList(),
    val births: List<OnThisDayItemDto> = emptyList(),
    val deaths: List<OnThisDayItemDto> = emptyList(),
    val holidays: List<OnThisDayItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OnThisDayItemDto(
    val text: String = "",
    val year: Int? = null,
    val pages: List<WikiPageDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WikiPageDto(
    val title: String? = null,
    val normalizedtitle: String? = null,
    val extract: String? = null,
    val description: String? = null,
    val thumbnail: WikiImageDto? = null,
    val originalimage: WikiImageDto? = null,
    @Json(name = "content_urls")
    val contentUrls: WikiContentUrlsDto? = null,
)

@JsonClass(generateAdapter = true)
data class WikiImageDto(
    val source: String? = null,
    val width: Int? = null,
    val height: Int? = null,
)

@JsonClass(generateAdapter = true)
data class WikiContentUrlsDto(
    val desktop: WikiPageUrlDto? = null,
    val mobile: WikiPageUrlDto? = null,
)

@JsonClass(generateAdapter = true)
data class WikiPageUrlDto(
    val page: String? = null,
)
