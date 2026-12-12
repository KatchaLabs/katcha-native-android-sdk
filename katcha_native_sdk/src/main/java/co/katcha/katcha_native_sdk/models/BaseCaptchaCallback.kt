package co.katcha.katcha_native_sdk.models

import co.katcha.katcha_native_sdk.models.captchas.CaptchaData

fun interface BaseCaptchaCallback {
    fun onStateChanged(state: CaptchaState){}
    fun onAnswerStarted(){}
    fun onAnswerSubmit(){}
    fun onCorrectAnswer(token: String)
    fun onWrongAnswer(){}
    fun onCaptchaExpire(){}
    fun onError(errorCode: Int, message: String){}
}

fun interface CaptchaCallback : BaseCaptchaCallback {
    fun onCaptchaLoaded(){}
}

interface InternalCaptchaCallback : BaseCaptchaCallback {
    fun onCaptchaLoaded(data: CaptchaData)
}

