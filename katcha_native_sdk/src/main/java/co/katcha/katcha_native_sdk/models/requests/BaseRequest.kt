package co.katcha.katcha_native_sdk.models.requests

import co.katcha.katcha_native_sdk.remote.KatchaAPI

open class BaseRequest(katchaApi: KatchaAPI){
    public lateinit var site_key: String
    public lateinit var domain: String

    init {
        site_key = katchaApi.siteKey
        domain = katchaApi.domain
    }

    companion object {
        const val CLASSIC_CAPTCHA_TYPE = "question"
        const val VOICE_CAPTCHA_TYPE = "question"
        const val SLIDE_CAPTCHA_TYPE = "puzzle"
    }
}

open class BaseAnswerRequest(
    katchaApi: KatchaAPI,
    val challenge_id: String
) : BaseRequest(katchaApi)