package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.example.R
import com.example.model.BikeFrameStyle
import com.example.model.BikeSpec
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class BikeSpriteSet(
    val bikeBody: TextureRegion,
    val wheelFront: TextureRegion,
    val wheelRear: TextureRegion,
    val frontFork: TextureRegion,
    val swingarm: TextureRegion,
    val torso: TextureRegion,
    val helmet: TextureRegion,
    val thigh: TextureRegion,
    val shinBoot: TextureRegion,
    val upperArm: TextureRegion,
    val forearmGlove: TextureRegion,
    private val texturesToDispose: List<Texture>
) {
    fun dispose() {
        texturesToDispose.forEach { it.dispose() }
    }
}

class CommonGameTextures(
    val coin: TextureRegion,
    val star: TextureRegion,
    val particleSoft: TextureRegion,
    val checkpointPole: TextureRegion,
    val checkpointFlag: TextureRegion,
    val finishArch: TextureRegion,
    val menuBackdrop: Texture?,
    val garageBackdrop: Texture?,
    private val textures: List<Texture>
) {
    fun dispose() {
        textures.forEach { it.dispose() }
        menuBackdrop?.dispose()
        garageBackdrop?.dispose()
    }
}

object BikeAssetFactory {

    fun createCommonTextures(context: Context): CommonGameTextures {
        val disposables = mutableListOf<Texture>()
        fun reg(bmp: Bitmap): TextureRegion {
            val tex = bitmapToTexture(bmp)
            bmp.recycle()
            disposables.add(tex)
            return TextureRegion(tex)
        }

        val menuTex = loadDrawableTexture(context, R.drawable.img_menu_backdrop)
        val garageTex = loadDrawableTexture(context, R.drawable.img_garage_stage)

        return CommonGameTextures(
            coin = reg(drawCoinBitmap()),
            star = reg(drawStarBitmap()),
            particleSoft = reg(drawParticleBitmap()),
            checkpointPole = reg(drawPoleBitmap()),
            checkpointFlag = reg(drawFlagBitmap(isFinish = false)),
            finishArch = reg(drawFlagBitmap(isFinish = true)),
            menuBackdrop = menuTex,
            garageBackdrop = garageTex,
            textures = disposables
        )
    }

    fun createBikeAndRiderSprites(
        spec: BikeSpec,
        bikePrimaryColor: Int,
        bikeAccentColor: Int,
        skinId: String,
        outfitPrimaryColor: Int,
        outfitSecondaryColor: Int,
        helmetPrimaryColor: Int,
        helmetVisorColor: Int
    ): BikeSpriteSet {
        val textures = mutableListOf<Texture>()
        fun reg(bmp: Bitmap): TextureRegion {
            val tex = bitmapToTexture(bmp)
            bmp.recycle()
            textures.add(tex)
            return TextureRegion(tex)
        }

        val wheelScale = if (spec.style == BikeFrameStyle.MONSTER_BIKE) 1.15f else 1.0f
        val wheelRear = reg(drawWheelBitmap(bikePrimaryColor, bikeAccentColor, wheelScale, isSport = spec.style == BikeFrameStyle.SPORT_BIKE || spec.style == BikeFrameStyle.SUPER_BIKE || spec.style == BikeFrameStyle.AERO_GP))
        val wheelFront = reg(drawWheelBitmap(bikePrimaryColor, bikeAccentColor, wheelScale, isSport = spec.style == BikeFrameStyle.SPORT_BIKE || spec.style == BikeFrameStyle.SUPER_BIKE || spec.style == BikeFrameStyle.AERO_GP))

        return BikeSpriteSet(
            bikeBody = reg(drawBikeBodyBitmap(spec, bikePrimaryColor, bikeAccentColor, skinId)),
            wheelFront = wheelFront,
            wheelRear = wheelRear,
            frontFork = reg(drawFrontForkBitmap(bikePrimaryColor, spec.style)),
            swingarm = reg(drawSwingarmBitmap(bikeAccentColor)),
            torso = reg(drawTorsoBitmap(outfitPrimaryColor, outfitSecondaryColor)),
            helmet = reg(drawHelmetBitmap(helmetPrimaryColor, helmetVisorColor)),
            thigh = reg(drawThighBitmap(outfitPrimaryColor, outfitSecondaryColor)),
            shinBoot = reg(drawShinBootBitmap(outfitPrimaryColor, outfitSecondaryColor)),
            upperArm = reg(drawUpperArmBitmap(outfitPrimaryColor, outfitSecondaryColor)),
            forearmGlove = reg(drawForearmGloveBitmap(outfitPrimaryColor, outfitSecondaryColor)),
            texturesToDispose = textures
        )
    }

