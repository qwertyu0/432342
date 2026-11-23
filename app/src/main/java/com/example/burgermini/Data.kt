package com.example.burgermini

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** Ячейка вместо позиции меню: фото, название и цена задаются вручную. */
data class MenuCell(
    val id: String,
    val title: String = "",
    val price: String = "",
    val image: String? = null,
)

enum class OrderStatus { COOKING, READY }

/** Всё, что показывает экран «Трекинг заказа». Любое поле можно править. */
data class Order(
    val status: OrderStatus = OrderStatus.COOKING,
    val number: String = "A515",
    val dateText: String = "20 ноября 17:38",
    val total: String = "349,99 ₽",
    val address: String = "Каширское шоссе 26, Москва",
    val distance: String = "53 м",
    val noteTitle: String = COOKING_TITLE,
    val note: String = COOKING_NOTE,
    val image: String? = null,
) {
    companion object {
        const val COOKING_TITLE = "Как можно быстрее"
        const val COOKING_NOTE = "Выдадим на стойке на подносе"
        const val READY_TITLE = "Заказ готов"
        const val READY_NOTE = "Заберите его на стойке выдачи"
    }
}

/** Хранилище: настройки в SharedPreferences, картинки в filesDir/images. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("burger_mini_state", Context.MODE_PRIVATE)
    private val imagesDir = File(context.filesDir, "images").apply { mkdirs() }

    fun loadCells(): List<MenuCell> {
        val raw = prefs.getString(KEY_CELLS, null) ?: return defaultCells()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                MenuCell(
                    id = o.getString("id"),
                    title = o.optString("title"),
                    price = o.optString("price"),
                    image = o.optString("image").ifEmpty { null },
                )
            }
        } catch (e: Exception) {
            defaultCells()
        }
    }

    fun saveCells(cells: List<MenuCell>) {
        val arr = JSONArray()
        cells.forEach { c ->
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("title", c.title)
                    .put("price", c.price)
                    .put("image", c.image ?: "")
            )
        }
        prefs.edit().putString(KEY_CELLS, arr.toString()).apply()
    }

    fun loadOrder(): Order {
        val raw = prefs.getString(KEY_ORDER, null) ?: return Order()
        return try {
            val o = JSONObject(raw)
            val d = Order()
            Order(
                status = runCatching { OrderStatus.valueOf(o.optString("status")) }
                    .getOrDefault(d.status),
                number = o.optString("number", d.number),
                dateText = o.optString("dateText", d.dateText),
                total = o.optString("total", d.total),
                address = o.optString("address", d.address),
                distance = o.optString("distance", d.distance),
                noteTitle = o.optString("noteTitle", d.noteTitle),
                note = o.optString("note", d.note),
                image = o.optString("image").ifEmpty { null },
            )
        } catch (e: Exception) {
            Order()
        }
    }

    fun saveOrder(order: Order) {
        val o = JSONObject()
            .put("status", order.status.name)
            .put("number", order.number)
            .put("dateText", order.dateText)
            .put("total", order.total)
            .put("address", order.address)
            .put("distance", order.distance)
            .put("noteTitle", order.noteTitle)
            .put("note", order.note)
            .put("image", order.image ?: "")
        prefs.edit().putString(KEY_ORDER, o.toString()).apply()
    }

    /** Копирует выбранную картинку в память приложения (с уменьшением) и возвращает имя файла. */
    fun importImage(resolver: ContentResolver, uri: Uri): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return null
            val name = UUID.randomUUID().toString() + ".png"
            File(imagesDir, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            name
        } catch (e: Exception) {
            null
        }
    }

    fun loadBitmap(name: String): Bitmap? {
        val f = File(imagesDir, name)
        return if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
    }

    fun deleteImage(name: String?) {
        if (name != null) File(imagesDir, name).delete()
    }

    private fun defaultCells() = List(6) { MenuCell(id = (it + 1).toString()) }

    companion object {
        private const val KEY_CELLS = "cells"
        private const val KEY_ORDER = "order"
        private const val MAX_SIDE = 1600
    }
}

/** Состояние приложения. Каждое изменение сразу пишется в Store. */
class AppState(val store: Store) {
    val cells = mutableStateListOf<MenuCell>().apply { addAll(store.loadCells()) }
    var order by mutableStateOf(store.loadOrder())
        private set

    fun updateCell(cell: MenuCell) {
        val i = cells.indexOfFirst { it.id == cell.id }
        if (i < 0) return
        if (cells[i].image != cell.image) store.deleteImage(cells[i].image)
        cells[i] = cell
        store.saveCells(cells)
    }

    fun addCell() {
        val next = (cells.maxOfOrNull { it.id.toLongOrNull() ?: 0L } ?: 0L) + 1
        cells.add(MenuCell(id = next.toString()))
        store.saveCells(cells)
    }

    fun removeCell(id: String) {
        val i = cells.indexOfFirst { it.id == id }
        if (i < 0) return
        store.deleteImage(cells[i].image)
        cells.removeAt(i)
        store.saveCells(cells)
    }

    fun updateOrder(new: Order) {
        if (order.image != new.image) store.deleteImage(order.image)
        order = new
        store.saveOrder(new)
    }

    /** target: "cell:<id>" или "order" */
    fun applyImage(target: String, name: String) {
        if (target == "order") {
            updateOrder(order.copy(image = name))
        } else if (target.startsWith("cell:")) {
            val cell = cells.firstOrNull { it.id == target.removePrefix("cell:") }
            if (cell != null) updateCell(cell.copy(image = name)) else store.deleteImage(name)
        }
    }
}
