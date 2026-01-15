package com.doteloper.noun.news.infrastructure

import com.doteloper.noun.news.domain.News
import com.doteloper.noun.news.domain.NewsRepository
import org.springframework.stereotype.Repository

@Repository
class NewsRepositoryImpl(
    private val newsOpenApiClient: NewsOpenApiClient,
) : NewsRepository {
    override fun searchNews(): List<News> {
        return newsOpenApiClient.search("문자 스미싱 피해", 10, 1, "sim")?.items?.map {
            News(
                title = it.title,
                description = it.description,
                pubDate = it.pubDate,
                link = it.link
            )
        } ?: emptyList()
    }
}