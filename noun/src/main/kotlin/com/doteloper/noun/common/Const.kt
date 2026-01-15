package com.doteloper.noun.common

object Const {
    object Header {
        const val SOCIAL_TOKEN = "S-AUTHORIZATION"
        const val ACCESS_TOKEN = "AUTHORIZATION"
        const val REFRESH_TOKEN = "REFRESH-TOKEN"
    }
    object Security {
        val PERMIT_ALL = arrayOf("/auth/sign-in","/auth/sign-up", "/swagger-ui/**", "/v3/api-docs/**")
    }

    object Logging {
        val IGNORE_PATTERN = arrayOf("/api/group", "/api/member", "/api/analysis", "/api/validate", "/api/news")
    }

    object HeaderKeys {
        const val EXCEPTION = "exception"
        const val TRACE_ID = "trace-id"

    }
}
