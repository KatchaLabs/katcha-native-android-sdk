package co.katcha.katcha_native_sdk.managers

import co.katcha.katcha_native_sdk.models.KatchaError
import co.katcha.katcha_native_sdk.models.InternalCaptchaCallback
import co.katcha.katcha_native_sdk.models.captchas.SlidePuzzleData
import co.katcha.katcha_native_sdk.models.requests.BaseRequest
import co.katcha.katcha_native_sdk.models.requests.CaptchaDataRequest
import co.katcha.katcha_native_sdk.remote.KatchaAPI
import kotlinx.coroutines.CoroutineScope
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SlidePuzzleManager(callback: InternalCaptchaCallback) : CaptchaManager(callback) {
    override fun loadCaptcha(coroutineScope: CoroutineScope, katchaAPI: KatchaAPI) {
        val api = preLoadCaptcha(katchaAPI)
        val reqBody = CaptchaDataRequest(katchaAPI, BaseRequest.SLIDE_CAPTCHA_TYPE)

        api.getSlidePuzzle(reqBody).enqueue(object : Callback<SlidePuzzleData> {
            override fun onResponse(call: Call<SlidePuzzleData>, response: Response<SlidePuzzleData>) {
                controlCaptchaData(response)
            }

            override fun onFailure(call: Call<SlidePuzzleData>, t: Throwable) {
                onCaptchaError(KatchaError.CreateNetworkError.code, t.message ?: "Unknown error")
            }
        })
    }
}