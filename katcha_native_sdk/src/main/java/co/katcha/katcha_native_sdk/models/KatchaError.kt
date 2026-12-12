package co.katcha.katcha_native_sdk.models

enum class KatchaError(val code: Int) {
    CreateNetworkError(102),
    CreateServerError(101),
    AnswerNetworkError(202),
    AnswerServerError(201),
    AnswerWrongError(203),
    UnknownError(401)
}