    private fun loadDrawableTexture(context: Context, resId: Int): Texture? {
        return try {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
            val tex = bitmapToTexture(bmp)
            bmp.recycle()
            tex
        } catch (_: Exception) {
            null
        }
    }

    private fun bitmapToTexture(bitmap: Bitmap): Texture {
        val w = bitmap.width
        val h = bitmap.height
        val pixmap = Pixmap(w, h, Pixmap.Format.RGBA8888)
        val intPixels = IntArray(w * h)
        bitmap.getPixels(intPixels, 0, w, 0, 0, w, h)
        val bytes = ByteArray(w * h * 4)
        var idx = 0
        for (argb in intPixels) {
            val a = (argb ushr 24) and 0xFF
            val r = (argb ushr 16) and 0xFF
            val g = (argb ushr 8) and 0xFF
            val b = argb and 0xFF
            bytes[idx++] = r.toByte()
            bytes[idx++] = g.toByte()
            bytes[idx++] = b.toByte()
            bytes[idx++] = a.toByte()
        }
        val buf: ByteBuffer = pixmap.pixels
        buf.position(0)
        buf.put(bytes)
        buf.position(0)
        val tex = Texture(pixmap)
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        return tex
    }

    private fun inkPaint(width: Float = 5f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#111827")
        strokeWidth = width
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private fun shadeColor(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }

    private fun drawWheelBitmap(primary: Int, accent: Int, scale: Float, isSport: Boolean): Bitmap {
        val size = 160
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = size / 2f
        val cy = size / 2f
        val outerR = 68f * scale.coerceAtMost(1.06f)
        val rimR = 45f

        // Knobby tire treads (if motocross/dirt)
        if (!isSport) {
            val treadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#18181B") }
            for (i in 0 until 20) {
                val ang = (i * 18.0) * PI / 180.0
                val tx = cx + cos(ang).toFloat() * (outerR + 2f)
                val ty = cy + sin(ang).toFloat() * (outerR + 2f)
                c.save()
                c.translate(tx, ty)
                c.rotate((i * 18f))
                c.drawRoundRect(-4f, -7f, 4f, 7f, 2f, 2f, treadPaint)
                c.restore()
            }
        }

        // Tire rubber body
        val tirePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, outerR, Color.parseColor("#3F3F46"), Color.parseColor("#111827"), Shader.TileMode.CLAMP)
        }
        c.drawCircle(cx, cy, outerR, tirePaint)
        c.drawCircle(cx, cy, outerR, inkPaint(4f))

