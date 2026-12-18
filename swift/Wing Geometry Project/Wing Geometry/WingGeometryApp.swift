import SwiftUI
import WingGeomUI
import ParamToolsUI

@main
struct WingGeometryApp: App {
    #if os(macOS)
    // No empty window beside the documents restored from the last quit.
    @NSApplicationDelegateAdaptor private var launchDelegate: LaunchDelegate
    #endif

    init() {
        // Start with a new wing if no document was open at the last quit (instead of the Open panel).
        LaunchBehavior.openUntitledDocumentAtLaunch()
    }

    var body: some Scene {
        DocumentGroup(newDocument: { WingDocument() }) { file in
            WingGeomView(document: file.document,
                         documentName: file.fileURL?.deletingPathExtension().lastPathComponent)
        }
        .commands {
            WingCommands()          // File menu: Export to PNG / SVG / PDF; Mac: About menu item
        }

        #if os(macOS)
        Window("About Wing Geometry", id: AboutView.windowID) {
            AboutView(info: WingGeomInfo.about)
        }
        .windowResizability(.contentSize)
        #endif
    }
}
