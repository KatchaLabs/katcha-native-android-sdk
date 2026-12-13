package co.katcha.katcha_native_sdk.models.requests

import co.katcha.katcha_native_sdk.remote.KatchaAPI

class SlideAnswerRequest(
    katchaApi: KatchaAPI,
    challenge_id: String,
    val  answers: Int,
    val  drag_drop: Int,
    val  drag_drop_time: Int
) : BaseAnswerRequest(katchaApi, challenge_id)