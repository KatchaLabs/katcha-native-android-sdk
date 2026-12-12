package co.katcha.katcha_native_sdk.models.captchas

class ClassicCaptchaData(
    captcha_type: String?,
    status: String?,
    content: CaptchaContent?,
): CaptchaData(captcha_type, status, content)