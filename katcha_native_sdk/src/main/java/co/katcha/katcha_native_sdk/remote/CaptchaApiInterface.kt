package co.katcha.katcha_native_sdk.remote

import co.katcha.katcha_native_sdk.models.responses.CaptchaAnswerResponse
import co.katcha.katcha_native_sdk.models.captchas.ClassicCaptchaData
import co.katcha.katcha_native_sdk.models.captchas.SlidePuzzleData
import co.katcha.katcha_native_sdk.models.captchas.VoiceChallengeData
import co.katcha.katcha_native_sdk.models.requests.BaseAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.CaptchaDataRequest
import co.katcha.katcha_native_sdk.models.requests.ClassicAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.SlideAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.VoiceAnswerRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface CaptchaApiInterface {
    @POST("create")
    fun getClassicCaptcha(@Body answer: CaptchaDataRequest): Call<ClassicCaptchaData>

    @POST("create/voice")
    fun getVoiceChallenge(@Body answer: CaptchaDataRequest): Call<VoiceChallengeData>

    @POST("create")
    fun getSlidePuzzle(@Body answer: CaptchaDataRequest): Call<SlidePuzzleData>

    @POST("answer")
    fun submitClassicCaptchaAnswer(@Body answer: ClassicAnswerRequest): Call<CaptchaAnswerResponse>

    @POST("answer")
    fun submitVoiceChallengeAnswer(@Body answer: VoiceAnswerRequest): Call<CaptchaAnswerResponse>

    @POST("answer")
    fun submitSlidePuzzleAnswer(@Body answer: SlideAnswerRequest): Call<CaptchaAnswerResponse>
}