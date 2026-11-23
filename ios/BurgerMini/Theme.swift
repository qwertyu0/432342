import SwiftUI

enum Pal {
    static let bg = Color(hex: 0xEFE5D2)
    static let trackBg = Color(hex: 0xE9DDC4)
    static let card = Color(hex: 0xF7EEE1)
    static let chip = Color(hex: 0xEBE0CB)
    static let brown = Color(hex: 0x5B2A17)
    static let soft = Color(hex: 0x9B7365)
    static let orange = Color(hex: 0xF58220)
    static let red = Color(hex: 0xD62300)
    static let line = Color(hex: 0xE2D6C2)
}

extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255)
    }
}

extension Font {
    /// Системный скруглённый шрифт (SF Rounded).
    static func app(_ size: CGFloat, _ weight: Font.Weight = .regular) -> Font {
        .system(size: size, weight: weight, design: .rounded)
    }
}

/// Показывает картинку из хранилища; если её нет — placeholder.
struct StoredImage<Placeholder: View>: View {
    @EnvironmentObject private var state: AppState
    let name: String?
    private let placeholder: Placeholder

    init(name: String?, @ViewBuilder placeholder: () -> Placeholder) {
        self.name = name
        self.placeholder = placeholder()
    }

    var body: some View {
        if let name = name, let img = state.image(named: name) {
            Image(uiImage: img).resizable().scaledToFit()
        } else {
            placeholder
        }
    }
}
