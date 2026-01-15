package com.doteloper.noun.notification.domain

enum class NotificationType(val title: String, val body: String) {
    COMPLETE_ANALYSIS("분석이 완료되었어요!", "바로 확인해볼까요?"),
    GROUP_RECEIVE_MSG("가족원 중 한명이 위험 수치의 문자를 수신했어요!", "어떤 내용인지 확인해볼까요?"),
    ADD_GROUP("가족 추가 요청이 왔어요!", "요청을 확인하고 관계를 설정해볼까요?"),
    ACCEPT_GROUP("가족이 추가되었어요!", "가족이 어떤 문자를 수신했는지 확인해볼까요?");
}
