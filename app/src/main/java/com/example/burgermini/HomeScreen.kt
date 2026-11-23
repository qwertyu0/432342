package com.example.burgermini

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    state: AppState,
    onOpenOrder: () -> Unit,
    onPick: (target: String) -> Unit,
) {
    var editing by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Pal.Bg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { TopBar(address = state.order.address) }
        item { ActiveOrderBanner(state, onOpenOrder) }
        item { Tiles() }
        item { Categories() }
        item { NewsBanner() }
        items(state.cells.chunked(2), key = { row -> row.first().id }) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { cell ->
                    MenuCellView(
                        cell = cell,
                        store = state.store,
                        modifier = Modifier.weight(1f),
                        onClick = { if (cell.image == null) onPick("cell:${cell.id}") else editing = cell.id },
                        onLongClick = { editing = cell.id },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            Surface(
                onClick = { state.addCell() },
                shape = RoundedCornerShape(20.dp),
                color = Pal.Chip,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add-cell"),
            ) {
                Text(
                    "+  Добавить ячейку",
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    color = Pal.Brown,
                )
            }
        }
    }

    val cell = state.cells.firstOrNull { it.id == editing }
    if (cell != null) {
        EditCellDialog(
            cell = cell,
            onSave = { state.updateCell(it); editing = null },
            onPickPhoto = { saved ->
                state.updateCell(saved)
                editing = null
                onPick("cell:${saved.id}")
            },
            onRemovePhoto = { saved -> state.updateCell(saved.copy(image = null)); editing = null },
            onDeleteCell = { state.removeCell(cell.id); editing = null },
            store = state.store,
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun TopBar(address: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Ресторан", fontSize = 14.sp, color = Pal.Soft)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    address,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Pal.Brown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Pal.Brown)
            }
        }
        RoundIcon { Icon(Icons.Default.Search, "Поиск", tint = Pal.Brown) }
        Spacer(Modifier.size(8.dp))
        RoundIcon { Text("▦", fontSize = 20.sp, color = Pal.Brown) }
        Spacer(Modifier.size(8.dp))
        Surface(shape = RoundedCornerShape(50), color = Pal.Orange) {
            Text(
                "♛ 0",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            )
        }
        Spacer(Modifier.size(8.dp))
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Pal.Chip),
            contentAlignment = Alignment.Center,
        ) { Text("🍔", fontSize = 22.sp) }
    }
}

@Composable
private fun RoundIcon(content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Pal.Chip),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun ActiveOrderBanner(state: AppState, onOpen: () -> Unit) {
    val o = state.order
    val ready = o.status == OrderStatus.READY
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(24.dp),
        color = Pal.Card,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active-order"),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Pal.Orange),
                contentAlignment = Alignment.Center,
            ) { Text(if (ready) "✓" else "🍲", fontSize = 22.sp, color = Color.White) }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (ready) "Заказ готов!" else "Готовим заказ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Pal.Brown,
                )
                Text(
                    o.noteTitle,
                    fontSize = 15.sp,
                    color = Pal.Soft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StoredImage(
                store = state.store,
                name = o.image,
                modifier = Modifier.size(56.dp),
                placeholder = { Text("🍔", fontSize = 28.sp, modifier = Modifier.align(Alignment.Center)) },
            )
        }
    }
}

@Composable
private fun Tiles() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("Тратить ♛ проще!", "Вкус выбираешь ты!", "Купоны до −40%").forEach { t ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Pal.Card,
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
            ) {
                Text(
                    t,
                    modifier = Modifier.padding(14.dp),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Pal.Brown,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Categories() {
    val items = listOf("🍔 Новинки", "🍟 Комбо", "🥫 Соусы", "🍔 Бургеры", "🍔 Вкусы", "+7")
    Surface(shape = RoundedCornerShape(28.dp), color = Pal.Card, modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEachIndexed { i, t ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Pal.Chip,
                    border = if (i == 0) androidx.compose.foundation.BorderStroke(2.dp, Pal.Soft) else null,
                ) {
                    Text(
                        t,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Pal.Brown,
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsBanner() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Pal.Orange, Pal.Red))),
    ) {
        Text(
            "Новинки",
            modifier = Modifier.padding(20.dp),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 30.sp,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuCellView(
    cell: MenuCell,
    store: Store,
    modifier: Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Pal.Chip,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("cell-${cell.id}"),
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            StoredImage(
                store = store,
                name = cell.image,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                placeholder = {
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Pal.Orange),
                            contentAlignment = Alignment.Center,
                        ) { Text("+", color = Color.White, fontSize = 32.sp) }
                        Text("Добавить фото", fontSize = 13.sp, color = Pal.Soft, modifier = Modifier.padding(top = 6.dp))
                    }
                },
            )
            Text(
                cell.title.ifBlank { "Название" },
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = if (cell.title.isBlank()) Pal.Soft else Pal.Brown,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Surface(shape = RoundedCornerShape(14.dp), color = Pal.Card, modifier = Modifier.fillMaxWidth()) {
                Text(
                    cell.price.ifBlank { "Цена" },
                    modifier = Modifier.padding(vertical = 12.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = if (cell.price.isBlank()) Pal.Soft else Pal.Brown,
                )
            }
        }
    }
}

@Composable
private fun EditCellDialog(
    cell: MenuCell,
    store: Store,
    onSave: (MenuCell) -> Unit,
    onPickPhoto: (MenuCell) -> Unit,
    onRemovePhoto: (MenuCell) -> Unit,
    onDeleteCell: () -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(cell.id) { mutableStateOf(cell.title) }
    var price by remember(cell.id) { mutableStateOf(cell.price) }
    fun current() = cell.copy(title = title, price = price)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ячейка меню") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cell-title"),
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Цена") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cell-price"),
                )
                Row {
                    TextButton(onClick = { onPickPhoto(current()) }) {
                        Text(if (cell.image == null) "Выбрать фото" else "Сменить фото")
                    }
                    if (cell.image != null) {
                        TextButton(onClick = { onRemovePhoto(current()) }) { Text("Убрать фото") }
                    }
                }
                TextButton(onClick = onDeleteCell) { Text("Удалить ячейку", color = Pal.Red) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(current()) }, modifier = Modifier.testTag("cell-save")) { Text("Готово") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