        // Inner tire wall + colored rim stripe
        c.drawCircle(cx, cy, rimR + 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = primary
        })
        c.drawCircle(cx, cy, rimR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") })

        // Spokes
        val spokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = if (isSport) 5.5f else 3f
            strokeCap = Paint.Cap.ROUND
        }
        val spokeCount = if (isSport) 6 else 12
        for (i in 0 until spokeCount) {
            val ang = (i * 360.0 / spokeCount) * PI / 180.0
            c.drawLine(
                cx + cos(ang).toFloat() * 14f,
                cy + sin(ang).toFloat() * 14f,
                cx + cos(ang).toFloat() * (rimR - 2f),
                cy + sin(ang).toFloat() * (rimR - 2f),
                spokePaint
            )
        }

        // Brake rotor disc
        c.drawCircle(cx, cy, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#94A3B8")
        })
        // Hub cap
        c.drawCircle(cx, cy, 13f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
        c.drawCircle(cx, cy, 13f, inkPaint(3.5f))
        c.drawCircle(cx, cy, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E293B") })
        return bmp
    }

    private fun drawBikeBodyBitmap(spec: BikeSpec, primary: Int, accent: Int, skinId: String): Bitmap {
        val w = 360
        val h = 210
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val ink = inkPaint(5f)

        // Engine block + crank case (central mechanical core)
        val enginePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(130f, 110f, 220f, 175f, Color.parseColor("#94A3B8"), Color.parseColor("#334155"), Shader.TileMode.CLAMP)
        }
        val enginePath = Path().apply {
            moveTo(132f, 118f)
            lineTo(220f, 115f)
            lineTo(232f, 165f)
            lineTo(142f, 172f)
            close()
        }
        c.drawPath(enginePath, enginePaint)
        c.drawPath(enginePath, ink)
        // Cooling fins
        val finPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E293B"); strokeWidth = 3f }
        for (fy in 126..154 step 7) {
            c.drawLine(148f, fy.toFloat(), 208f, fy.toFloat(), finPaint)
        }
        // Clutch cover emblem
        c.drawCircle(176f, 154f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569") })
        c.drawCircle(176f, 154f, 16f, inkPaint(3.5f))
        c.drawCircle(176f, 154f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })

        // Exhaust header & muffler
        val pipePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 11f
            color = Color.parseColor("#CBD5E1")
            strokeCap = Paint.Cap.ROUND
        }
        val exhaustPath = Path().apply {
            moveTo(208f, 128f)
            cubicTo(245f, 150f, 145f, 145f, 62f, 102f)
        }
        c.drawPath(exhaustPath, Paint(pipePaint).apply { strokeWidth = 16f; color = Color.parseColor("#111827") })
        c.drawPath(exhaustPath, pipePaint)
        // Muffler canister
        val muffler = Path().apply {
            moveTo(95f, 110f)
            lineTo(42f, 90f)
            lineTo(36f, 108f)
            lineTo(89f, 124f)
            close()
        }
        c.drawPath(muffler, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(40f, 88f, 90f, 125f, Color.parseColor("#E2E8F0"), Color.parseColor("#475569"), Shader.TileMode.CLAMP)
        })
        c.drawPath(muffler, inkPaint(4f))

        // Tubular frame rails
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 9f
            color = Color.parseColor("#1E293B")
            strokeCap = Paint.Cap.ROUND
        }
        c.drawLine(108f, 102f, 245f, 76f, framePaint)
        c.drawLine(140f, 160f, 245f, 76f, framePaint)
        c.drawLine(112f, 102f, 142f, 158f, framePaint)

        // Saddle Seat
        val seatPath = Path().apply {
            moveTo(92f, 88f)
            quadTo(148f, 108f, 196f, 92f)
            lineTo(190f, 78f)
            quadTo(140f, 90f, 96f, 74f)
            close()
        }
        c.drawPath(seatPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#18181B") })
        c.drawPath(seatPath, inkPaint(4f))

        // Sculpted Bodywork / Fuel Tank / Fairing (varies by BikeFrameStyle)
        val bodyGrad = LinearGradient(60f, 45f, 290f, 130f, shadeColor(primary, 1.18f), shadeColor(primary, 0.72f), Shader.TileMode.CLAMP)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = bodyGrad }

        val fairingPath = when (spec.style) {
            BikeFrameStyle.SPORT_BIKE, BikeFrameStyle.SUPER_BIKE, BikeFrameStyle.AERO_GP, BikeFrameStyle.APEX_LEGEND -> Path().apply {
                moveTo(52f, 68f)
                lineTo(126f, 84f)
                lineTo(186f, 86f)
                quadTo(228f, 52f, 286f, 66f)
                quadTo(318f, 88f, 294f, 126f)
                lineTo(224f, 136f)
                lineTo(196f, 106f)
                lineTo(118f, 104f)
                close()
            }
            BikeFrameStyle.TURBO_CHOPPER -> Path().apply {
                moveTo(72f, 84f)
                lineTo(162f, 92f)
                quadTo(215f, 54f, 275f, 72f)
                lineTo(260f, 104f)
                lineTo(156f, 114f)
                close()
            }
            else -> Path().apply {
                // Aggressive Motocross / Enduro / Monster shrouds & rear tail
                moveTo(42f, 62f)
                quadTo(96f, 76f, 146f, 92f)
                lineTo(186f, 82f)
                quadTo(222f, 52f, 266f, 62f)
                lineTo(298f, 78f)
                lineTo(272f, 106f)
                lineTo(214f, 118f)
                lineTo(174f, 102f)
                lineTo(108f, 96f)
                close()
            }
        }
        c.drawPath(fairingPath, bodyPaint)
        c.drawPath(fairingPath, ink)

        // Skin decals & accent stripes
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val decalPath = Path().apply {
            moveTo(196f, 84f)
            lineTo(274f, 72f)
            lineTo(254f, 92f)
            lineTo(204f, 98f)
            close()
        }
        c.drawPath(decalPath, stripePaint)

        if (skinId == "skin_flames") {
            val flamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FACC15") }
            val flame = Path().apply {
                moveTo(270f, 76f); lineTo(222f, 82f); lineTo(240f, 92f); lineTo(204f, 98f); lineTo(258f, 94f); close()
            }
            c.drawPath(flame, flamePaint)
        } else if (skinId == "skin_checkered") {
            val sqPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111827") }
            for (i in 0..3) {
                c.drawRect(212f + i * 12f, 82f, 218f + i * 12f, 88f, sqPaint)
                c.drawRect(218f + i * 12f, 88f, 224f + i * 12f, 94f, sqPaint)
            }
        } else if (skinId == "skin_lightning") {
            val bolt = Path().apply {
                moveTo(265f, 68f); lineTo(228f, 86f); lineTo(244f, 88f); lineTo(212f, 108f); lineTo(234f, 90f); lineTo(218f, 88f); close()
            }
            c.drawPath(bolt, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A") })
        }

        // Front number plate / headlight + windscreen
        val visorPath = Path().apply {
            moveTo(264f, 60f)
            quadTo(286f, 34f, 310f, 44f)
            lineTo(298f, 74f)
            close()
        }
        c.drawPath(visorPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#38BDF8") })
        c.drawPath(visorPath, inkPaint(4f))

        // Handlebars & grips
        c.drawLine(254f, 62f, 238f, 32f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 8f; strokeCap = Paint.Cap.ROUND })
        c.drawCircle(236f, 31f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111827") })

        // Specular highlight along top of tank
        c.drawLine(204f, 68f, 250f, 64f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 255, 255, 255)
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
        })
        return bmp
    }

    private fun drawFrontForkBitmap(primary: Int, style: BikeFrameStyle): Bitmap {
        val w = 72
        val h = 150
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        // Upper gold/anodized fork stanchion
        c.drawRoundRect(26f, 8f, 44f, 84f, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(26f, 0f, 44f, 0f, Color.parseColor("#F59E0B"), Color.parseColor("#FEF3C7"), Shader.TileMode.CLAMP)
        })
        c.drawRoundRect(26f, 8f, 44f, 84f, 6f, 6f, inkPaint(4f))
        // Lower fork slider
        c.drawRoundRect(29f, 76f, 41f, 142f, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1") })
        c.drawRoundRect(29f, 76f, 41f, 142f, 5f, 5f, inkPaint(3.5f))
        // Front mudguard fender
        val fender = Path().apply {
            moveTo(28f, 46f)
            quadTo(56f, 36f, 68f, 58f)
            lineTo(54f, 64f)
            quadTo(44f, 52f, 28f, 56f)
            close()
        }
        c.drawPath(fender, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        c.drawPath(fender, inkPaint(3.5f))
        return bmp
    }

    private fun drawSwingarmBitmap(accent: Int): Bitmap {
        val w = 140
        val h = 50
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val arm = Path().apply {
            moveTo(16f, 28f); lineTo(126f, 16f); lineTo(126f, 32f); lineTo(18f, 40f); close()
        }
        c.drawPath(arm, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 16f, 0f, 40f, Color.parseColor("#E2E8F0"), Color.parseColor("#64748B"), Shader.TileMode.CLAMP)
        })
        c.drawPath(arm, inkPaint(4f))
        c.drawCircle(24f, 33f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
        return bmp
    }

    private fun drawTorsoBitmap(primary: Int, secondary: Int): Bitmap {
        val w = 120
        val h = 140
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val jacket = Path().apply {
            moveTo(32f, 18f)
            quadTo(62f, 10f, 92f, 26f)
            lineTo(84f, 118f)
            quadTo(56f, 128f, 30f, 112f)
            close()
        }
        c.drawPath(jacket, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(28f, 14f, 92f, 120f, shadeColor(primary, 1.15f), shadeColor(primary, 0.7f), Shader.TileMode.CLAMP)
        })
        c.drawPath(jacket, inkPaint(4.5f))

        // Chest protector & racing stripe
        val armor = Path().apply {
            moveTo(46f, 28f); lineTo(84f, 32f); lineTo(78f, 82f); lineTo(44f, 78f); close()
        }
        c.drawPath(armor, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
        c.drawPath(armor, inkPaint(3f))
        // Belt
        c.drawRoundRect(30f, 102f, 84f, 116f, 4f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111827") })
        return bmp
    }

    private fun drawHelmetBitmap(primary: Int, visorColor: Int): Bitmap {
        val size = 120
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        // Shell
        val shell = Path().apply {
            moveTo(22f, 72f)
            cubicTo(16f, 28f, 52f, 12f, 86f, 24f)
            cubicTo(106f, 34f, 108f, 66f, 98f, 86f)
            lineTo(66f, 94f)
            quadTo(34f, 94f, 22f, 72f)
            close()
        }
        c.drawPath(shell, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(20f, 16f, 98f, 90f, shadeColor(primary, 1.2f), shadeColor(primary, 0.68f), Shader.TileMode.CLAMP)
        })
        c.drawPath(shell, inkPaint(4.5f))

        // Racing stripe
        val stripe = Path().apply {
            moveTo(30f, 38f); quadTo(60f, 20f, 88f, 28f); lineTo(82f, 38f); quadTo(56f, 30f, 28f, 46f); close()
        }
        c.drawPath(stripe, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        // Glossy tinted visor
        val visor = Path().apply {
            moveTo(64f, 38f)
            lineTo(98f, 42f)
            quadTo(102f, 62f, 88f, 68f)
            lineTo(62f, 60f)
            close()
        }
        c.drawPath(visor, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(62f, 38f, 98f, 68f, visorColor, Color.parseColor("#0F172A"), Shader.TileMode.CLAMP)
        })
        c.drawPath(visor, inkPaint(3.5f))
        // Visor glint
        c.drawLine(70f, 44f, 90f, 46f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 255, 255, 255); strokeWidth = 3f; strokeCap = Paint.Cap.ROUND })

        // Motocross aero peak
        val peak = Path().apply {
            moveTo(64f, 26f); lineTo(112f, 18f); lineTo(104f, 30f); lineTo(68f, 32f); close()
        }
        c.drawPath(peak, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shadeColor(primary, 0.85f) })
        c.drawPath(peak, inkPaint(3.5f))
        return bmp
    }

    private fun drawThighBitmap(primary: Int, secondary: Int): Bitmap {
        val w = 90
        val h = 56
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawRoundRect(8f, 10f, 78f, 44f, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(8f, 10f, 78f, 44f, primary, shadeColor(primary, 0.72f), Shader.TileMode.CLAMP)
        })
        c.drawRoundRect(8f, 10f, 78f, 44f, 16f, 16f, inkPaint(4f))
        // Knee pad
        c.drawCircle(72f, 27f, 13f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
        c.drawCircle(72f, 27f, 13f, inkPaint(3.5f))
        return bmp
    }

    private fun drawShinBootBitmap(primary: Int, secondary: Int): Bitmap {
        val w = 72
        val h = 110
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        // Shin pants
        c.drawRoundRect(16f, 8f, 46f, 56f, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shadeColor(primary, 0.85f) })
        c.drawRoundRect(16f, 8f, 46f, 56f, 10f, 10f, inkPaint(4f))
        // Motocross racing boot
        val boot = Path().apply {
            moveTo(14f, 44f)
            lineTo(48f, 44f)
            lineTo(50f, 78f)
            lineTo(66f, 86f)
            lineTo(66f, 100f)
            lineTo(12f, 100f)
            close()
        }
        c.drawPath(boot, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(12f, 44f, 66f, 100f, Color.parseColor("#F8FAFC"), Color.parseColor("#475569"), Shader.TileMode.CLAMP)
        })
        c.drawPath(boot, inkPaint(4f))
        // Boot accent buckles
        c.drawRect(18f, 56f, 46f, 64f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
        c.drawRect(18f, 70f, 46f, 78f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        return bmp
    }

    private fun drawUpperArmBitmap(primary: Int, secondary: Int): Bitmap {
        val w = 80
        val h = 44
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawRoundRect(8f, 8f, 70f, 36f, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        c.drawRoundRect(8f, 8f, 70f, 36f, 14f, 14f, inkPaint(4f))
        c.drawCircle(66f, 22f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
        c.drawCircle(66f, 22f, 10f, inkPaint(3f))
        return bmp
    }

    private fun drawForearmGloveBitmap(primary: Int, secondary: Int): Bitmap {
        val w = 84
        val h = 40
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawRoundRect(8f, 8f, 58f, 32f, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shadeColor(primary, 0.9f) })
        c.drawRoundRect(8f, 8f, 58f, 32f, 10f, 10f, inkPaint(3.5f))
        // Racing glove
        c.drawRoundRect(52f, 6f, 78f, 34f, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
        c.drawRoundRect(52f, 6f, 78f, 34f, 10f, 10f, inkPaint(3.5f))
        return bmp
    }

    private fun drawCoinBitmap(): Bitmap {
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawCircle(48f, 48f, 40f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(36f, 36f, 44f, Color.parseColor("#FEF08A"), Color.parseColor("#D97706"), Shader.TileMode.CLAMP)
        })
        c.drawCircle(48f, 48f, 40f, inkPaint(4.5f))
        c.drawCircle(48f, 48f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            color = Color.parseColor("#B45309")
        })
        // Inner vertical emblem bar
        c.drawRoundRect(43f, 28f, 53f, 68f, 4f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFBEB") })
        return bmp
    }

    private fun drawStarBitmap(): Bitmap {
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) 40f else 18f
            val ang = (-90 + i * 36) * PI / 180.0
            val px = 48f + cos(ang).toFloat() * r
            val py = 48f + sin(ang).toFloat() * r
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(20f, 10f, 76f, 86f, Color.parseColor("#FEF08A"), Color.parseColor("#F59E0B"), Shader.TileMode.CLAMP)
        })
        c.drawPath(path, inkPaint(4f))
        return bmp
    }

    private fun drawParticleBitmap(): Bitmap {
        val size = 64
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawCircle(32f, 32f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(32f, 32f, 30f, Color.WHITE, Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP)
        })
        return bmp
    }

    private fun drawPoleBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(24, 160, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawRoundRect(6f, 6f, 18f, 156f, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") })
        c.drawRoundRect(6f, 6f, 18f, 156f, 5f, 5f, inkPaint(3.5f))
        c.drawCircle(12f, 10f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FBBF24") })
        return bmp
    }

    private fun drawFlagBitmap(isFinish: Boolean): Bitmap {
        val w = 120
        val h = 72
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (isFinish) {
            val cell = 18f
            for (row in 0..3) {
                for (col in 0..5) {
                    val isBlack = (row + col) % 2 == 0
                    c.drawRect(
                        col * cell, row * cell, (col + 1) * cell, (row + 1) * cell,
                        Paint().apply { color = if (isBlack) Color.parseColor("#111827") else Color.WHITE }
                    )
                }
            }
            c.drawRect(2f, 2f, w - 2f, h - 2f, inkPaint(4f))
        } else {
            val flag = Path().apply {
                moveTo(4f, 6f); lineTo(114f, 24f); lineTo(4f, 52f); close()
            }
            c.drawPath(flag, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E") })
            c.drawPath(flag, inkPaint(4f))
        }
        return bmp
    }
}
