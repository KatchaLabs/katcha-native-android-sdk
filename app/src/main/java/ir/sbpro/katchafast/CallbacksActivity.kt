package ir.sbpro.katchafast

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import co.katcha.katcha_native_sdk.containers.QuestionContainerView
import co.katcha.katcha_native_sdk.models.KatchaError
import co.katcha.katcha_native_sdk.models.CaptchaCallback
import co.katcha.katcha_native_sdk.models.CaptchaState
import co.katcha.katcha_native_sdk.remote.KatchaAPI
import com.google.android.material.floatingactionbutton.FloatingActionButton
import ir.sbpro.katchafast.databinding.ActivityCallbacksBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan

class CallbacksActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCallbacksBinding
    protected lateinit var mainQuestContainer: QuestionContainerView
    protected lateinit var mainQuestStatus: TextView
    protected lateinit var mainQuestLogs: TextView
    protected lateinit var mainLogScroll: ScrollView
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_mode", false)

        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        binding = ActivityCallbacksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mainQuestContainer = binding.mainQuestionContainer
        mainQuestStatus = binding.mainQuestStatus
        mainQuestLogs = binding.mainQuestLogs
        mainLogScroll = binding.mainLogScroll


        val fab: FloatingActionButton = binding.fabToggle

        fab.setOnClickListener {
            startActivity(Intent(this, CaptchaActivity::class.java))
        }

        val puzzleKatchaApi = KatchaAPI("YOUR_SITE_KEY", "localhost", "https://native.katcha.invalid/api/")
        val questKatchaApi = KatchaAPI("YOUR_SITE_KEY", "localhost", "https://native.katcha.invalid/api/")

        mainQuestContainer.initCaptcha(puzzleKatchaApi, object : CaptchaCallback {
            override fun onCorrectAnswer(token: String) {
                showStatus(mainQuestStatus, "Token: $token")
                addLog(mainQuestLogs, "onCorrectAnswer",System.currentTimeMillis(), token)
            }

            override fun onError(errorCode: Int, message: String) {
                if(errorCode != KatchaError.AnswerWrongError.code) {
                    finishStatus(mainQuestContainer, mainQuestStatus, "$message ($errorCode)")
                }
                addLog(mainQuestLogs, "onError",System.currentTimeMillis(), "$message ($errorCode)")
            }

            override fun onStateChanged(state: CaptchaState) {
                if(state == CaptchaState.LoadingCaptcha) hideStatus(mainQuestStatus)
            }

            override fun onCaptchaLoaded() {
                addLog(mainQuestLogs, "onCaptchaLoaded", System.currentTimeMillis())
            }

            override fun onAnswerStarted() {
                addLog(mainQuestLogs, "onAnswerStarted", System.currentTimeMillis())
            }

            override fun onAnswerSubmit() {
                addLog(mainQuestLogs, "onAnswerSubmit", System.currentTimeMillis())
            }

            override fun onWrongAnswer() {
                addLog(mainQuestLogs, "onWrongAnswer", System.currentTimeMillis())
            }

            override fun onCaptchaExpire() {
                addLog(mainQuestLogs, "onCaptchaExpire", System.currentTimeMillis())
            }
        })

        mainQuestStatus.setOnClickListener {
            mainQuestContainer.visibility = View.VISIBLE
            mainQuestContainer.loadCaptcha()
        }

        mainQuestContainer.loadImageCaptcha()
    }

    fun finishStatus(container: View, tv: TextView, message: String){
        container.visibility = View.GONE
        tv.setText(message)
        tv.visibility = View.VISIBLE
    }

    fun showStatus(tv: TextView, message: String){
        tv.setText(message)
        tv.visibility = View.VISIBLE
    }

    fun hideStatus(tv: TextView){
        tv.visibility = View.GONE
    }

    fun addLog(tv: TextView, caller: String, time: Long, log: String = "") {
        val formattedTime = timeFormat.format(Date(time))

        val line = SpannableStringBuilder().apply {
            append("\n")

            val timeStart = length
            append("[$formattedTime] ")
            setSpan(
                ForegroundColorSpan(Color.GRAY),
                timeStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            val callerStart = length
            append(caller)
            if(log.isNotBlank()) append(": ")
            setSpan(
                ForegroundColorSpan(Color.parseColor("#4FC3F7")),
                callerStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            setSpan(
                StyleSpan(Typeface.BOLD),
                callerStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            if(log.isNotBlank()) append(log)
        }

        tv.append(line)

        mainLogScroll.post {
            mainLogScroll.fullScroll(View.FOCUS_DOWN)
        }
    }
}