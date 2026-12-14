import SwiftUI

/// Text versions of the symbol images (bw.gif, ARw.gif, ...) the Java app shows beside each
/// field: italic serif letters with a subscript. Edit this table to change the notation.
enum ParamSymbols {
    private static let table: [String: (symbol: String, sub: String, suffix: String)] = [
        "bw":         ("b", "w", ""),
        "ARw":        ("AR", "w", ""),
        "Sw":         ("S", "w", ""),
        "Crw":        ("c", "Rw", ""),
        "Ct":         ("c", "T", ""),
        "taperw":     ("λ", "w", ""),
        "SweepLE":    ("Λ", "LE", ""),
        "Sweep1/4c":  ("Λ", "c\u{0304}/4", ""),
        "SweepTE":    ("Λ", "TE", ""),
        "MACw":       ("c\u{0304}", "w", ""),
        "EtaMACw":    ("η", "c\u{0304}w", ""),
        "yMACw":      ("y", "c\u{0304}w", ""),
        "xMACw":      ("x", "c\u{0304}w", ""),
        "xMAC4w":     ("x", "c\u{0304}/4w", ""),

        "Wf":         ("W", "f", ""),
        "be/2":       ("b", "e", "/2"),
        "ARe":        ("AR", "e", ""),
        "Se":         ("S", "e", ""),
        "Cb":         ("c", "b", ""),
        "tapere":     ("λ", "e", ""),
        "MACe":       ("c\u{0304}", "e", ""),
        "EtaMACe":    ("η", "c\u{0304}e", ""),
        "yMACe":      ("y", "c\u{0304}e", ""),
        "xMACe":      ("x", "c\u{0304}e", ""),
        "xMAC4e":     ("x", "c\u{0304}/4e", ""),
        "xLEb":       ("x", "LEb", ""),
        "xTEb":       ("x", "TEb", ""),

        "bp":         ("b", "p", ""),
        "ARp":        ("AR", "p", ""),
        "Sp":         ("S", "p", ""),
        "Crp":        ("c", "Rp", ""),
        "taperp":     ("λ", "p", ""),
        "MACp":       ("c\u{0304}", "p", ""),
        "EtaMACp":    ("η", "c\u{0304}p", ""),
        "yMACp":      ("y", "c\u{0304}p", ""),
        "xMACp":      ("x", "c\u{0304}p", ""),
        "xMAC4p":     ("x", "c\u{0304}/4p", ""),
    ]

    private static let baseFont = Font.system(size: 15, design: .serif).italic()
    private static let subFont = Font.system(size: 11, design: .serif).italic()

    static func label(for label: String) -> Text {
        guard let entry = table[label] else { return Text(label).font(baseFont) }
        return Text(entry.symbol).font(baseFont)
            + Text(entry.sub).font(subFont).baselineOffset(-4)
            + Text(entry.suffix).font(Font.system(size: 15, design: .serif))
    }
}
