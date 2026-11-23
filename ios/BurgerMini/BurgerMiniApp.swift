import SwiftUI

@main
struct BurgerMiniApp: App {
    @StateObject private var state = AppState()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(state)
                .preferredColorScheme(.light)
        }
    }
}
