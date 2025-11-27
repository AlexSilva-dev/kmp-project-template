import UIKit
import SwiftUI
import ComposeApp

//struct ComposeView: UIViewControllerRepresentable {
//    func makeUIViewController(context: Context) -> UIViewController {
//        MainViewControllerKt.MainViewController()
//    }
//
//    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
//    }
//}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.keyboard) // Compose has own keyboard handler
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        // Pega o UIViewController da hierarquia do SwiftUI
        let controller = findViewController()

        // Chama a função principal do seu 'commonMain', envolvendo-a em um CompositionLocalProvider
        return MainViewControllerKt.MainViewController(
            uiViewController: controller
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}

    // Função auxiliar para encontrar o UIViewController atual
    private func findViewController() -> UIViewController {
        var window: UIWindow?
        if #available(iOS 15.0, *) {
            window = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .first?.windows
            .first(where: { $0.isKeyWindow })
        } else {
            window = UIApplication.shared.windows.first(where: { $0.isKeyWindow })
        }

        return window!.rootViewController!
    }
}

