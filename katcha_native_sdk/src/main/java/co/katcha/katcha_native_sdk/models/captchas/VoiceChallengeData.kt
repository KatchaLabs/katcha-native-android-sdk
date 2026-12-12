package co.katcha.katcha_native_sdk.models.captchas

class VoiceChallengeData(
    captcha_type: String?,
    status: String?,
    content: CaptchaContent?
) : CaptchaData(captcha_type, status, content)