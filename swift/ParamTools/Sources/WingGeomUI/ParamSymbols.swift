import SwiftUI

/// Text versions of the symbol images (bw.gif, ARw.gif, ...) the Java app shows beside each
/// field: italic serif letters with a subscript. Edit this table to change the notation.
enum ParamSymbols {
    private static let table: [String: (symbol: String, sub: String)] = [
        "bw":         ("b", "w"),
        "ARw":        ("AR", "w"),
        "Sw":         ("S", "w"),
        "Crw":        ("c", "Rw"),
        "Ctw":        ("c", "Tw"),
        "taperw":     ("λ", "w"),
        "SweepLEw":   ("Λ", "LEw"),
        "Sweep1/4cw": ("Λ", "c\u{0304}/4w"),
        "SweepTEw":   ("Λ", "TEw"),
        "MACw":       ("c\u{0304}", "w"),
        "EtaMACw":    ("η", "c\u{0304}w"),
        "yMACw":      ("y", "c\u{0304}w"),
        "xMACw":      ("x", "c\u{0304}w"),
        "xMAC4w":     ("x", "c\u{0304}/4w"),
    ]

    private static let baseFont = Font.system(size: 15, design: .serif).italic()
    private static let subFont = Font.system(size: 11, design: .serif).italic()

    static func label(for label: String) -> Text {
        guard let entry = table[label] else { return Text(label).font(baseFont) }
        return Text(entry.symbol).font(baseFont)
            + Text(entry.sub).font(subFont).baselineOffset(-4)
    }
}
