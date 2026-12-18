import SwiftUI
import UniformTypeIdentifiers
import ParamTools
import ParamToolsUI
import WingGeom

/// The wing window: header, a tab of parameter fields in three columns for each type of wing,
/// and the planform drawing.
public struct WingGeomView: View {
    @ObservedObject var document: WingDocument
    @Environment(\.undoManager) private var undoManager
    @Environment(\.colorScheme) private var colorScheme
    @State private var tab = WingView.full
    @State private var alert: AlertInfo?
    @State private var exportFile = ExportFile()
    @State private var exportType = UTType.png
    @State private var isExporting = false
    #if os(iOS)
    @State private var showAbout = false
    #endif

    /// `documentName` (the file's name without extension) is used as the default name for exports.
    private let documentName: String?

    public init(document: WingDocument, documentName: String? = nil) {
        self.document = document
        self.documentName = documentName
    }

    #if os(iOS)
    @Environment(\.horizontalSizeClass) private var sizeClass
    @Environment(\.verticalSizeClass) private var heightClass
    private var columnCount: Int { sizeClass == .compact ? 1 : 3 }
    /// True on an iPhone (either way up), where the header is cut to one line.
    private var isSmallScreen: Bool { sizeClass == .compact || heightClass == .compact }
    #else
    private var columnCount: Int { 3 }
    private var isSmallScreen: Bool { false }
    #endif

    public var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 0) {
                    header
                    Divider()
                    Picker("Wing type", selection: $tab) {
                        ForEach(WingView.allCases, id: \.self) { view in
                            Text(view.tabTitle).tag(view)
                        }
                    }
                    .pickerStyle(.segmented)
                    .labelsHidden()
                    .fixedSize()
                    .padding(.top, 10)
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8, alignment: .top),
                                             count: columnCount),
                              alignment: .leading, spacing: 10) {
                        ForEach(tab.labels, id: \.self) { label in
                            if let param = document.database[label] {
                                ParamRowView(param: param, document: document, report: report)
                            }
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.vertical, 10)
                    .id(tab)          // fresh fields for each tab
                }
            }
            .background(panelColor)
            Divider()
            PlanformView(document: document, view: tab)
                .frame(height: 250)
        }
        .environment(\.paramSymbols, WingSymbols.table)
        .toolbar {
            #if os(iOS)
            ToolbarItem {
                Button { showAbout = true } label: { Label("About", systemImage: "info.circle") }
            }
            #endif
            ToolbarItem {
                Menu {
                    ForEach(ExportFormat.allCases, id: \.self) { format in
                        Button(format.menuTitle) { export(format) }
                    }
                } label: {
                    Label("Export", systemImage: "square.and.arrow.up")
                }
                .help("Saves the wing planform drawing as an image file.")
            }
        }
        #if os(iOS)
        .sheet(isPresented: $showAbout) { AboutView(info: WingGeomInfo.about) }
        #endif
        .focusedSceneValue(\.wingExport, WingExportActions(export: { export($0) }))
        .fileExporter(isPresented: $isExporting, document: exportFile, contentType: exportType,
                      defaultFilename: "\(documentName ?? "Untitled")") { result in
            if case .failure(let error) = result { report("Export Error", error.localizedDescription) }
        }
        #if os(macOS)
        .frame(minWidth: 640, idealWidth: 640, minHeight: 560, idealHeight: 780)
        #endif
        .alert(alert?.title ?? "", isPresented: Binding(get: { alert != nil }, set: { if !$0 { alert = nil } }),
               presenting: alert) { _ in
            Button("OK", role: .cancel) {}
        } message: { info in
            Text(info.message)
        }
    }

    /// Light grey behind the fields (the drawing area below stays white), as in the Java window.
    private var panelColor: Color {
        colorScheme == .dark ? Color(white: 0.17) : Color(white: 0.925)
    }

    /// On a small screen the author and date are left to the About screen, to make room for
    /// more parameters.
    private var header: some View {
        HStack(alignment: isSmallScreen ? .firstTextBaseline : .top) {
            if isSmallScreen {
                Text(WingGeomInfo.name).font(.headline)
                Text("Version \(WingGeomInfo.version)")
            } else {
                VStack(alignment: .leading, spacing: 5) {
                    Text(WingGeomInfo.name).font(.headline)
                    Text("Version \(WingGeomInfo.version)")
                }
                VStack(alignment: .leading, spacing: 5) {
                    Text("Written by: \(WingGeomInfo.author)")
                    Text(WingGeomInfo.modDate)
                }
                .padding(.leading, 40)
            }
            Spacer()
            Button("Clear All") { clearAll() }
                .help("Resets all the parameters in this window.")
        }
        .font(.callout)
        .padding(.horizontal, 20)
        .padding(.vertical, isSmallScreen ? 6 : 10)
    }

    private func export(_ format: ExportFormat) {
        guard let data = PlanformExporter.data(for: format, document: document, view: tab) else {
            report("Export Error", "The drawing could not be created.")
            return
        }
        exportFile = ExportFile(data: data)
        exportType = format.contentType
        isExporting = true
    }

    private func clearAll() {
        do {
            try document.clearAll(undoManager: undoManager)
        } catch {
            report("Update Error", error.localizedDescription)
        }
    }

    private func report(_ title: String, _ message: String) {
        alert = AlertInfo(title: title, message: message)
    }
}

struct AlertInfo: Identifiable {
    let id = UUID()
    let title: String
    let message: String
}
