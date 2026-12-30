package io.github.aidem12.caratulas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect

/** A sun by day and a moon by night, to go with the temperature. */
object Skies {
    /**
     * From which hour each picture of `draw` is shown: the sun from 7 to 18 and the moon the rest. A watch of twelve hours says 9 both in the morning
     * and at night, so until 12 the picture has the two of them, each on its own lines, and `blinds` hides the ones that are not now.
     */
    val hours = listOf(0, 7, 12, 13, 19)

    private fun picture(size: Int, draw: (Canvas) -> Unit): Bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { draw(Canvas(it)) }

    /** One for each of `hours`. */
    fun draw(size: Int, color: Int): List<Bitmap> {
        val moon = picture(size) { moon(it, size.toFloat(), color) }
        val sun = picture(size) { sun(it, size.toFloat(), color) }
        // The even lines are for the morning and the odd ones for the afternoon.
        fun both(morning: Bitmap, afternoon: Bitmap) = picture(size) { c -> for (y in 0 until size) { val r = Rect(0, y, size, y + 1); c.drawBitmap(if (y % 2 == 0) morning else afternoon, r, r, null) } }
        val early = both(moon, sun)
        return listOf(early, both(sun, moon), early, sun, moon)
    }

    /** Over pictures that have two in one: what hides the odd lines, and what hides the even ones. */
    fun blinds(size: Int): List<Bitmap> = listOf(1, 0).map { odd -> picture(size) { c -> for (y in odd until size step 2) c.drawRect(0f, y.toFloat(), size.toFloat(), y + 1f, Paint().apply { color = Color.BLACK }) } }

    /** A disc with eight rays. */
    private fun sun(c: Canvas, size: Float, color: Int) {
        val m = size / 2; val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = size * .08f; strokeCap = Paint.Cap.ROUND }
        c.drawCircle(m, m, size * .22f, p)
        for (i in 0 until 8) { c.save(); c.rotate(45f * i, m, m); c.drawLine(m, size * .07f, m, size * .16f, p); c.restore() }
    }

    /** A disc without the part that another one covers. */
    private fun moon(c: Canvas, size: Float, color: Int) {
        val whole = Path().apply { addCircle(size * .5f, size * .5f, size * .38f, Path.Direction.CW) }
        whole.op(Path().apply { addCircle(size * .66f, size * .4f, size * .32f, Path.Direction.CW) }, Path.Op.DIFFERENCE)
        c.drawPath(whole, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }
}
