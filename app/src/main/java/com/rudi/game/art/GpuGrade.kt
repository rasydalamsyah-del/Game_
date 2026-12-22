package com.rudi.game.art

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.annotation.TargetApi

/**
 * A painted colour table ([ColorTable]'s strip) applied while drawing, on the GPU (Android 13 and later):
 * nothing is worked out in the background or kept, so a scrolling Galeri never shows the raw colours first.
 */
@TargetApi(33)
object GpuGrade {
    private const val AGSL = """
        uniform shader image;
        uniform shader lut;
        uniform float n;
        half4 main(float2 p) {
            half4 c = image.eval(p);
            float a = max(float(c.a), 0.0001);
            float3 col = clamp(float3(c.rgb) / a, 0.0, 1.0) * (n - 1.0);
            float b0 = floor(col.b);
            float b1 = min(b0 + 1.0, n - 1.0);
            float fb = col.b - b0;
            half3 lo = lut.eval(float2(b0 * n + col.r + 0.5, col.g + 0.5)).rgb;
            half3 hi = lut.eval(float2(b1 * n + col.r + 0.5, col.g + 0.5)).rgb;
            return half4(mix(lo, hi, half(fb)) * c.a, c.a);
        }
    """

    /** A shader that draws [art] into [r] through the table in [strip]. */
    fun shader(art: Bitmap, strip: Bitmap, r: RectF): Shader {
        val image = BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(Matrix().apply { setRectToRect(RectF(0f, 0f, art.width.toFloat(), art.height.toFloat()), r, Matrix.ScaleToFit.FILL) })
            filterMode = BitmapShader.FILTER_MODE_LINEAR
        }
        val lut = BitmapShader(strip, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply { filterMode = BitmapShader.FILTER_MODE_LINEAR }
        return RuntimeShader(AGSL).apply {
            setInputShader("image", image)
            setInputShader("lut", lut)
            setFloatUniform("n", strip.height.toFloat())
        }
    }
}
