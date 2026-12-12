import SwiftUI
import WingGeomUI

@main
struct WingGeometryApp: App {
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
            AboutView()
        }
        .windowResizability(.contentSize)
        #endif
    }
}
