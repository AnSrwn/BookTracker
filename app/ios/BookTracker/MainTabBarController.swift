import Shared
import UIKit

/// Built with the iOS 26 SDK or newer, the tab bar gets Liquid Glass on iOS 26+ and stays classic
/// on iOS 17–25.
final class MainTabBarController: UITabBarController {
    private var tabRequests: Subscription?

    override func viewDidLoad() {
        super.viewDidLoad()
        // Same order as AppTab in Kotlin, which names a tab by its position
        viewControllers = [
            tab(IosApp.shared.bookshelfViewController(), title: String(localized: "tab.bookshelf"), symbol: "books.vertical"),
            tab(IosApp.shared.addBookViewController(), title: String(localized: "tab.addBook"), symbol: "plus.circle"),
            tab(IosApp.shared.accountViewController(), title: String(localized: "tab.account"), symbol: "person.crop.circle"),
        ]
        tabRequests = IosApp.shared.observeTabRequests { [weak self] index in
            self?.selectedIndex = index.intValue
        }
    }

    deinit {
        tabRequests?.cancel()
    }

    private func tab(_ controller: UIViewController, title: String, symbol: String) -> UIViewController {
        controller.tabBarItem = UITabBarItem(title: title, image: UIImage(systemName: symbol), selectedImage: nil)
        return controller
    }
}
