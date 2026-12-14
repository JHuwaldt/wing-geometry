import SwiftUI
import Combine
import ParamTools
import WingGeom

/// The wing planform drawn to scale at the bottom of the window (Java: `TopViewPanel`).
struct PlanformView: View {
    let database: ParamDatabase
    let view: WingView
    /// Bumped whenever a parameter the drawing depends on changes, to redraw it.
    @State private var revision = 0

    private var changes: AnyPublisher<Void, Never> {
        Publishers.MergeMany(PlanformGeometry.inputLabels.compactMap { database[$0]?.objectWillChange })
            .receive(on: DispatchQueue.main)      // after the change, not before
            .eraseToAnyPublisher()
    }

    var body: some View {
        let _ = revision
        let geometry = PlanformGeometry(database: database, view: view)
        Canvas { context, size in
            Self.draw(geometry, into: &context, size: size)
        }
        .background(Color.white)
        .onReceive(changes) { revision &+= 1 }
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
        let thin = CGFloat(PlanformStyle.centerLineWidth)
        let hidden = StrokeStyle(lineWidth: thin, lineCap: .butt, lineJoin: .miter,
                                 dash: PlanformStyle.hiddenDash.map { CGFloat($0) })
        for points in g.hiddenOutlines { context.stroke(polygon(points), with: ink, style: hidden) }
        for side in g.fuselageSides {
            var line = Path()
            line.move(to: place(side.from))
            line.addLine(to: place(side.to))
            context.stroke(line, with: ink, style: StrokeStyle(lineWidth: thin))
        }
        for points in g.outlines { context.stroke(polygon(points), with: ink, style: outline) }

        var centerLine = Path()
        centerLine.move(to: place(g.symmetryLine.from))
        centerLine.addLine(to: place(g.symmetryLine.to))
        context.stroke(centerLine, with: ink,
                       style: StrokeStyle(lineWidth: CGFloat(PlanformStyle.centerLineWidth),
                                          lineCap: .round, lineJoin: .bevel, miterLimit: 1,
                                          dash: PlanformStyle.centerLineDash.map { CGFloat($0) },
                                          dashPhase: 0))

        let font = Font.system(size: CGFloat(PlanformLabels.fontSize))
        context.draw(Text(g.view.planformName).font(font).foregroundColor(.black),
                     at: CGPoint(x: size.width / 2, y: size.height - 5), anchor: .bottom)
        context.draw(Text(PlanformLabels.scale(denominator)).font(font).foregroundColor(.black),
                     at: CGPoint(x: size.width - CGFloat(PlanformLabels.scaleTrailingInset), y: 20),
                     anchor: .topTrailing)
    }
}

extension PlanformView {
    /// The drawing for one wing document.
    init(document: WingDocument, view: WingView = .full) {
        self.init(database: document.database, view: view)
    }
}
