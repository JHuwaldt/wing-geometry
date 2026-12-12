import SwiftUI
import ParamTools
import WingGeom

/// The wing planform drawn to scale at the bottom of the window (Java: `TopViewPanel`).
struct PlanformView: View {
    // Observed so the drawing refreshes whenever one of the four parameters it depends on changes.
    @ObservedObject var rootChord: Param
    @ObservedObject var tipChord: Param
    @ObservedObject var span: Param
    @ObservedObject var sweepLE: Param
    let database: ParamDatabase

    var body: some View {
        let geometry = PlanformGeometry(database: database)
        Canvas { context, size in
            Self.draw(geometry, into: &context, size: size)
        }
        .background(Color.white)
    }

    static func draw(_ g: PlanformGeometry, into context: inout GraphicsContext, size: CGSize) {
        let denominator = g.scaleDenominator(fitting: size)
        func place(_ p: CGPoint) -> CGPoint { g.screenPoint(p, in: size, denominator: denominator) }
        func polygon(_ points: [CGPoint]) -> Path {
            var path = Path()
            if let first = points.first {
                path.move(to: place(first))
                for p in points.dropFirst() { path.addLine(to: place(p)) }
                path.closeSubpath()
            }
            return path
        }

        let ink = GraphicsContext.Shading.color(.black)

        let outline = StrokeStyle(lineWidth: CGFloat(PlanformStyle.outlineWidth), lineCap: .square, lineJoin: .miter)
        context.stroke(polygon(g.rightHalf), with: ink, style: outline)
        context.stroke(polygon(g.leftHalf), with: ink, style: outline)

        var centerLine = Path()
        centerLine.move(to: place(g.symmetryLine.from))
        centerLine.addLine(to: place(g.symmetryLine.to))
        context.stroke(centerLine, with: ink,
                       style: StrokeStyle(lineWidth: CGFloat(PlanformStyle.centerLineWidth),
                                          lineCap: .round, lineJoin: .bevel, miterLimit: 1,
                                          dash: PlanformStyle.centerLineDash.map { CGFloat($0) },
                                          dashPhase: 0))

        let font = Font.system(size: CGFloat(PlanformLabels.fontSize))
        context.draw(Text(PlanformLabels.viewName).font(font).foregroundColor(.black),
                     at: CGPoint(x: size.width / 2, y: size.height - 5), anchor: .bottom)
        context.draw(Text(PlanformLabels.scale(denominator)).font(font).foregroundColor(.black),
                     at: CGPoint(x: size.width - CGFloat(PlanformLabels.scaleTrailingInset), y: 20),
                     anchor: .topTrailing)
    }
}

extension PlanformView {
    /// The drawing for one wing document.
    init(document: WingDocument) {
        let db = document.database
        self.init(rootChord: db["Crw"]!, tipChord: db["Ctw"]!, span: db["bw"]!, sweepLE: db["SweepLEw"]!,
                  database: db)
    }
}
