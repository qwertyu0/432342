package com.example.burgermini

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class AppUiTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    private fun settle() {
        if (rule.mainClock.autoAdvance) rule.waitForIdle() else rule.mainClock.advanceTimeBy(600)
    }
    // Пока в поле ввода мигает курсор, под Robolectric Compose не «успокаивается»:
    // на время ввода текста часы переводим на ручной режим.
    private fun manualClock() { rule.mainClock.autoAdvance = false }
    private fun autoClock() { rule.mainClock.autoAdvance = true; rule.waitForIdle() }
    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        settle()
    }
    private fun recreate() { scenario!!.recreate(); settle() }
    private fun scrollTo(tag: String) {
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag)); settle()
    }
    private fun tap(n: SemanticsNodeInteraction) { n.performClick(); settle() }
    private fun type(tag: String, text: String) { rule.onNodeWithTag(tag).performTextReplacement(text); settle() }
    private fun openOrder() = tap(rule.onNodeWithTag("active-order"))

    private fun loadedImages() =
        rule.onAllNodes(hasTestTag("img-loaded"), useUnmergedTree = true).fetchSemanticsNodes().size

    private fun awaitImages(count: Int = 1) {
        repeat(200) {
            settle()
            if (loadedImages() >= count) return
            Thread.sleep(25)
        }
        throw AssertionError("Картинки не загрузились (ожидали $count, есть ${loadedImages()})")
    }

    private fun shot(name: String) {
        settle()
        val dir = File("build/screenshots").apply { mkdirs() }
        scenario!!.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(bmp))
            FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @After fun tearDown() { scenario?.close() }

    @Test
    fun home_showsEmptyCells_andActiveOrderBanner() {
        launch()
        rule.onNodeWithText("Готовим заказ").assertExists()
        scrollTo("cell-1"); rule.onNodeWithTag("cell-1").assertExists()
        scrollTo("cell-6"); rule.onNodeWithTag("cell-6").assertExists()
        shot("01_home_cells")
    }

    @Test
    fun addCell_addsSeventh_andItPersists() {
        launch()
        scrollTo("add-cell"); tap(rule.onNodeWithTag("add-cell"))
        scrollTo("cell-7"); rule.onNodeWithTag("cell-7").assertExists()
        recreate()
        scrollTo("cell-7"); rule.onNodeWithTag("cell-7").assertExists()
    }

    @Test
    fun editCell_titleAndPrice_persistAfterRestart() {
        launch()
        scrollTo("cell-2")
        rule.onNodeWithTag("cell-2").performTouchInput { longClick() }; settle()
        type("cell-title", "Чизбургер")
        type("cell-price", "199 ₽")
        tap(rule.onNodeWithTag("cell-save"))
        rule.onNodeWithText("Чизбургер").assertExists()
        rule.onNodeWithText("199 ₽").assertExists()
        recreate()
        scrollTo("cell-2")
        rule.onNodeWithText("Чизбургер").assertExists()
        rule.onNodeWithText("199 ₽").assertExists()
        // и после «полного» перезапуска — из хранилища
        assertEquals("Чизбургер", AppState(Store(ctx)).cells[1].title)
    }

    @Test
    fun seededImage_isShown_andSurvivesActivityRecreate() {
        val store = Store(ctx)
        val name = store.importImage(ctx.contentResolver, makeBurgerFile(ctx.cacheDir))!!
        val st = AppState(store)
        st.updateCell(st.cells[0].copy(title = "Двойной сыр", price = "349,99 ₽", image = name))
        st.updateCell(st.cells[1].copy(title = "Куриный", price = "299,99 ₽", image = name))
        launch()
        scrollTo("cell-1"); awaitImages(1)
        scrollTo("cell-1"); shot("02_home_with_photos")
        recreate()
        scrollTo("cell-1"); awaitImages(1)
        rule.onNodeWithText("Двойной сыр").assertExists()
    }

    @Test
    fun orderScreen_edit_numberStatusDetails_persist() {
        launch()
        openOrder()
        rule.onNodeWithTag("order-number").assertTextEquals("A515")
        rule.onNodeWithText("Готовим").assertExists()
        shot("03_tracking_cooking")

        tap(rule.onNodeWithTag("edit-order"))
        type("f-number", "B777")
        type("f-total", "1 250 ₽")
        tap(rule.onNodeWithTag("status-ready"))
        type("f-note", "Окно №3")
        tap(rule.onNodeWithTag("order-save"))

        rule.onNodeWithTag("order-number").assertTextEquals("B777")
        rule.onNodeWithText("Заказ готов!").assertExists()
        rule.onNodeWithTag("note-title").assertTextEquals("Заказ готов")
        rule.onNodeWithTag("note").assertTextEquals("Окно №3")
        rule.onNodeWithText("1 250 ₽").assertExists()
        shot("04_tracking_ready")

        recreate()
        rule.onNodeWithTag("order-number").assertTextEquals("B777")
        rule.onNodeWithText("Заказ готов!").assertExists()

        // назад на главную — баннер показывает «готов»
        tap(rule.onNodeWithTag("back"))
        rule.onNodeWithText("Заказ готов!").assertExists()
        assertEquals("B777", AppState(Store(ctx)).order.number)
    }

    @Test
    fun receiptDialog_showsCurrentOrder() {
        launch()
        openOrder()
        tap(rule.onNodeWithText("Посмотреть чек"))
        rule.onNodeWithText("Чек").assertExists()
        rule.onNodeWithText("Заказ A515", substring = true).assertExists()
    }
}
