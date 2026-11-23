package com.example.burgermini

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/** Рисует картинку-«бургер» 900x900 с прозрачным фоном и возвращает uri файла. */
fun makeBurgerFile(dir: File, name: String = "burger.png"): Uri {
    val bmp = Bitmap.createBitmap(900, 900, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = Color.rgb(222, 150, 70); c.drawArc(100f, 150f, 800f, 600f, 180f, 180f, true, p)
    p.color = Color.rgb(90, 42, 23); c.drawRect(100f, 430f, 800f, 530f, p)
    p.color = Color.rgb(120, 190, 90); c.drawRect(100f, 530f, 800f, 580f, p)
    p.color = Color.rgb(222, 150, 70); c.drawRect(100f, 580f, 800f, 700f, p)
    val f = File(dir, name)
    FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    return Uri.fromFile(f)
}
