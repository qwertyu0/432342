import Foundation
import UIKit

/// Ячейка вместо позиции меню: фото, название и цена задаются вручную.
struct MenuCell: Identifiable, Codable, Equatable {
    var id: String
    var title: String = ""
    var price: String = ""
    var image: String? = nil
}

enum OrderStatus: String, Codable {
    case cooking, ready
}

/// Всё, что показывает экран «Трекинг заказа». Любое поле можно править.
struct Order: Codable, Equatable {
    static let cookingTitle = "Как можно быстрее"
    static let cookingNote = "Выдадим на стойке на подносе"
    static let readyTitle = "Заказ готов"
    static let readyNote = "Заберите его на стойке выдачи"

    var status: OrderStatus = .cooking
    var number: String = "A515"
    var dateText: String = "20 ноября 17:38"
    var total: String = "349,99 ₽"
    var address: String = "Каширское шоссе 26, Москва"
    var distance: String = "53 м"
    var noteTitle: String = Order.cookingTitle
    var note: String = Order.cookingNote
    var image: String? = nil
}

private struct Snapshot: Codable {
    var cells: [MenuCell]
    var order: Order
}

/// Состояние приложения. Каждое изменение сразу пишется на диск (state.json + папка images).
final class AppState: ObservableObject {
    @Published private(set) var cells: [MenuCell]
    @Published private(set) var order: Order

    private let directory: URL
    private let cache = NSCache<NSString, UIImage>()

    static func defaultDirectory() -> URL {
        let base = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
        return base.appendingPathComponent("BurgerMini", isDirectory: true)
    }

    init(directory: URL = AppState.defaultDirectory()) {
        self.directory = directory
        try? FileManager.default.createDirectory(
            at: directory.appendingPathComponent("images", isDirectory: true),
            withIntermediateDirectories: true)
        let file = directory.appendingPathComponent("state.json")
        if let data = try? Data(contentsOf: file),
           let snap = try? JSONDecoder().decode(Snapshot.self, from: data) {
            cells = snap.cells
            order = snap.order
        } else {
            cells = (1...6).map { MenuCell(id: String($0)) }
            order = Order()
        }
    }

    // MARK: - Сохранение

    private var imagesDir: URL { directory.appendingPathComponent("images", isDirectory: true) }

    private func save() {
        let snap = Snapshot(cells: cells, order: order)
        if let data = try? JSONEncoder().encode(snap) {
            try? data.write(to: directory.appendingPathComponent("state.json"), options: .atomic)
        }
    }

    // MARK: - Ячейки

    func updateCell(_ cell: MenuCell) {
        guard let i = cells.firstIndex(where: { $0.id == cell.id }) else { return }
        if cells[i].image != cell.image { deleteImage(cells[i].image) }
        cells[i] = cell
        save()
    }

    func addCell() {
        let next = (cells.compactMap { Int($0.id) }.max() ?? 0) + 1
        cells.append(MenuCell(id: String(next)))
        save()
    }

    func removeCell(id: String) {
        guard let i = cells.firstIndex(where: { $0.id == id }) else { return }
        deleteImage(cells[i].image)
        cells.remove(at: i)
        save()
    }

    // MARK: - Заказ

    func updateOrder(_ new: Order) {
        if order.image != new.image { deleteImage(order.image) }
        order = new
        save()
    }

    /// target: "cell:<id>" или "order"
    func applyImage(target: String, name: String) {
        if target == "order" {
            var o = order
            o.image = name
            updateOrder(o)
        } else if target.hasPrefix("cell:") {
            let id = String(target.dropFirst("cell:".count))
            if var c = cells.first(where: { $0.id == id }) {
                c.image = name
                updateCell(c)
            } else {
                deleteImage(name)
            }
        }
    }

    // MARK: - Картинки

    /// Копирует выбранную картинку в память приложения (с уменьшением), возвращает имя файла.
    func importImage(_ data: Data) -> String? {
        guard let img = UIImage(data: data), img.size.width > 0, img.size.height > 0 else { return nil }
        let maxSide: CGFloat = 1600
        let scale = min(1, maxSide / max(img.size.width, img.size.height))
        let size = CGSize(width: img.size.width * scale, height: img.size.height * scale)
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        let resized = UIGraphicsImageRenderer(size: size, format: format).image { _ in
            img.draw(in: CGRect(origin: .zero, size: size))
        }
        guard let png = resized.pngData() else { return nil }
        let name = UUID().uuidString + ".png"
        do {
            try png.write(to: imagesDir.appendingPathComponent(name), options: .atomic)
            return name
        } catch {
            return nil
        }
    }

    func image(named name: String) -> UIImage? {
        if let hit = cache.object(forKey: name as NSString) { return hit }
        guard let img = UIImage(contentsOfFile: imagesDir.appendingPathComponent(name).path) else { return nil }
        cache.setObject(img, forKey: name as NSString)
        return img
    }

    private func deleteImage(_ name: String?) {
        guard let name = name else { return }
        cache.removeObject(forKey: name as NSString)
        try? FileManager.default.removeItem(at: imagesDir.appendingPathComponent(name))
    }
}
