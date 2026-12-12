import Foundation

/// What the app does when it starts.
public enum LaunchBehavior {

    /// The setting macOS's document system reads at launch. When true (the default for document
    /// apps), it shows an Open panel if no document is being restored; when false it opens a new
    /// untitled document instead, which is what the Java version did. Documents that were open
    /// at the last quit are still restored and no extra new document appears.
    static let showOpenPanelKey = "NSShowAppCentricOpenPanelInsteadOfUntitledFile"

    /// Call once as the app starts (from the App's `init()`).
    /// On iPhone and iPad this does nothing: those systems always start at the document browser.
    public static func openUntitledDocumentAtLaunch() {
        #if os(macOS)
        UserDefaults.standard.set(false, forKey: showOpenPanelKey)
        #endif
    }
}
