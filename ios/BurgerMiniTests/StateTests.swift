import XCTest
import UIKit
@testable import BurgerMini

final class StateTests: XCTestCase {
    private var dir: URL!

    override func setUp() {
        dir = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
    }

    override func tearDown() {
        try? FileManager.default.removeItem(at: dir)
    }

    private func pngData() -> Data {
        let r = UIGraphicsImageRenderer(size: CGSize(width: 300, height: 200))
        return r.image { ctx in
            UIColor.orange.setFill()
            ctx.fill(CGRect(x: 0, y: 0, width: 300, height: 200))
        }.pngData()!
    }

    func testDefaults() {
        let s = AppState(directory: dir)
        XCTAssertEqual(s.cells.count, 6)
        XCTAssertTrue(s.cells.allSatisfy { $0.image == nil && $0.title.isEmpty })
        XCTAssertEqual(s.order.number, "A515")
        XCTAssertEqual(s.order.status, .cooking)
    }

    func testCellsAndOrderSurviveRestart() {
        let a = AppState(directory: dir)
        var c = a.cells[0]
        c.title = "Двойной"
        c.price = "299 ₽"
        a.updateCell(c)
        a.addCell()
        var o = a.order
        o.number = "Z42"
        o.status = .ready
        a.updateOrder(o)

        let b = AppState(directory: dir)
        XCTAssertEqual(b.cells.count, 7)
        XCTAssertEqual(b.cells[0].title, "Двойной")
        XCTAssertEqual(b.cells[0].price, "299 ₽")
        XCTAssertEqual(b.order.number, "Z42")
        XCTAssertEqual(b.order.status, .ready)
    }

    func testImageSurvivesRestartAndIsDeletedOnReplace() {
        let a = AppState(directory: dir)
        let n1 = a.importImage(pngData())!
        a.applyImage(target: "cell:1", name: n1)
        XCTAssertNotNil(AppState(directory: dir).image(named: n1))

        let n2 = a.importImage(pngData())!
        a.applyImage(target: "cell:1", name: n2)
        XCTAssertNil(AppState(directory: dir).image(named: n1))
        XCTAssertEqual(AppState(directory: dir).cells[0].image, n2)

        a.removeCell(id: "1")
        XCTAssertNil(AppState(directory: dir).image(named: n2))
    }

    func testCorruptedStateFallsBackToDefaults() throws {
        try FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        try Data("{not json".utf8).write(to: dir.appendingPathComponent("state.json"))
        let s = AppState(directory: dir)
        XCTAssertEqual(s.cells.count, 6)
    }
}
