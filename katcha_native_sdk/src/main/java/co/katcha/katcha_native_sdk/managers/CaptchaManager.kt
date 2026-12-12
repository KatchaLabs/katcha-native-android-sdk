package co.katcha.katcha_native_sdk.managers

import co.katcha.katcha_native_sdk.models.KatchaError
import co.katcha.katcha_native_sdk.models.CaptchaState
import co.katcha.katcha_native_sdk.models.InternalCaptchaCallback
import co.katcha.katcha_native_sdk.models.responses.CaptchaAnswerResponse
import co.katcha.katcha_native_sdk.models.captchas.CaptchaData
import co.katcha.katcha_native_sdk.models.requests.BaseAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.ClassicAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.SlideAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.VoiceAnswerRequest
import co.katcha.katcha_native_sdk.models.responses.APIErrorBody
import co.katcha.katcha_native_sdk.remote.KatchaAPI
import co.katcha.katcha_native_sdk.remote.CaptchaApiInterface
import co.katcha.katcha_native_sdk.remote.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

abstract class CaptchaManager(protected val callback: InternalCaptchaCallback) {
    protected var katchaAPI: KatchaAPI? = null
    protected var challengeId: String? = null

    abstract fun loadCaptcha(coroutineScope: CoroutineScope, katchaAPI: KatchaAPI)

    fun <T: CaptchaData> controlCaptchaData(response: Response<T>){
        if (response.isSuccessful && response.body()?.content?.challenge_id != null) {
            challengeId = response.body()!!.content!!.challenge_id

            val captchaType = response.body()!!.captcha_type
            if(captchaType == "cookie"){
                callback.onCorrectAnswer(challengeId!!)
                callback.onStateChanged(CaptchaState.Done)
                return
            }

            callback.onCaptchaLoaded(response.body()!!)
            callback.onStateChanged(CaptchaState.AwaitingUserInput)
        } else {
            onCaptchaError(KatchaError.CreateServerError.code, "Failed to load captcha.")
        }
    }

    fun preLoadCaptcha(katchaAPI: KatchaAPI) : CaptchaApiInterface {
        this.challengeId = null
        this.katchaAPI = katchaAPI
        callback.onStateChanged(CaptchaState.LoadingCaptcha)
        return RetrofitClient.getInstance(katchaAPI.apiBaseUrl).api
    }

    fun onCaptchaError(errorCode: Int, message: String){
        callback.onStateChanged(CaptchaState.Error)
        callback.onError(errorCode, message)
        challengeId = null
    }

    fun submitAnswer(requestBody: BaseAnswerRequest){
        if(katchaAPI == null || this.challengeId == null) return
        callback.onStateChanged(CaptchaState.SubmittingSolution)
        callback.onAnswerSubmit()

        val api = RetrofitClient.getInstance(katchaAPI!!.apiBaseUrl).api
        val currentChallengeId = this.challengeId!!

        val retrofitRequest = object : Callback<CaptchaAnswerResponse> {
            override fun onResponse(call: Call<CaptchaAnswerResponse>, response: Response<CaptchaAnswerResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    if(response.body()!!.success){
                        callback.onCorrectAnswer(currentChallengeId)
                        callback.onStateChanged(CaptchaState.Done)
                    }
                    else {
                        onCaptchaError(KatchaError.AnswerWrongError.code, "Wrong Answer!")
                        callback.onWrongAnswer()
                        callback.onStateChanged(CaptchaState.WrongAnswer)
                    }
                }
                else {
                    var errorHandled = false
                    val errorResponse = parseErrorResponse(response.errorBody())
                    if(errorResponse != null){
                        val isChallengeExpired = !errorResponse.message.isNullOrBlank() &&
                                errorResponse.message.lowercase().contains("challenge not exist")
                        if(isChallengeExpired){
                            onCaptchaError(KatchaError.AnswerWrongError.code, "Wrong Answer!")
                            callback.onWrongAnswer()
                            callback.onStateChanged(CaptchaState.WrongAnswer)
                            errorHandled = true
                        }
                    }
                    if(!errorHandled) onCaptchaError(KatchaError.AnswerServerError.code,
                        "Failed to submit captcha.")
                }
            }

            override fun onFailure(call: Call<CaptchaAnswerResponse>, t: Throwable) {
                onCaptchaError(KatchaError.AnswerNetworkError.code,t.message ?: "Unknown error")
            }
        }

        if(requestBody is ClassicAnswerRequest) api.submitClassicCaptchaAnswer(requestBody).enqueue(retrofitRequest)
        else if(requestBody is VoiceAnswerRequest) api.submitVoiceChallengeAnswer(requestBody).enqueue(retrofitRequest)
        else if(requestBody is SlideAnswerRequest) api.submitSlidePuzzleAnswer(requestBody).enqueue(retrofitRequest)
    }
}

fun parseErrorResponse(body: ResponseBody?) : APIErrorBody? {
    if(body == null) return null
    try {
        val errorJson = body.string()
        val gson = Gson()
        return gson.fromJson(errorJson, APIErrorBody::class.java)
    }
    catch (ex: Exception){
        return null
    }
}