import Foundation
import CoreGraphics

/// The text and text placement shared by every way of drawing the planform (screen, PNG, PDF, SVG).
public enum PlanformLabels {
    public static func scale(_ denominator: Int) -> String {      // Java: topViewScale
        "Scale = 1/\(denominator.formatted())"
    }

    public static let fontSize = 12.0
    /// Distance from the bottom edge to the view name's baseline (approximately; text is centered).
    public static let nameBaselineInset = 8.0
    /// Distance from the right edge to the end of the scale text.
    public static let scaleTrailingInset = 20.0
    /// Baseline of the scale text, measured from the top edge.
    public static let scaleBaselineY = 29.5
}

/// Writes the planform drawing as an SVG document (Java used JFreeSVG for this).
/// Uses the same geometry, scale, placement and line styles as the on-screen drawing.
public enum PlanformSVG {

    public static func make(_ g: PlanformGeometry, size: CGSize) -> String {
        let denominator = g.scaleDenominator(fitting: size)
        func place(_ p: CGPoint) -> CGPoint { g.screenPoint(p, in: size, denominator: denominator) }
        func points(_ list: [CGPoint]) -> String {
            list.map { p -> String in
                let q = place(p)
                return "\(num(q.x)),\(num(q.y))"
            }.joined(separator: " ")
        }

        let ink = "#000000"
        let w = num(size.width), h = num(size.height)
        let outline = "fill=\"none\" stroke=\"\(ink)\" stroke-width=\"\(num(PlanformStyle.outlineWidth))\" stroke-linejoin=\"miter\""
        let from = place(g.symmetryLine.from), to = place(g.symmetryLine.to)
        let dash = PlanformStyle.centerLineDash.map { num($0) }.joined(separator: " ")
        let font = "font-family=\"Helvetica, Arial, sans-serif\" font-size=\"\(num(PlanformLabels.fontSize))\" fill=\"\(ink)\""

        var svg = ""
        svg += "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
        svg += "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"\(w)\" height=\"\(h)\" viewBox=\"0 0 \(w) \(h)\">\n"
        svg += "  <rect width=\"\(w)\" height=\"\(h)\" fill=\"#ffffff\"/>\n"
        let thin = "stroke=\"\(ink)\" stroke-width=\"\(num(PlanformStyle.centerLineWidth))\""
        let hiddenDash = PlanformStyle.hiddenDash.map { num($0) }.joined(separator: " ")
        for list in g.hiddenOutlines {
            svg += "  <polygon points=\"\(points(list))\" fill=\"none\" \(thin) stroke-dasharray=\"\(hiddenDash)\"/>\n"
        }
        for side in g.fuselageSides {
            let a = place(side.from), b = place(side.to)
            svg += "  <line x1=\"\(num(a.x))\" y1=\"\(num(a.y))\" x2=\"\(num(b.x))\" y2=\"\(num(b.y))\" \(thin)/>\n"
        }
        for list in g.outlines {
            svg += "  <polygon points=\"\(points(list))\" \(outline)/>\n"
        }
        svg += "  <line x1=\"\(num(from.x))\" y1=\"\(num(from.y))\" x2=\"\(num(to.x))\" y2=\"\(num(to.y))\" "
        svg += "stroke=\"\(ink)\" stroke-width=\"\(num(PlanformStyle.centerLineWidth))\" "
        svg += "stroke-linecap=\"round\" stroke-linejoin=\"bevel\" stroke-dasharray=\"\(dash)\"/>\n"
        svg += "  <text x=\"\(num(size.width / 2))\" y=\"\(num(size.height - PlanformLabels.nameBaselineInset))\" "
        svg += "text-anchor=\"middle\" \(font)>\(escape(g.view.planformName))</text>\n"
        svg += "  <text x=\"\(num(size.width - PlanformLabels.scaleTrailingInset))\" y=\"\(num(PlanformLabels.scaleBaselineY))\" "
        svg += "text-anchor=\"end\" \(font)>\(escape(PlanformLabels.scale(denominator)))</text>\n"
        svg += "</svg>\n"
        return svg
    }

    /// Three decimals is plenty for a drawing measured in points.
    static func num(_ x: Double) -> String { String(format: "%.3f", x) }
    static func num(_ x: CGFloat) -> String { num(Double(x)) }

    private static func escape(_ s: String) -> String {
        s.replacingOccurrences(of: "&", with: "&amp;")
         .replacingOccurrences(of: "<", with: "&lt;")
         .replacingOccurrences(of: ">", with: "&gt;")
    }
}
