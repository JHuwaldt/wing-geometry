import SwiftUI
import WebKit

/// Where the per-parameter HTML help pages (bw.html, ARw.html, ...) are found.
///
/// Xcode can package the `help` folder in more than one way (as a real folder, or flattened into
/// the app's Resources when it sits inside a synchronized folder), so the lookup tries the
/// expected place first and then falls back to searching the whole bundle.
public enum HelpLibrary {
    public static var bundle: Bundle = .main
    public static var subdirectory: String? = "help"

    public static func url(for page: String) -> URL? {
        let name = (page as NSString).deletingPathExtension
        let ext = (page as NSString).pathExtension.isEmpty ? "html" : (page as NSString).pathExtension

        // 1. A folder named "help" in the app's resources.
        if let url = bundle.url(forResource: name, withExtension: ext, subdirectory: subdirectory) { return url }
        // 2. Flattened into the top of the resources.
        if let url = bundle.url(forResource: name, withExtension: ext) { return url }
        // 3. Anywhere inside the resources (ignoring upper/lower case).
        return search(for: "\(name).\(ext)")
    }

    private static func search(for fileName: String) -> URL? {
        guard let root = bundle.resourceURL,
              let walker = FileManager.default.enumerator(at: root, includingPropertiesForKeys: nil) else { return nil }
        for case let url as URL in walker
        where url.lastPathComponent.caseInsensitiveCompare(fileName) == .orderedSame {
            return url
        }
        return nil
    }

    /// Where the pages are being looked for and what is there; shown when a page can't be found.
    public static func describeBundle() -> String {
        var lines = ["Looked in: \(bundle.resourceURL?.path ?? bundle.bundlePath)"]
        if let root = bundle.resourceURL {
            let names = (try? FileManager.default.contentsOfDirectory(atPath: root.path)) ?? []
            lines.append("Top level of the app's resources (\(names.count) items):")
            lines.append(contentsOf: names.sorted().prefix(40).map { "  \($0)" })
            if names.count > 40 { lines.append("  ...") }
            if let sub = subdirectory {
                let inside = (try? FileManager.default.contentsOfDirectory(atPath: root.appendingPathComponent(sub).path)) ?? []
                lines.append(inside.isEmpty ? "No folder named \"\(sub)\" was found."
                                            : "Folder \"\(sub)\" holds \(inside.count) items.")
            }
        }
        return lines.joined(separator: "\n")
    }
}

struct HelpSheet: View {
    let title: String
    let page: String
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Text(title).font(.headline)
                Spacer()
                Button("Done") { dismiss() }
            }
            .padding()
            Divider()
            if let url = HelpLibrary.url(for: page) {
                HelpWebView(url: url)
            } else {
                ScrollView {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("The help page \(page) was not found in the app.")
                            .font(.headline)
                        Text(HelpLibrary.describeBundle())
                            .font(.system(.caption, design: .monospaced))
                            .textSelection(.enabled)
                    }
                    .padding()
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
        }
        .frame(minWidth: 480, minHeight: 400)
    }
}

/// Lets a help page load the images and style sheets next to it (or in sibling folders).
private func readAccessRoot(for url: URL) -> URL {
    HelpLibrary.bundle.resourceURL ?? url.deletingLastPathComponent()
}

#if os(macOS)
struct HelpWebView: NSViewRepresentable {
    let url: URL
    func makeNSView(context: Context) -> WKWebView {
        let view = WKWebView()
        view.loadFileURL(url, allowingReadAccessTo: readAccessRoot(for: url))
        return view
    }
    func updateNSView(_ view: WKWebView, context: Context) {}
}
#else
struct HelpWebView: UIViewRepresentable {
    let url: URL
    func makeUIView(context: Context) -> WKWebView {
        let view = WKWebView()
        view.loadFileURL(url, allowingReadAccessTo: readAccessRoot(for: url))
        return view
    }
    func updateUIView(_ view: WKWebView, context: Context) {}
}
#endif
