package com.example.burgermini

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrackingScreen(
    state: AppState,
    onBack: () -> Unit,
    onPick: (target: String) -> Unit,
) {
    var showEdit by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<String?>(null) }
    val o = state.order
    val ready = o.status == OrderStatus.READY

    Column(
        Modifier
            .fillMaxSize()
            .background(Pal.TrackBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(56.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).testTag("back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = Pal.Brown)
            }
            Text(
                "Трекинг заказа",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Pal.Brown,
            )
            IconButton(
                onClick = { showEdit = true },
                modifier = Modifier.align(Alignment.CenterEnd).testTag("edit-order"),
            ) { Icon(Icons.Default.Edit, "Править заказ", tint = Pal.Brown) }
        }

        Text(
            if (ready) "Заказ готов!" else "Готовим",
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            textAlign = TextAlign.Center,
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Pal.Brown,
        )

        StepBar(current = if (ready) 3 else 1)
        Spacer(Modifier.height(20.dp))

        // Баннер «игра»
        Surface(shape = RoundedCornerShape(28.dp), color = Pal.Red, modifier = Modifier.fillMaxWidth().height(150.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Рискнешь сыграть?\nПризы ждут",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                )
                Surface(
                    onClick = { info = "game" },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                ) {
                    Text(
                        "Играть",
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Pal.Brown,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // Карточка заказа
        Surface(shape = RoundedCornerShape(32.dp), color = Pal.Card, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            o.number,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Pal.Brown,
                            modifier = Modifier.testTag("order-number"),
                        )
                        Text(o.dateText, fontSize = 20.sp, color = Pal.Soft)
                    }
                    Text(
                        o.total,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Pal.Soft,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Pal.Soft, modifier = Modifier.padding(top = 6.dp))
                }
                StoredImage(
                    store = state.store,
                    name = o.image,
                    modifier = Modifier.padding(vertical = 16.dp).size(96.dp),
                    placeholder = { Text("🍔", fontSize = 48.sp, modifier = Modifier.align(Alignment.Center)) },
                )
                HorizontalDivider(color = Pal.Line)
                Spacer(Modifier.height(18.dp))
                Text("В ресторане", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Pal.Brown)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        o.address,
                        modifier = Modifier.weight(1f),
                        fontSize = 18.sp,
                        color = Pal.Soft,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.size(12.dp))
                    Surface(shape = RoundedCornerShape(50), color = Pal.Chip) {
                        Text(
                            "${o.distance}   ⤴ Маршрут",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Pal.Brown,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = Pal.Line)
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            o.noteTitle,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Pal.Brown,
                            modifier = Modifier.testTag("note-title"),
                        )
                        Text(o.note, fontSize = 18.sp, color = Pal.Soft, modifier = Modifier.testTag("note"))
                    }
                    Box(
                        Modifier.size(56.dp).clip(CircleShape).background(Pal.Chip),
                        contentAlignment = Alignment.Center,
                    ) { Text("🍔", fontSize = 26.sp) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Посмотреть чек" to "receipt", "Связаться с нами" to "contact").forEach { (label, key) ->
                Surface(
                    onClick = { info = key },
                    shape = RoundedCornerShape(20.dp),
                    color = Pal.Card,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        label,
                        modifier = Modifier.padding(vertical = 18.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Pal.Brown,
                    )
                }
            }
        }
        Text(
            "Демо-макет · это не настоящий заказ",
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            textAlign = TextAlign.Center,
            fontSize = 12.sp,
            color = Pal.Soft,
        )
    }

    if (showEdit) {
        EditOrderDialog(
            order = o,
            onSave = { state.updateOrder(it); showEdit = false },
            onPickPhoto = { saved ->
                state.updateOrder(saved)
                showEdit = false
                onPick("order")
            },
            onDismiss = { showEdit = false },
        )
    }
    info?.let { key ->
        val (title, body) = when (key) {
            "receipt" -> "Чек" to "Заказ ${o.number}\n${o.dateText}\n\nИтого: ${o.total}\n${o.address}"
            "contact" -> "Связаться с нами" to "В демо-макете эта кнопка ничего не делает."
            else -> "Играть" to "В демо-макете игра не реализована."
        }
        AlertDialog(
            onDismissRequest = { info = null },
            title = { Text(title) },
            text = { Text(body) },
            confirmButton = { TextButton(onClick = { info = null }) { Text("Закрыть") } },
        )
    }
}

