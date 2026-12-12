import SwiftUI
#if canImport(AppKit)
import AppKit
#endif
#if canImport(UIKit)
import UIKit
#endif

/// Loads an image file bundled with this package (not from an asset catalog).
enum PackageImage {
    static func load(_ name: String, ext: String) -> Image? {
        let bundle = Bundle.module
        guard let url = bundle.url(forResource: name, withExtension: ext)
                ?? bundle.url(forResource: name, withExtension: ext, subdirectory: "Resources") else { return nil }
        #if os(macOS)
        guard let image = NSImage(contentsOf: url) else { return nil }
        return Image(nsImage: image)
        #else
        guard let image = UIImage(contentsOfFile: url.path) else { return nil }
        return Image(uiImage: image)
        #endif
    }
}

/// The About window: splash picture, version, author and license (Java: AboutBoxText.html).
public struct AboutView: View {
    /// Identifier of the Mac About window scene (see AppTemplate/WingGeometryApp.swift).
    public static let windowID = "about"

    private static let homepage = URL(string: "http://thehuwaldtfamily.org/java/Applications/WingGeom/WingGeometry.html")!
    private static let gplPage = URL(string: "http://www.gnu.org/copyleft/gpl.html")!
    private static let email = URL(string: "mailto:jhuwaldt@mac.com")!

    public init() {}

    public var body: some View {
        ScrollView {
            VStack(spacing: 10) {
                if let splash = PackageImage.load("Splash", ext: "png") {
                    splash
                        .resizable()
                        .scaledToFit()
                        .frame(maxWidth: 300)
                        .accessibilityLabel("Wing Geometry")
                }
                Text("\(WingGeomInfo.name) \(WingGeomInfo.version)")
                    .font(.title2.bold())
                Text(WingGeomInfo.modDate)
                    .foregroundStyle(.secondary)

                Text("Program for calculating trapezoidal wing geometry")
                    .font(.headline)
                    .multilineTextAlignment(.center)
                    .padding(.top, 6)
                Link("http://thehuwaldtfamily.org/java", destination: Self.homepage)

                VStack(spacing: 2) {
                    Text("Author:").bold()
                    Text(WingGeomInfo.author)
                    Link("jhuwaldt@mac.com", destination: Self.email)
                }
                .padding(.top, 6)

                VStack(spacing: 10) {
                    Text("""
                    Wing Geometry is free software; you can redistribute it and/or modify it under \
                    the terms of the GNU General Public License as published by the Free Software \
                    Foundation; either version 2 of the License, or (at your option) any later version.
                    """)
                    Text("""
                    This program is distributed in the hope that it will be useful, but WITHOUT ANY \
                    WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A \
                    PARTICULAR PURPOSE. See the GNU General Public License for more details.
                    """)
                    Text("""
                    You should have received a copy of the GNU General Public License along with this \
                    program; if not, write to the Free Software Foundation, Inc., 59 Temple Place, \
                    Suite 330, Boston, MA 02111-1307 USA. Or visit the Free Software Foundation's web site:
                    """)
                    Link("http://www.gnu.org/copyleft/gpl.html", destination: Self.gplPage)
                }
                .font(.callout)
                .multilineTextAlignment(.center)
                .padding(.top, 6)

                VStack(spacing: 2) {
                    Text("The source code for Wing Geometry is available at:")
                    Link("http://thehuwaldtfamily.org/java", destination: Self.homepage)
                }
                .font(.callout)
                .padding(.top, 6)
            }
            .padding(20)
            .frame(maxWidth: .infinity)
        }
        #if os(macOS)
        .frame(width: 460, height: 640)
        #endif
    }
}
