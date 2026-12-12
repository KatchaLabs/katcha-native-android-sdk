package co.katcha.katcha_native_sdk.components

internal object SliderDragMath {
    fun calculateThumbTranslation(rawX: Float, containerX: Int, maxX: Int, offsetX: Float): Float {
        if (maxX <= 0) return 0f
        return (rawX - containerX - offsetX).coerceIn(0f, maxX.toFloat())
    }
}
