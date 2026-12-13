package co.katcha.katcha_native_sdk.models.requests

import co.katcha.katcha_native_sdk.remote.KatchaAPI

class VoiceAnswerRequest(
    katchaApi: KatchaAPI,
    challenge_id: String,
    val  answers: String
) : BaseAnswerRequest(katchaApi, challenge_id)