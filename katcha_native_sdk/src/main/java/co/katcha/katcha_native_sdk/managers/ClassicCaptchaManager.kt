package co.katcha.katcha_native_sdk.managers

import android.util.Log
import co.katcha.katcha_native_sdk.models.KatchaError
import co.katcha.katcha_native_sdk.models.CaptchaState
import co.katcha.katcha_native_sdk.models.InternalCaptchaCallback
import co.katcha.katcha_native_sdk.models.captchas.ClassicCaptchaData
import co.katcha.katcha_native_sdk.models.requests.BaseRequest
import co.katcha.katcha_native_sdk.models.requests.CaptchaDataRequest
import co.katcha.katcha_native_sdk.remote.KatchaAPI
import co.katcha.katcha_native_sdk.remote.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClassicCaptchaManager(callback: InternalCaptchaCallback) : CaptchaManager(callback) {
    override fun loadCaptcha(coroutineScope: CoroutineScope, katchaAPI: KatchaAPI) {
        val api = preLoadCaptcha(katchaAPI)
        val reqBody = CaptchaDataRequest(katchaAPI, BaseRequest.CLASSIC_CAPTCHA_TYPE)

        api.getClassicCaptcha(reqBody).enqueue(object : Callback<ClassicCaptchaData> {
            override fun onResponse(call: Call<ClassicCaptchaData>, response: Response<ClassicCaptchaData>) {
                controlCaptchaData(response)
            }

            override fun onFailure(call: Call<ClassicCaptchaData>, t: Throwable) {
                onCaptchaError(KatchaError.CreateNetworkError.code, t.message ?: "Unknown error")
            }
        })
    }
}