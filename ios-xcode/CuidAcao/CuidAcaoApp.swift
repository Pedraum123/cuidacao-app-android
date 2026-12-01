import SwiftUI

@main
struct CuidAcaoApp: App {
    @StateObject private var store = CuidAcaoStore()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(store)
                .preferredColorScheme(store.preferredColorScheme)
        }
    }
}
