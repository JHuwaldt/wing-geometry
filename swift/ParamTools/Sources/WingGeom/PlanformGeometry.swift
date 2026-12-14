import Foundation
import CoreGraphics
import ParamTools

/// The wing outline drawn at the bottom of the window (Java: `TopViewPanel`), as plain geometry
/// with no drawing code, so it can be tested and reused for the screen, PNG and SVG output.
///
/// Coordinates are metres: x across the span (0 on the centreline), y aft from the apex.
/// y points DOWN on screen, like Java's.
public struct PlanformGeometry: Equatable {
    public var rootChord: Double
    public var tipChord: Double
    public var span: Double
    public var sweepLE: Double          // radians

    /// Which tab's wing to draw.
    public var view = WingView.full
    public var fuselageWidth = 0.0
    // Exposed wing and wing panel values; `nil` means "work it out from the full wing".
    public var exposedSemiSpan: Double?
    public var bodyChord: Double?
    public var panelSpan: Double?
    public var panelRootChord: Double?

    /// What the Java draws for any of the four parameters that isn't defined yet.
    public static let defaults = PlanformGeometry(rootChord: 1, tipChord: 1, span: 4, sweepLE: 0)

    public init(rootChord: Double, tipChord: Double, span: Double, sweepLE: Double) {
        self.rootChord = rootChord
        self.tipChord = tipChord
        self.span = span
        self.sweepLE = sweepLE
    }

    /// The labels of every parameter the drawing depends on.
    public static let inputLabels = ["bw", "Crw", "Ct", "SweepLE", "Wf", "be/2", "Cb", "bp", "Crp"]

    /// Reads the wing database. An undefined full wing value is estimated from the exposed wing
    /// if possible, and otherwise takes the default.
    public init(database db: ParamDatabase, view: WingView = .full) {
        func metres(_ label: String) -> Double? { (db[label]?.quantity).flatMap { try? $0.meters } }
        let d = PlanformGeometry.defaults
        let width = metres("Wf") ?? 0
        let body = metres("Cb")
        let semiSpan = metres("be/2")
        self.init(rootChord: metres("Crw") ?? body ?? d.rootChord,
                  tipChord: metres("Ct") ?? d.tipChord,
                  span: metres("bw") ?? semiSpan.map { 2 * $0 + width } ?? d.span,
                  sweepLE: (db["SweepLE"]?.quantity).flatMap { try? $0.radians } ?? d.sweepLE)
        self.view = view
        fuselageWidth = width
        exposedSemiSpan = semiSpan
        bodyChord = body
        panelSpan = metres("bp")
        panelRootChord = metres("Crp")
    }

    // MARK: Outline

    public var halfSpan: Double { span / 2 }
    private var tipLeadingEdgeY: Double { halfSpan * tan(sweepLE) }

    public var maxX: Double { halfSpan }
    public var minX: Double { -maxX }
    public var minY: Double { sweepLE < 0 ? tipLeadingEdgeY : 0 }

    /// The Java used the ROOT chord when working out where the tip trailing edge is
    /// (`xtLE + Cr`), so a wing whose tip chord is longer than its root chord could be drawn
    /// past the bottom of the panel. This uses the tip chord.
    public var maxY: Double { max(rootChord, tipLeadingEdgeY + tipChord) }
    public var height: Double { maxY - minY }

    /// One trapezoidal panel: root leading edge, tip leading edge, tip trailing edge, root
    /// trailing edge.
    private func trapezoid(rootX: Double, rootY: Double, tipX: Double,
                           rootChord: Double, tipChord: Double) -> [CGPoint] {
        let tipY = rootY + abs(tipX - rootX) * tan(sweepLE)
        return [CGPoint(x: rootX, y: rootY),
                CGPoint(x: tipX, y: tipY),
                CGPoint(x: tipX, y: tipY + tipChord),
                CGPoint(x: rootX, y: rootY + rootChord)]
    }

