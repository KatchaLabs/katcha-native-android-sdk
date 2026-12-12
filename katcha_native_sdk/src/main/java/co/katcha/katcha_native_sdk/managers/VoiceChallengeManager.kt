package co.katcha.katcha_native_sdk.managers

import co.katcha.katcha_native_sdk.models.KatchaError
import co.katcha.katcha_native_sdk.models.InternalCaptchaCallback
import co.katcha.katcha_native_sdk.models.captchas.VoiceChallengeData
import co.katcha.katcha_native_sdk.models.requests.BaseRequest
import co.katcha.katcha_native_sdk.models.requests.CaptchaDataRequest
import co.katcha.katcha_native_sdk.remote.KatchaAPI
import co.katcha.katcha_native_sdk.utils.FakeNetwork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VoiceChallengeManager(callback: InternalCaptchaCallback) : CaptchaManager(callback) {
    override fun loadCaptcha(coroutineScope: CoroutineScope, katchaAPI: KatchaAPI) {
        val api = preLoadCaptcha(katchaAPI)
        val reqBody = CaptchaDataRequest(katchaAPI, BaseRequest.VOICE_CAPTCHA_TYPE)

        api.getVoiceChallenge(reqBody).enqueue(object : Callback<VoiceChallengeData> {
            override fun onResponse(call: Call<VoiceChallengeData>, response: Response<VoiceChallengeData>) {
                controlCaptchaData(response)
            }

            override fun onFailure(call: Call<VoiceChallengeData>, t: Throwable) {
                onCaptchaError(KatchaError.CreateNetworkError.code, t.message ?: "Unknown error")
            }
        })
    }
}