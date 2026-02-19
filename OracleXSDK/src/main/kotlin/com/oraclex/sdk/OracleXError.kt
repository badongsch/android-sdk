package com.oraclex.sdk

enum class OracleXErrorCode(val code: Int, val message: String) {
    APP_KEY_NOT_SET(1001, "AppKey가 설정되지 않았습니다. OracleX.init()을 먼저 호출하세요."),
    USER_ID_NOT_SET(1002, "UserId가 설정되지 않았습니다. show()에 userId를 전달하세요."),
    NETWORK_ERROR(2001, "네트워크 오류가 발생했습니다. 인터넷 연결을 확인하세요."),
    URL_LOAD_FAILED(2002, "오퍼월 페이지를 불러오지 못했습니다."),
    BRIDGE_ERROR(3001, "브릿지 통신 오류가 발생했습니다.")
}

class OracleXException(
    val errorCode: OracleXErrorCode
) : Exception(errorCode.message)
