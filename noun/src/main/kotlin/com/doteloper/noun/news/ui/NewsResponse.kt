package com.doteloper.noun.news.ui

import com.doteloper.noun.news.domain.News

data class NewsResponse(
    val title: String,
    val description: String,
    val pubDate: String,
    val link: String,
) {
    companion object {
        fun from(news: News): NewsResponse {
            return NewsResponse(news.title, news.description, news.pubDate, news.link)
        }
    }
}