package co.katcha.katcha_native_sdk.components

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

class ShadowPuzzleImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(178, 0, 0, 0)
        val blurRadius = 6f * context.resources.displayMetrics.density
        maskFilter = BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
    }

    private var shadowBitmap: Bitmap? = null

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        val drawable = drawable
        if (drawable != null && shadowBitmap == null) {
            generateShadowFromDrawable(drawable)
        }

        val shadow = shadowBitmap
        if (shadow != null) {
            canvas.save()
            canvas.concat(imageMatrix)
            canvas.drawBitmap(shadow, 0f, 0f, shadowPaint)
            canvas.restore()
        }

        super.onDraw(canvas)
    }

    private fun generateShadowFromDrawable(drawable: android.graphics.drawable.Drawable) {
        val bitmap = if (drawable is android.graphics.drawable.BitmapDrawable) {
            drawable.bitmap
        } else {
            val b = Bitmap.createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight, Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            drawable.setBounds(0, 0, c.width, c.height)
            drawable.draw(c)
            b
        }

        if (bitmap != null) {
            shadowBitmap = bitmap.extractAlpha()
        }
    }

    override fun setImageDrawable(drawable: android.graphics.drawable.Drawable?) {
        shadowBitmap = null
        super.setImageDrawable(drawable)
    }
}