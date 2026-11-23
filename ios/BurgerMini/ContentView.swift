import SwiftUI
import PhotosUI

struct ContentView: View {
    @EnvironmentObject private var state: AppState
    @State private var showOrder = false
    @State private var pickTarget: String?
    @State private var showPicker = false
    @State private var item: PhotosPickerItem?

    var body: some View {
        NavigationStack {
            HomeView(onOpenOrder: { showOrder = true }, onPick: pick)
                .toolbar(.hidden, for: .navigationBar)
                .navigationDestination(isPresented: $showOrder) {
                    TrackingView(onPick: pick)
                        .toolbar(.hidden, for: .navigationBar)
                }
        }
        .photosPicker(isPresented: $showPicker, selection: $item, matching: .images)
        .onChange(of: item) { newItem in
            guard let newItem = newItem, let target = pickTarget else { return }
            Task {
                if let data = try? await newItem.loadTransferable(type: Data.self),
                   let name = state.importImage(data) {
                    await MainActor.run { state.applyImage(target: target, name: name) }
                }
                await MainActor.run {
                    item = nil
                    pickTarget = nil
                }
            }
        }
    }

    private func pick(_ target: String) {
        pickTarget = target
        showPicker = true
    }
}
