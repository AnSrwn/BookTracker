import Shared
import UIKit

final class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?
    private var sessionSubscription: Subscription?

    func scene(
        _ scene: UIScene,
        willConnectTo session: UISceneSession,
        options connectionOptions: UIScene.ConnectionOptions
    ) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let window = UIWindow(windowScene: windowScene)
        // Plain background until the stored session is read, so the welcome screen does not flash
        let placeholder = UIViewController()
        placeholder.view.backgroundColor = .systemBackground
        window.rootViewController = placeholder
        window.makeKeyAndVisible()
        self.window = window
        sessionSubscription = IosApp.shared.observeSignedIn { [weak self] signedIn in
            self?.showRoot(signedIn: signedIn.boolValue)
        }
    }

    func sceneDidDisconnect(_ scene: UIScene) {
        sessionSubscription?.cancel()
        sessionSubscription = nil
    }

    func sceneWillEnterForeground(_ scene: UIScene) {
        IosApp.shared.onForeground()
    }

    // A new tab bar per sign-in, so no screen or state of the last user stays
    private func showRoot(signedIn: Bool) {
        guard let window else { return }
        window.rootViewController = signedIn ? MainTabBarController() : IosApp.shared.welcomeViewController()
        UIView.transition(with: window, duration: 0.3, options: .transitionCrossDissolve, animations: nil)
    }
}
