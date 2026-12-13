package co.katcha.katcha_native_sdk.models.requests

import co.katcha.katcha_native_sdk.remote.KatchaAPI

class CaptchaDataRequest(
    katchaApi: KatchaAPI,
    vkatcha_type: String,
    val bowman_id: String = "",
    val components: CaptchaRequestComponents = CaptchaRequestComponents(),
    val fp: String = "",
    val referer: String = "",
    val system_time: String = ""
) : BaseRequest(katchaApi)

data class CaptchaRequestComponents(
    val botD: BotD = BotD("vb1"),
    val fingerprintComponents: FingerprintComponents = FingerprintComponents("vc1"),
    val mouseTracker: MouseTracker = MouseTracker("vm1"),
    val timeTaking: Int = 5000
) {
    data class BotD(
        val kb1: String?
    )

    data class FingerprintComponents(
        val kc1: String?
    )

    data class MouseTracker(
        val km1: String?
    )
}
