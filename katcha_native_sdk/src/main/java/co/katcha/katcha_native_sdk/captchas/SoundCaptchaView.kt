package co.katcha.katcha_native_sdk.captchas

import android.content.Context
import android.graphics.Typeface
import android.media.MediaPlayer
import android.util.AttributeSet
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.core.widget.doAfterTextChanged
import co.katcha.katcha_native_sdk.R
import co.katcha.katcha_native_sdk.managers.VoiceChallengeManager
import co.katcha.katcha_native_sdk.models.CaptchaAccessibleTextWatcher
import co.katcha.katcha_native_sdk.models.CaptchaState
import co.katcha.katcha_native_sdk.models.InternalCaptchaCallback
import co.katcha.katcha_native_sdk.models.captchas.CaptchaData
import co.katcha.katcha_native_sdk.models.requests.BaseAnswerRequest
import co.katcha.katcha_native_sdk.models.requests.VoiceAnswerRequest

class SoundCaptchaView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : CaptchaView(context, attrs), InternalCaptchaCallback {
    override val manager = VoiceChallengeManager(this)
    val soundCaptchaView = binding.soundCaptcha
    override val captchaBox: LinearLayout = soundCaptchaView.captchaBox

    private lateinit var mediaPlayer: MediaPlayer
    val confirmButton = soundCaptchaView.confirmButton
    private vkatchaEditText: EditText = soundCaptchaView.captchaEditText
    private var playButton: ImageButton = soundCaptchaView.playButton
    private var isSoundPlaying = false
    private var audioUrl = ""

    init {
        toggleButton.setImageResource(R.drawable.ic_image)
        toggleButton.contentDescription = "کپچای تصویری"

        infoText = context.getString(R.string.info_voice_challenge)

        playButton.setOnClickListener {
            if (!isSoundPlaying && audioUrl.isNotEmpty()) playAudio()
        }

        orientation = VERTICAL

        captchaEditText.addTextChangedListener(
            CaptchaAccessibleTextWatcher(
                context = context,
                editText = captchaEditText
            )
        )

        captchaEditText.doAfterTextChanged {
            if(!interacted && !captchaEditText.text.isEmpty()){
                onAnswerStarted()
                interacted = true
            }
        }

        captchaEditText.apply {
            imeOptions = EditorInfo.IME_ACTION_DONE
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                    actionId == EditorInfo.IME_ACTION_NEXT) {
                    onSubmitSoundAnswer()
                    true
                } else false
            }
        }

        confirmButton.setOnClickListener {
            onSubmitSoundAnswer()
        }
    }

    private fun onSubmitSoundAnswer() {
        if (captchaEditText.text.isNullOrEmpty()) return
        captchaEditText.clearFocus()
        submitAnswer()
    }

    private fun playAudio() {
        if(audioUrl.isEmpty()) return;

        isSoundPlaying = true
        playButton.setImageResource(R.drawable.ic_pause)

        mediaPlayer = MediaPlayer().apply {
            setDataSource(audioUrl)
            prepareAsync()
            setOnPreparedListener {
                start()
                isSoundPlaying = true
                playButton.setImageResource(R.drawable.ic_pause)
            }
            setOnCompletionListener {
                isSoundPlaying = false
                playButton.setImageResource(R.drawable.ic_play)
                release()
            }
        }

        captchaEditText.post {
            captchaEditText.isFocusableInTouchMode = true
            captchaEditText.requestFocus()

            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(captchaEditText, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    override fun destroy() {
        super.destroy()
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
    }

    override fun createSubmitRequest(): BaseAnswerRequest {
        return VoiceAnswerRequest(katchaApi, challengeId!!, captchaEditText.text.toString())
    }

    override fun onCaptchaLoaded(data: CaptchaData) {
        Log.d("XQQQStateVC", "onCaptchaLoaded: ${data.captcha_type}, ${data.status}")
        reset()
        val cContent = data.content
        challengeId = cContent!!.challenge_id!!
        startExpirationTimer(data)

        cContent.path?.let {
            audioUrl = katchaApi.getVoiceUrl(it)
            playAudio()
        }
        outerCallback?.onCaptchaLoaded()
    }

    override fun onStateChanged(state: CaptchaState) {
        when (state) {
            CaptchaState.LoadingCaptcha, CaptchaState.SubmittingSolution -> loadingMode()
            CaptchaState.AwaitingUserInput -> contentMode()
            CaptchaState.WrongAnswer -> {}
            CaptchaState.Done -> disableMode()
            CaptchaState.Error -> {}
        }
        outerCallback?.onStateChanged(state)
    }

    override fun onCorrectAnswer(token: String) {
        outerCallback?.onCorrectAnswer(token)
    }

    override fun onError(errorCode: Int, message: String) {
        Log.d("XQQQStateError", message)
        outerCallback?.onError(errorCode, message)
    }

    override fun applyDefaultFont(typeface: Typeface) {
        captchaEditText.setTypeface(typeface)
        confirmButton.setTypeface(typeface)
    }

    override fun reset() {
        interacted = false
        captchaEditText.setText("")
        challengeId = null
    }

    override fun lock() {
        confirmButton.isEnabled = false
        captchaEditText.isEnabled = false
        confirmButton.icon.alpha = (0.5f * 255).toInt()
    }

    override fun unlock() {
        confirmButton.isEnabled = true
        captchaEditText.isEnabled = true
        confirmButton.icon.alpha = 255
    }
}
