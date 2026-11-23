import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var state: AppState
    var onOpenOrder: () -> Void
    var onPick: (String) -> Void
    @State private var editing: MenuCell?

    private let columns = [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)]

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                topBar
                activeOrder
                tiles
                categories
                newsBanner
                LazyVGrid(columns: columns, spacing: 12) {
                    ForEach(state.cells) { cell in
                        CellView(cell: cell)
                            .onTapGesture {
                                if cell.image == nil { onPick("cell:\(cell.id)") } else { editing = cell }
                            }
                            .onLongPressGesture { editing = cell }
                    }
                }
                Button {
                    state.addCell()
                } label: {
                    Text("+  Добавить ячейку")
                        .font(.app(17, .bold))
                        .foregroundColor(Pal.brown)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 16)
                        .background(Pal.chip, in: RoundedRectangle(cornerRadius: 20))
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 40)
        }
        .background(Pal.bg.ignoresSafeArea())
        .sheet(item: $editing) { cell in
            CellEditor(cell: cell, onPick: onPick).environmentObject(state)
        }
    }

    // MARK: - Блоки

    private func roundIcon<C: View>(@ViewBuilder _ content: () -> C) -> some View {
        content()
            .font(.system(size: 18, weight: .semibold))
            .foregroundColor(Pal.brown)
            .frame(width: 44, height: 44)
            .background(Pal.chip, in: Circle())
    }

    private var topBar: some View {
        HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text("Ресторан").font(.app(14)).foregroundColor(Pal.soft)
                HStack(spacing: 4) {
                    Text(state.order.address).font(.app(17, .bold)).lineLimit(1)
                    Image(systemName: "chevron.right").font(.system(size: 14, weight: .bold))
                }
                .foregroundColor(Pal.brown)
            }
            Spacer(minLength: 8)
            roundIcon { Image(systemName: "magnifyingglass") }
            roundIcon { Image(systemName: "qrcode") }
            Text("♛ 0")
                .font(.app(20, .heavy))
                .foregroundColor(.white)
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(Pal.orange, in: Capsule())
            roundIcon { Text("🍔") }
        }
        .padding(.top, 8)
    }

    private var activeOrder: some View {
        let ready = state.order.status == .ready
        return Button(action: onOpenOrder) {
            HStack(spacing: 12) {
                ZStack {
                    Circle().fill(Pal.orange)
                    Text(ready ? "✓" : "🍲").font(.system(size: 22)).foregroundColor(.white)
                }
                .frame(width: 48, height: 48)
                VStack(alignment: .leading, spacing: 2) {
                    Text(ready ? "Заказ готов!" : "Готовим заказ")
                        .font(.app(20, .heavy)).foregroundColor(Pal.brown)
                    Text(state.order.noteTitle)
                        .font(.app(15)).foregroundColor(Pal.soft).lineLimit(1)
                }
                Spacer()
                StoredImage(name: state.order.image) { Text("🍔").font(.system(size: 28)) }
                    .frame(width: 56, height: 56)
            }
            .padding(14)
            .background(Pal.card, in: RoundedRectangle(cornerRadius: 24))
        }
        .buttonStyle(.plain)
    }

    private var tiles: some View {
        HStack(spacing: 12) {
            ForEach(["Тратить ♛ проще!", "Вкус выбираешь ты!", "Купоны до −40%"], id: \.self) { t in
                Text(t)
                    .font(.app(15, .heavy))
                    .foregroundColor(Pal.brown)
                    .padding(14)
                    .frame(maxWidth: .infinity, minHeight: 112, alignment: .topLeading)
                    .background(Pal.card, in: RoundedRectangle(cornerRadius: 24))
            }
        }
    }

    private var categories: some View {
        let items = ["🍔 Новинки", "🍟 Комбо", "🥫 Соусы", "🍔 Бургеры", "🍔 Вкусы", "+7"]
        return LazyVGrid(columns: [GridItem(.adaptive(minimum: 100), spacing: 8)], alignment: .leading, spacing: 8) {
            ForEach(Array(items.enumerated()), id: \.offset) { i, t in
                Text(t)
                    .font(.app(17, .bold))
                    .foregroundColor(Pal.brown)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 12)
                    .background(Pal.chip, in: Capsule())
                    .overlay(Capsule().stroke(i == 0 ? Pal.soft : Color.clear, lineWidth: 2))
            }
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Pal.card, in: RoundedRectangle(cornerRadius: 28))
    }

    private var newsBanner: some View {
        ZStack(alignment: .topLeading) {
            LinearGradient(colors: [Pal.orange, Pal.red], startPoint: .topLeading, endPoint: .bottomTrailing)
            Text("Новинки").font(.app(30, .heavy)).foregroundColor(.white).padding(20)
        }
        .frame(height: 170)
        .clipShape(RoundedRectangle(cornerRadius: 28))
    }
}

struct CellView: View {
    let cell: MenuCell

    var body: some View {
        VStack(spacing: 8) {
            StoredImage(name: cell.image) {
                VStack(spacing: 6) {
                    Text("+")
                        .font(.system(size: 32))
                        .foregroundColor(.white)
                        .frame(width: 56, height: 56)
                        .background(Pal.orange, in: Circle())
                    Text("Добавить фото").font(.app(13)).foregroundColor(Pal.soft)
                }
            }
            .frame(maxWidth: .infinity)
            .aspectRatio(1, contentMode: .fit)

            Text(cell.title.isEmpty ? "Название" : cell.title)
                .font(.app(18, .heavy))
                .foregroundColor(cell.title.isEmpty ? Pal.soft : Pal.brown)
                .lineLimit(2)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity, minHeight: 46)

            Text(cell.price.isEmpty ? "Цена" : cell.price)
                .font(.app(20, .heavy))
                .foregroundColor(cell.price.isEmpty ? Pal.soft : Pal.brown)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
                .background(Pal.card, in: RoundedRectangle(cornerRadius: 14))
        }
        .padding(12)
        .background(Pal.chip, in: RoundedRectangle(cornerRadius: 24))
        .contentShape(RoundedRectangle(cornerRadius: 24))
    }
}

struct CellEditor: View {
    @EnvironmentObject private var state: AppState
    @Environment(\.dismiss) private var dismiss
    let cell: MenuCell
    var onPick: (String) -> Void
    @State private var title: String
    @State private var price: String

    init(cell: MenuCell, onPick: @escaping (String) -> Void) {
        self.cell = cell
        self.onPick = onPick
        _title = State(initialValue: cell.title)
        _price = State(initialValue: cell.price)
    }

    private func current() -> MenuCell {
        var c = cell
        c.title = title
        c.price = price
        return c
    }

    var body: some View {
        NavigationStack {
            Form {
                TextField("Название", text: $title)
                TextField("Цена", text: $price)
                Section {
                    Button(cell.image == nil ? "Выбрать фото" : "Сменить фото") {
                        state.updateCell(current())
                        dismiss()
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { onPick("cell:\(cell.id)") }
                    }
                    if cell.image != nil {
                        Button("Убрать фото") {
                            var c = current()
                            c.image = nil
                            state.updateCell(c)
                            dismiss()
                        }
                    }
                    Button("Удалить ячейку", role: .destructive) {
                        state.removeCell(id: cell.id)
                        dismiss()
                    }
                }
            }
            .navigationTitle("Ячейка меню")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button("Отмена") { dismiss() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Готово") {
                        state.updateCell(current())
                        dismiss()
                    }
                }
            }
        }
    }
}
