package com.doteloper.noun.news.infrastructure

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class NewsOpenApiClient(
    @Value("\${noun.naver.clientId}") private val clientId: String,
    @Value("\${noun.naver.clientSecret}") private val clientSecret: String,
    @Value("\${noun.naver.host}") private val host: String,
    private val restClient: RestClient,
) {
    fun search(query: String, display: Int, start: Int, sort: String): NewsOpenApiListResponse? {
        val apiURL = "$host/v1/search/news?" +
                "query=" + query +
                "&display=" + display +
                "&start=" + start +
                "&sort" + sort

        return restClient.get().uri(apiURL).headers {
            it.set("X-Naver-Client-Id", clientId)
            it.set("X-Naver-Client-Secret", clientSecret)
        }.retrieve().body(NewsOpenApiListResponse::class.java)
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class NewsOpenApiListResponse(
    val items: List<NewsOpenApiResponse>,
) {
    data class NewsOpenApiResponse(
        val title: String,
        val description: String,
        val pubDate: String,
        val link: String,
    )
}