@Composable
private fun StepBar(current: Int) {
    val glyphs = listOf("🧾", "🍲", "🍔", "✓")
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        glyphs.forEachIndexed { i, g ->
            val size = if (i == current) 56.dp else 44.dp
            val bg = when {
                i == current -> Pal.Orange
                i < current -> Pal.Orange.copy(alpha = 0.55f)
                else -> Pal.Chip
            }
            Box(
                Modifier.size(size).clip(CircleShape).background(bg),
                contentAlignment = Alignment.Center,
            ) { Text(g, fontSize = if (i == current) 26.sp else 20.sp, color = Color.White) }
        }
    }
}

@Composable
private fun EditOrderDialog(
    order: Order,
    onSave: (Order) -> Unit,
    onPickPhoto: (Order) -> Unit,
    onDismiss: () -> Unit,
) {
    var status by remember { mutableStateOf(order.status) }
    var number by remember { mutableStateOf(order.number) }
    var date by remember { mutableStateOf(order.dateText) }
    var total by remember { mutableStateOf(order.total) }
    var address by remember { mutableStateOf(order.address) }
    var distance by remember { mutableStateOf(order.distance) }
    var noteTitle by remember { mutableStateOf(order.noteTitle) }
    var note by remember { mutableStateOf(order.note) }

    fun current() = order.copy(
        status = status, number = number, dateText = date, total = total,
        address = address, distance = distance, noteTitle = noteTitle, note = note,
    )

    fun field(label: String, value: String, tag: String, onChange: (String) -> Unit, singleLine: Boolean = true) =
        @Composable {
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                label = { Text(label) },
                singleLine = singleLine,
                modifier = Modifier.fillMaxWidth().testTag(tag),
            )
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать заказ") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = status == OrderStatus.COOKING,
                        onClick = {
                            if (status == OrderStatus.READY && noteTitle == Order.READY_TITLE && note == Order.READY_NOTE) {
                                noteTitle = Order.COOKING_TITLE; note = Order.COOKING_NOTE
                            }
                            status = OrderStatus.COOKING
                        },
                        label = { Text("Готовим") },
                        modifier = Modifier.testTag("status-cooking"),
                    )
                    FilterChip(
                        selected = status == OrderStatus.READY,
                        onClick = {
                            if (status == OrderStatus.COOKING && noteTitle == Order.COOKING_TITLE && note == Order.COOKING_NOTE) {
                                noteTitle = Order.READY_TITLE; note = Order.READY_NOTE
                            }
                            status = OrderStatus.READY
                        },
                        label = { Text("Готов") },
                        modifier = Modifier.testTag("status-ready"),
                    )
                }
                field("Номер заказа", number, "f-number", { number = it })()
                field("Дата и время", date, "f-date", { date = it })()
                field("Сумма", total, "f-total", { total = it })()
                field("Адрес ресторана", address, "f-address", { address = it }, singleLine = false)()
                field("Расстояние", distance, "f-distance", { distance = it })()
                field("Заголовок деталей", noteTitle, "f-note-title", { noteTitle = it })()
                field("Подробности", note, "f-note", { note = it }, singleLine = false)()
                TextButton(onClick = { onPickPhoto(current()) }) {
                    Text(if (order.image == null) "Выбрать фото блюда" else "Сменить фото блюда")
                }
                if (order.image != null) {
                    TextButton(onClick = { onSave(current().copy(image = null)) }) { Text("Убрать фото") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(current()) }, modifier = Modifier.testTag("order-save")) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
