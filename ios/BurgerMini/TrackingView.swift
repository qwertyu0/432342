import SwiftUI

struct TrackingView: View {
    @EnvironmentObject private var state: AppState
    @Environment(\.dismiss) private var dismiss
    var onPick: (String) -> Void

    @State private var showEdit = false
    @State private var info: Info?

    private struct Info: Identifiable {
        let id: String
        let title: String
        let message: String
    }

    var body: some View {
        let o = state.order
        let ready = o.status == .ready

        ScrollView {
            VStack(spacing: 0) {
                topBar
                Text(ready ? "Заказ готов!" : "Готовим")
                    .font(.app(40, .heavy))
                    .foregroundColor(Pal.brown)
                    .padding(.vertical, 18)
                StepBar(current: ready ? 3 : 1)
                Spacer().frame(height: 20)
                promo
                Spacer().frame(height: 20)
                orderCard(o)
                Spacer().frame(height: 16)
                HStack(spacing: 12) {
                    actionButton("Посмотреть чек") {
                        info = Info(id: "receipt", title: "Чек",
                                    message: "Заказ \(o.number)\n\(o.dateText)\n\nИтого: \(o.total)\n\(o.address)")
                    }
                    actionButton("Связаться с нами") {
                        info = Info(id: "contact", title: "Связаться с нами",
                                    message: "В демо-макете эта кнопка ничего не делает.")
                    }
                }
                Text("Демо-макет · это не настоящий заказ")
                    .font(.app(12))
                    .foregroundColor(Pal.soft)
                    .padding(.vertical, 20)
            }
            .padding(.horizontal, 16)
        }
        .background(Pal.trackBg.ignoresSafeArea())
        .sheet(isPresented: $showEdit) {
            OrderEditor(order: state.order, onPick: onPick).environmentObject(state)
        }
        .alert(item: $info) { i in
            Alert(title: Text(i.title), message: Text(i.message), dismissButton: .default(Text("Закрыть")))
        }
    }

    private var topBar: some View {
        ZStack {
            Text("Трекинг заказа").font(.app(20, .medium)).foregroundColor(Pal.brown)
            HStack {
                Button { dismiss() } label: {
                    Image(systemName: "arrow.left").font(.system(size: 20, weight: .medium))
                        .foregroundColor(Pal.brown).frame(width: 44, height: 44)
                }
                Spacer()
                Button { showEdit = true } label: {
                    Image(systemName: "pencil").font(.system(size: 20, weight: .medium))
                        .foregroundColor(Pal.brown).frame(width: 44, height: 44)
                }
            }
        }
        .frame(height: 56)
    }

    private var promo: some View {
        VStack(alignment: .leading) {
            Text("Рискнешь сыграть?\nПризы ждут")
                .font(.app(24, .heavy)).foregroundColor(.white)
            Spacer()
            Button {
                info = Info(id: "game", title: "Играть", message: "В демо-макете игра не реализована.")
            } label: {
                Text("Играть").font(.app(20, .heavy)).foregroundColor(Pal.brown)
                    .padding(.horizontal, 28).padding(.vertical, 12)
                    .background(Color.white, in: RoundedRectangle(cornerRadius: 16))
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, minHeight: 150, alignment: .leading)
        .background(Pal.red, in: RoundedRectangle(cornerRadius: 28))
    }

    private func orderCard(_ o: Order) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 0) {
                    Text(o.number).font(.app(44, .heavy)).foregroundColor(Pal.brown)
                    Text(o.dateText).font(.app(20)).foregroundColor(Pal.soft)
                }
                Spacer()
                HStack(spacing: 2) {
                    Text(o.total).font(.app(22, .heavy))
                    Image(systemName: "chevron.right").font(.system(size: 16, weight: .semibold))
                }
                .foregroundColor(Pal.soft)
                .padding(.top, 6)
            }
            StoredImage(name: o.image) { Text("🍔").font(.system(size: 40)) }
                .frame(width: 72, height: 72)
                .padding(.vertical, 16)
            Divider().background(Pal.line)
            Text("В ресторане").font(.app(26, .heavy)).foregroundColor(Pal.brown).padding(.top, 18)
            HStack {
                Text(o.address).font(.app(18)).foregroundColor(Pal.soft).lineLimit(2)
                Spacer(minLength: 12)
                Text("\(o.distance)   ⤴ Маршрут")
                    .font(.app(18, .medium)).foregroundColor(Pal.brown)
                    .padding(.horizontal, 16).padding(.vertical, 12)
                    .background(Pal.chip, in: Capsule())
            }
            .padding(.top, 6)
            Divider().background(Pal.line).padding(.vertical, 18)
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(o.noteTitle).font(.app(26, .heavy)).foregroundColor(Pal.brown)
                    Text(o.note).font(.app(18)).foregroundColor(Pal.soft)
                }
                Spacer()
                Text("🍔").font(.system(size: 26))
                    .frame(width: 56, height: 56)
                    .background(Pal.chip, in: Circle())
            }
        }
        .padding(24)
        .background(Pal.card, in: RoundedRectangle(cornerRadius: 32))
    }

    private func actionButton(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title).font(.app(18, .medium)).foregroundColor(Pal.brown)
                .frame(maxWidth: .infinity).padding(.vertical, 18)
                .background(Pal.card, in: RoundedRectangle(cornerRadius: 20))
        }
    }
}

