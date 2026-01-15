package com.doteloper.noun.news.ui

import com.doteloper.noun.common.BaseResponse
import com.doteloper.noun.news.application.NewsApplicationService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RequestMapping("/news")
@RestController
class NewsController(
    private var newsApplicationService: NewsApplicationService,
) {
    @GetMapping
    fun getNews(): BaseResponse<List<NewsResponse>> {
        val news = newsApplicationService.getNews()
        return BaseResponse(data = news.map { NewsResponse.from(it) })
    }
}