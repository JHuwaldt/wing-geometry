import SwiftUI
import ParamToolsUI
import UniformTypeIdentifiers
import ImageIO
import WingGeom

/// The formats the planform drawing can be exported in.
public enum ExportFormat: CaseIterable {
    case png, svg, pdf

    public var contentType: UTType {
        switch self {
        case .png: return .png
        case .svg: return .svg
        case .pdf: return .pdf
        }
    }
    public var menuTitle: String {
        switch self {
        case .png: return "Export to PNG…"
        case .svg: return "Export to SVG…"
        case .pdf: return "Export to PDF…"
        }
    }
}

/// Makes the export files. PNG and PDF are rendered from the same SwiftUI drawing as the screen
/// (the PDF is vector, so it stays sharp when enlarged); SVG is written directly from the geometry.
@MainActor
public enum PlanformExporter {
    /// The Java exported at the size of the window's drawing panel (640 x 250 by default).
    /// A fixed size keeps exports the same however big the window is.
    public static let size = CGSize(width: 640, height: 250)
    /// PNG pixels per point: 2 gives 1280 x 500 pixels.
    public static let pngScale: CGFloat = 2

    public static func data(for format: ExportFormat, document: WingDocument,
                            view: WingView = .full) -> Data? {
        switch format {
        case .svg:
            return Data(PlanformSVG.make(PlanformGeometry(database: document.database, view: view), size: size).utf8)
        case .png:
            return pngData(PlanformView(document: document, view: view))
        case .pdf:
            return pdfData(PlanformView(document: document, view: view))
        }
    }

    static func pngData<V: View>(_ drawing: V) -> Data? {
        let renderer = ImageRenderer(content: drawing.frame(width: size.width, height: size.height))
        renderer.scale = pngScale
        guard let image = renderer.cgImage else { return nil }
        let data = NSMutableData()
        guard let destination = CGImageDestinationCreateWithData(data as CFMutableData,
                                                                 UTType.png.identifier as CFString, 1, nil)
        else { return nil }
        CGImageDestinationAddImage(destination, image, nil)
        guard CGImageDestinationFinalize(destination) else { return nil }
        return data as Data
    }

    static func pdfData<V: View>(_ drawing: V) -> Data? {
        let renderer = ImageRenderer(content: drawing.frame(width: size.width, height: size.height))
        let data = NSMutableData()
        guard let consumer = CGDataConsumer(data: data as CFMutableData) else { return nil }
        var succeeded = false
        renderer.render { renderSize, renderInContext in
            var box = CGRect(origin: .zero, size: renderSize)
            guard let pdf = CGContext(consumer: consumer, mediaBox: &box, nil) else { return }
            pdf.beginPDFPage(nil)
            renderInContext(pdf)
            pdf.endPDFPage()
            pdf.closePDF()
            succeeded = true
        }
        return succeeded ? data as Data : nil
    }
}

/// What the file-save sheet writes out.
struct ExportFile: FileDocument {
    static var readableContentTypes: [UTType] { [.png, .svg, .pdf] }
    static var writableContentTypes: [UTType] { [.png, .svg, .pdf] }

    var data: Data

    init(data: Data = Data()) {
        self.data = data
    }

    init(configuration: ReadConfiguration) throws {
        data = configuration.file.regularFileContents ?? Data()
    }

    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: data)
    }
}

// MARK: - File-menu commands (Mac menu bar; iPad menu bar)

/// What the File menu items call; supplied by the front window.
public struct WingExportActions {
    let export: (ExportFormat) -> Void
}

private struct WingExportKey: FocusedValueKey {
    typealias Value = WingExportActions
}

extension FocusedValues {
    var wingExport: WingExportActions? {
        get { self[WingExportKey.self] }
        set { self[WingExportKey.self] = newValue }
    }
}

/// Adds "Export to PNG… / SVG… / PDF…" to the File menu and (on the Mac) replaces the standard
/// About item with our About window. Attach with `.commands { WingCommands() }`.
public struct WingCommands: Commands {
    @FocusedValue(\.wingExport) private var actions
    #if os(macOS)
    @Environment(\.openWindow) private var openWindow
    #endif

    public init() {}

    public var body: some Commands {
        CommandGroup(after: .importExport) {
            ForEach(ExportFormat.allCases, id: \.self) { format in
                Button(format.menuTitle) { actions?.export(format) }
                    .disabled(actions == nil)
            }
        }
        #if os(macOS)
        CommandGroup(replacing: .appInfo) {
            Button("About \(WingGeomInfo.name)") { openWindow(id: AboutView.windowID) }
        }
        #endif
    }
}