    /// Right-hand half of the full wing.
    public var rightHalf: [CGPoint] {
        trapezoid(rootX: 0, rootY: 0, tipX: halfSpan, rootChord: rootChord, tipChord: tipChord)
    }

    public var leftHalf: [CGPoint] { mirrored(rightHalf) }

    private func mirrored(_ points: [CGPoint]) -> [CGPoint] { points.map { CGPoint(x: -$0.x, y: $0.y) } }

    /// The parts that belong to the view, drawn with a thick solid line.
    public var outlines: [[CGPoint]] {
        switch view {
        case .full:
            return [rightHalf, leftHalf]
        case .exposed:
            let w2 = fuselageWidth / 2
            let be2 = exposedSemiSpan ?? halfSpan - w2
            let cb = bodyChord ?? rootChord - (rootChord - tipChord) * w2 / halfSpan
            let right = trapezoid(rootX: w2, rootY: w2 * tan(sweepLE), tipX: w2 + be2,
                                  rootChord: cb, tipChord: tipChord)
            return [right, mirrored(right)]
        case .panel:
            return [trapezoid(rootX: 0, rootY: 0, tipX: panelSpan ?? halfSpan,
                              rootChord: panelRootChord ?? rootChord, tipChord: tipChord)]
        }
    }

    /// The rest of the full wing, drawn with a thin dashed line.
    public var hiddenOutlines: [[CGPoint]] {
        switch view {
        case .full:    return []
        case .exposed: return [rightHalf, leftHalf]
        case .panel:   return [leftHalf]
        }
    }

    /// The sides of the fuselage (exposed wing view only).
    public var fuselageSides: [(from: CGPoint, to: CGPoint)] {
        let w2 = fuselageWidth / 2
        guard view == .exposed, w2 > 0 else { return [] }
        let top = minY - 0.15 * height, bottom = maxY + 0.15 * height
        return [w2, -w2].map { (CGPoint(x: $0, y: top), CGPoint(x: $0, y: bottom)) }
    }

    /// The dashed centreline of the plane of symmetry.
    public var symmetryLine: (from: CGPoint, to: CGPoint) {
        (CGPoint(x: 0, y: -0.25 * height), CGPoint(x: 0, y: 1.25 * height))
    }

    // MARK: Scale and placement

    /// Points (1/72 inch) per metre when drawn full size.
    public static let dotsPerMeter = 72.0 * 12.0 / 0.3048

    /// The tightest "nice" model scale, 1/d with d from 1, 2, 5, 10, 20, 50, ..., at which the
    /// whole wing fits in `size`. (The Java zoomed in and out step by step to get the same answer.)
    public func scaleDenominator(fitting size: CGSize) -> Int {
        var decade = 1
        for _ in 0..<15 {
            for m in [1, 2, 5] {
                let d = m * decade
                let s = Self.dotsPerMeter / Double(d)
                if span * s <= size.width && height * s <= size.height { return d }
            }
            decade *= 10
        }
        return decade
    }

    /// Where a model point lands in a view of `size`, with the wing centred.
    public func screenPoint(_ p: CGPoint, in size: CGSize, denominator: Int) -> CGPoint {
        let s = Self.dotsPerMeter / Double(denominator)
        return CGPoint(x: size.width / 2 + p.x * s,
                       y: size.height / 2 + (p.y - (minY + maxY) / 2) * s)
    }
}

/// Line styles, in screen points. These match what the Java actually draws (its constructor's
/// first dash value is overwritten by the auto-scaler before anything is painted).
public enum PlanformStyle {
    public static let outlineWidth = 0.0007 * PlanformGeometry.dotsPerMeter
    public static let centerLineWidth = 0.00035 * PlanformGeometry.dotsPerMeter
    public static let hiddenDash: [Double] = [0.0015, 0.0012].map { $0 * PlanformGeometry.dotsPerMeter }
    public static let centerLineDash: [Double] =
        [0.0038, 0.0032, 0.0068, 0.0032].map { $0 * PlanformGeometry.dotsPerMeter }
}
