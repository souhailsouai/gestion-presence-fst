package tn.utm.fst.gestionpresence.nativeapp.core.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Paint
import android.graphics.Typeface

/**
 * PDF au style LaTeX (académique), comme sur le site (V57) :
 *  - police à empattements (Times / Noto Serif) partout ;
 *  - fonds de couleur remplacés par des gris très clairs (les différences restent visibles à l'impression) ;
 *  - texte noir, rouge sombre gardé pour ce qui est rouge (absences, « aucun TP ») ;
 *  - traits noirs fins.
 * Les générateurs gardent leur mise en page : il suffit qu'ils prennent ces pinceaux.
 */
object AcademicPdf {
    private fun lum(c: Int) = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)

    /** Fond : blanc reste blanc ; une couleur devient un gris clair (plus elle est foncée, plus le gris est marqué). */
    fun fill(c: Int): Int {
        val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
        val l = lum(c); val sat = maxOf(r, g, b) - minOf(r, g, b)
        if (l >= 252 && sat < 6) return Color.argb(Color.alpha(c), 255, 255, 255)
        val v = if (l < 140) 226 else minOf(247, (228 + (l - 140) / 115 * 19).toInt())
        return Color.argb(Color.alpha(c), v, v, v)
    }

    /** Texte : noir, sauf le rouge (rouge sombre) ; le blanc (sur fond foncé devenu clair) passe en noir. */
    fun ink(c: Int): Int {
        val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
        if (r > 140 && g < 90 && b < 90) return Color.rgb(150, 0, 0)
        val l = lum(c)
        if (l > 200) return Color.BLACK
        val grey = maxOf(r, g, b) - minOf(r, g, b) < 25
        return if (grey && l > 60) Color.rgb(60, 60, 60) else Color.BLACK
    }

    /** Traits : noirs, sauf les traits très clairs (quadrillage discret) gardés gris. */
    fun rule(c: Int): Int = when { lum(c) > 235 -> c; lum(c) > 170 -> Color.rgb(180, 180, 180); else -> Color.BLACK }

    private const val MM = 72f / 25.4f
    private var utm: Bitmap? = null
    private var fst: Bitmap? = null

    /** Logos UTM (à gauche) et FST (à droite) aux extrémités d'un bandeau, en millimètres. */
    fun logos(context: Context, c: Canvas, x: Float, y: Float, w: Float, h: Float) {
        runCatching {
            val res = context.resources
            if (utm == null) utm = BitmapFactory.decodeResource(res, tn.utm.fst.gestionpresence.nativeapp.R.drawable.utm_logo)
            if (fst == null) fst = BitmapFactory.decodeResource(res, tn.utm.fst.gestionpresence.nativeapp.R.drawable.fst_logo)
            val s = maxOf(6f, h - 2f); val top = y + (h - s) / 2
            val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            utm?.let { b -> val iw = s * b.width / b.height; c.drawBitmap(b, null, RectF((x + 1.5f) * MM, top * MM, (x + 1.5f + iw) * MM, (top + s) * MM), paint) }
            fst?.let { b -> val iw = s * b.width / b.height; c.drawBitmap(b, null, RectF((x + w - 1.5f - iw) * MM, top * MM, (x + w - 1.5f) * MM, (top + s) * MM), paint) }
        }
    }

    fun serif(style: Int = Typeface.NORMAL): Typeface = Typeface.create(Typeface.SERIF, style)

    /** Pinceau de fond. */
    class FillPaint : Paint() {
        init { style = Style.FILL; isAntiAlias = true }
        override fun setColor(color: Int) = super.setColor(fill(color))
    }

    /** Pinceau de texte : couleur sobre et police à empattements, même si le générateur demande une autre police. */
    class InkPaint : Paint() {
        init { isAntiAlias = true; super.setTypeface(serif()) }
        override fun setColor(color: Int) = super.setColor(ink(color))
        override fun setTypeface(typeface: Typeface?): Typeface? = super.setTypeface(serif(typeface?.style ?: Typeface.NORMAL))
    }

    /** Pinceau de trait. */
    class RulePaint : Paint() {
        init { style = Style.STROKE; isAntiAlias = true }
        override fun setColor(color: Int) = super.setColor(rule(color))
    }
}
