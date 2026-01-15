package com.doteloper.noun.news.domain

interface NewsRepository {
    fun searchNews(): List<News>
}