struct StepBar: View {
    let current: Int
    private let glyphs = ["🧾", "🍲", "🍔", "✓"]

    var body: some View {
        HStack(spacing: 0) {
            ForEach(0..<4, id: \.self) { i in
                ZStack {
                    Rectangle().fill(i < current ? Pal.orange : Color.clear)
                    if i == current {
                        Circle().fill(Pal.orange).frame(width: 60, height: 60)
                        Text(glyphs[i]).font(.system(size: 26)).foregroundColor(.white)
                    } else {
                        Text(glyphs[i]).font(.system(size: 20))
                            .foregroundColor(i < current ? Color.white : Pal.soft)
                    }
                }
                .frame(maxWidth: .infinity)
            }
        }
        .frame(width: 330, height: 60)
        .background(Pal.chip)
        .clipShape(Capsule())
    }
}

struct OrderEditor: View {
    @EnvironmentObject private var state: AppState
    @Environment(\.dismiss) private var dismiss
    let order: Order
    var onPick: (String) -> Void

    @State private var status: OrderStatus
    @State private var number: String
    @State private var date: String
    @State private var total: String
    @State private var address: String
    @State private var distance: String
    @State private var noteTitle: String
    @State private var note: String

    init(order: Order, onPick: @escaping (String) -> Void) {
        self.order = order
        self.onPick = onPick
        _status = State(initialValue: order.status)
        _number = State(initialValue: order.number)
        _date = State(initialValue: order.dateText)
        _total = State(initialValue: order.total)
        _address = State(initialValue: order.address)
        _distance = State(initialValue: order.distance)
        _noteTitle = State(initialValue: order.noteTitle)
        _note = State(initialValue: order.note)
    }

    private func current() -> Order {
        var o = order
        o.status = status
        o.number = number
        o.dateText = date
        o.total = total
        o.address = address
        o.distance = distance
        o.noteTitle = noteTitle
        o.note = note
        return o
    }

    var body: some View {
        NavigationStack {
            Form {
                Picker("Статус", selection: $status) {
                    Text("Готовим").tag(OrderStatus.cooking)
                    Text("Готов").tag(OrderStatus.ready)
                }
                .pickerStyle(.segmented)
                .onChange(of: status) { newValue in
                    if newValue == .ready, noteTitle == Order.cookingTitle, note == Order.cookingNote {
                        noteTitle = Order.readyTitle
                        note = Order.readyNote
                    } else if newValue == .cooking, noteTitle == Order.readyTitle, note == Order.readyNote {
                        noteTitle = Order.cookingTitle
                        note = Order.cookingNote
                    }
                }
                Section("Заказ") {
                    TextField("Номер заказа", text: $number)
                    TextField("Дата и время", text: $date)
                    TextField("Сумма", text: $total)
                    TextField("Адрес ресторана", text: $address)
                    TextField("Расстояние", text: $distance)
                }
                Section("Подробности") {
                    TextField("Заголовок", text: $noteTitle)
                    TextField("Текст", text: $note)
                }
                Section {
                    Button(order.image == nil ? "Выбрать фото блюда" : "Сменить фото блюда") {
                        state.updateOrder(current())
                        dismiss()
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { onPick("order") }
                    }
                    if order.image != nil {
                        Button("Убрать фото") {
                            var o = current()
                            o.image = nil
                            state.updateOrder(o)
                            dismiss()
                        }
                    }
                }
            }
            .navigationTitle("Редактировать заказ")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button("Отмена") { dismiss() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Сохранить") {
                        state.updateOrder(current())
                        dismiss()
                    }
                }
            }
        }
    }
}
