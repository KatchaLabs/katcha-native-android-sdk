package co.katcha.katcha_native_sdk.captchas

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewTreeObserver
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.RelativeLayout
import android.widget.TextView
import co.katcha.katcha_native_sdk.R
import co.katcha.katcha_native_sdk.configs.KatchaConfigs
import co.katcha.katcha_native_sdk.databinding.CaptchaViewBinding
import co.katcha.katcha_native_sdk.managers.CaptchaManager
import co.katcha.katcha_native_sdk.models.BaseCaptchaCallback
import co.katcha.katcha_native_sdk.models.CaptchaCallback
import co.katcha.katcha_native_sdk.models.captchas.CaptchaData
import co.katcha.katcha_native_sdk.models.requests.BaseAnswerRequest
import co.katcha.katcha_native_sdk.remote.KatchaAPI
import co.katcha.katcha_native_sdk.themes.AppFont
import co.katcha.katcha_native_sdk.themes.FontManager
import co.katcha.katcha_native_sdk.utils.ScreenUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


abstract class CaptchaView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs), BaseCaptchaCallback {
    protected val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    protected val binding: CaptchaViewBinding =
        CaptchaViewBinding.inflate(LayoutInflater.from(context), this, true)

    abstract protected val manager: CaptchaManager
    protected var infoText: String = ""
    protected abstract val captchaBox: LinearLayout
    protected lateinit var katchaApi: KatchaAPI
    protected var expirationJob: Job? = null
    protected var challengeId: String? = null
    protected var outerCallback: CaptchaCallback? = null
    protected val captchaContainer: LinearLayout
    protected val loadingContainer: LinearLayout
    protected val footerBox: RelativeLayout
    protected val txvKatchaLicense: TextView
    protected val refreshButton: ImageButton
    protected val toggleButton: ImageButton
    protected val infoButton: ImageButton
    protected var containerWidth: Int = 0
    protected var containerAvailableWidth: Int = 0
    protected var interacted: Boolean = false

    init {
        orientation = VERTICAL
        captchaContainer = binding.captchaContainer
        loadingContainer = binding.loadingContainer
        footerBox = binding.footer
        txvKatchaLicense = binding.txvKatchaLicense
        refreshButton = binding.refreshButton
        toggleButton = binding.toggleButton
        infoButton = binding.infoButton

        refreshButton.setOnClickListener({
            loadCaptcha()
        })

        txvKatchaLicense.setTypeface(getDefaultTypeface())

        infoButton.setOnClickListener {
            val inflater = LayoutInflater.from(context)
            val popupView = inflater.inflate(R.layout.info_popup, null)
            val infoTextView = popupView.findViewById<TextView>(R.id.infoTextView)

            val popupWindow = PopupWindow(
                popupView,
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT,
                true //baraye inke ba clicke birun baste beshe
            )

            infoTextView.setText(infoText)
            popupWindow.animationStyle = android.R.style.Animation_Dialog //optional
            popupWindow.showAsDropDown(infoButton, -260, -120)
        }

        captchaContainer.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val ngw = captchaContainer.width
                if(ngw > containerWidth) {
                    containerWidth = ngw
                    containerAvailableWidth = ngw - ScreenUtils.dpToPx(context, 16)
                }
            }
        })
    }

    private fun getDefaultTypeface(): Typeface {
        return FontManager.getTypeface(context, AppFont.YEKAN)
    }

    fun loadCaptcha(){
        challengeId = null
        manager.loadCaptcha(coroutineScope, katchaApi)
    }

    protected fun submitAnswer(){
        if(challengeId == null) return
        manager.submitAnswer(createSubmitRequest())
    }

    override fun onAnswerStarted() {
        outerCallback?.onAnswerStarted()
    }

    override fun onAnswerSubmit() {
        outerCallback?.onAnswerSubmit()
    }

    override fun onWrongAnswer() {
        outerCallback?.onWrongAnswer()
        unlock()
        loadCaptcha()
    }

    override fun onCaptchaExpire() {
        outerCallback?.onCaptchaExpire()
    }

    abstract fun createSubmitRequest() : BaseAnswerRequest
    abstract fun lock()
    abstract fun unlock()
    abstract fun reset()
    abstract fun applyDefaultFont(typeface: Typeface)

    fun initCaptcha(katchaApi: KatchaAPI, outCallback: CaptchaCallback){
        this.katchaApi = katchaApi
        this.outerCallback = outCallback
        applyDefaultFont(getDefaultTypeface())
    }

    fun showContent(){
        loadingContainer.visibility = GONE
        captchaBox.visibility = VISIBLE
        footerBox.visibility = VISIBLE
        captchaBox.alpha = 1f
        footerBox.alpha = 1f
    }

    fun loadingMode(){
        disableMode()
        loadingContainer.visibility = VISIBLE
        captchaBox.alpha = 0.16f
        footerBox.alpha = 0.16f
    }

    fun contentMode(){
        showContent()
        isEnabled = true
        refreshButton.isEnabled = true
        infoButton.isEnabled = true
        toggleButton.isEnabled = true
        unlock()
    }

    fun disableMode(){
        showContent()
        isEnabled = false
        refreshButton.isEnabled = false
        infoButton.isEnabled = false
        toggleButton.isEnabled = false
        lock()
    }

    fun setToggleListener(listener: OnClickListener){
        toggleButton.setOnClickListener(listener)
    }

    protected fun startExpirationTimer(data: CaptchaData) {
        expirationJob?.cancel()

        // it is better to extraxt this from data received by server
        val challengeGeneratedAtMs = System.currentTimeMillis()

        val remainingTime =
            challengeGeneratedAtMs + KatchaConfigs.EXPIRATION_TIME_MS -
                    System.currentTimeMillis()

        if (remainingTime <= 0) {
            expirationJob = null
            onCaptchaExpire()
            return
        }

        expirationJob = coroutineScope.launch {
            delay(remainingTime)
            onCaptchaExpire()
        }
    }

    protected fun stopExpirationTimer() {
        expirationJob?.cancel()
        expirationJob = null
    }

    open fun destroy() {
        stopExpirationTimer()
        coroutineScope.cancel()
    }
}
