package com.example.burgermini

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class PersistenceTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun defaults_sixEmptyCells_andDefaultOrder() {
        val s = AppState(Store(ctx))
        assertEquals(6, s.cells.size)
        assertTrue(s.cells.all { it.image == null && it.title.isEmpty() })
        assertEquals("A515", s.order.number)
        assertEquals(OrderStatus.COOKING, s.order.status)
    }

    @Test
    fun cellsAndOrder_surviveRestart() {
        val a = AppState(Store(ctx))
        a.updateCell(a.cells[0].copy(title = "Двойной", price = "299 ₽"))
        a.addCell()
        a.updateOrder(a.order.copy(number = "Z42", status = OrderStatus.READY, note = "Забирайте"))

        // «Перезапуск»: новый Store и новый AppState читают те же данные
        val b = AppState(Store(ctx))
        assertEquals(7, b.cells.size)
        assertEquals("Двойной", b.cells[0].title)
        assertEquals("299 ₽", b.cells[0].price)
        assertEquals("Z42", b.order.number)
        assertEquals(OrderStatus.READY, b.order.status)
        assertEquals("Забирайте", b.order.note)
    }

    @Test
    fun importedImage_isCopiedToAppStorage_andSurvivesRestart() {
        val src = makeBurgerFile(ctx.cacheDir)
        val store = Store(ctx)
        val name = store.importImage(ctx.contentResolver, src)
        assertNotNull(name)
        val a = AppState(store)
        a.applyImage("cell:2", name!!)

        // исходный файл удалён — картинка всё равно осталась в памяти приложения
        File(src.path!!).delete()
        val b = AppState(Store(ctx))
        assertEquals(name, b.cells[1].image)
        val bmp = Store(ctx).loadBitmap(name)
        assertNotNull(bmp)
        assertEquals(900, bmp!!.width)
    }

    @Test
    fun replacingAndRemovingImage_deletesOldFile() {
        val store = Store(ctx)
        val n1 = store.importImage(ctx.contentResolver, makeBurgerFile(ctx.cacheDir, "a.png"))!!
        val n2 = store.importImage(ctx.contentResolver, makeBurgerFile(ctx.cacheDir, "b.png"))!!
        val s = AppState(store)
        s.applyImage("cell:1", n1)
        s.applyImage("cell:1", n2)
        assertNull(store.loadBitmap(n1))
        assertNotNull(store.loadBitmap(n2))
        s.removeCell("1")
        assertNull(store.loadBitmap(n2))
        assertFalse(s.cells.any { it.id == "1" })
    }

    @Test
    fun orderPhoto_persists() {
        val store = Store(ctx)
        val n = store.importImage(ctx.contentResolver, makeBurgerFile(ctx.cacheDir))!!
        AppState(store).applyImage("order", n)
        assertEquals(n, AppState(Store(ctx)).order.image)
    }

    @Test
    fun corruptedPrefs_fallBackToDefaults() {
        ctx.getSharedPreferences("burger_mini_state", Context.MODE_PRIVATE).edit()
            .putString("cells", "{not json").putString("order", "[]").commit()
        val s = AppState(Store(ctx))
        assertEquals(6, s.cells.size)
        assertEquals("A515", s.order.number)
    }
}
