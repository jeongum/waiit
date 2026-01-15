package com.doteloper.noun.news.application

import com.doteloper.noun.news.domain.News
import com.doteloper.noun.news.domain.NewsRepository
import org.springframework.stereotype.Service

@Service
class NewsApplicationService(
    private val newsRepository: NewsRepository,
) {
    fun getNews(): List<News> {
        return newsRepository.searchNews()
    }
}