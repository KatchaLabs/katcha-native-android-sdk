package co.katcha.katcha_native_sdk.models.captchas

class SlidePuzzleData(
    status: String?,
    captcha_type: String?,
    content: CaptchaContent?
) : CaptchaData(captcha_type, status, content)