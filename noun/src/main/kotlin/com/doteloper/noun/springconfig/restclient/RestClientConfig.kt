package com.doteloper.noun.springconfig.restclient

import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpRequest
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.http.client.ClientHttpResponse
import org.springframework.web.client.RestClient
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.stream.Collectors

@Configuration
class RestClientConfig {

    private val log = LoggerFactory.getLogger(RestClientConfig::class.java)

    @Bean
    fun restClient(builder: RestClient.Builder): RestClient = builder
        .requestInterceptor(loggingInterceptor())
        .defaultStatusHandler({ status -> status.isError }) { request, response ->
            val body = BufferedReader(InputStreamReader(response.body, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"))
            log.error(
                """
                |
                |[RestClient ERROR]
                |==> REQUEST: ${request.method} ${request.uri}
                |<== RESPONSE STATUS: ${response.statusCode}
                |<== RESPONSE BODY: $body
                |
                """.trimMargin()
            )
        }
        .build()

    private fun loggingInterceptor() = ClientHttpRequestInterceptor { request, body, execution ->
        logRequest(request, body)
        val startTime = System.currentTimeMillis()
        val response = execution.execute(request, body)
        val duration = System.currentTimeMillis() - startTime
        logResponse(response, duration)
        response
    }

    private fun logRequest(request: HttpRequest, body: ByteArray) {
        log.info("[RestClient] ==> REQUEST: {} {}", request.method, request.uri)
        if (body.isNotEmpty()) {
            log.info("[RestClient] ==> REQUEST BODY: {}", String(body, StandardCharsets.UTF_8))
        }
    }

    private fun logResponse(response: ClientHttpResponse, duration: Long) {
        log.info("[RestClient] <== RESPONSE: {} ({}ms)", response.statusCode, duration)
    }
}