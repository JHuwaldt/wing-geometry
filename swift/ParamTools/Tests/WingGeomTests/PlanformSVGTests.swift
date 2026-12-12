import XCTest
import CoreGraphics
import ParamTools
@testable import WingGeom

final class PlanformSVGTests: XCTestCase {

    private let size = CGSize(width: 640, height: 250)

    private func exampleGeometry() throws -> PlanformGeometry {
        let db = try WingDatabase.make()
        try db["bw"]!.enter(10)
        try db["Crw"]!.enter(2)
        try db["Ctw"]!.enter(1)
        try db["SweepLEw"]!.enter(30)
        return PlanformGeometry(database: db)
    }

    func testIsWellFormedXML() throws {
        let svg = PlanformSVG.make(try exampleGeometry(), size: size)
        let parser = XMLParser(data: Data(svg.utf8))
        XCTAssertTrue(parser.parse(), parser.parserError?.localizedDescription ?? "")
    }

    func testHasTheDrawingElements() throws {
        let svg = PlanformSVG.make(try exampleGeometry(), size: size)

        XCTAssertTrue(svg.contains("width=\"640.000\" height=\"250.000\""))
        XCTAssertEqual(svg.components(separatedBy: "<polygon").count - 1, 2)      // right and left halves
        XCTAssertEqual(svg.components(separatedBy: "<line").count - 1, 1)         // the centre line
        XCTAssertTrue(svg.contains("stroke-dasharray="))
        XCTAssertTrue(svg.contains(">Wing Planform</text>"))
        XCTAssertTrue(svg.contains(">Scale = 1/20</text>"))                       // same scale as the screen

        let outlineWidth = String(format: "%.3f", PlanformStyle.outlineWidth)
        XCTAssertTrue(svg.contains("stroke-width=\"\(outlineWidth)\""))
    }

    func testPolygonsUseTheSameScreenPointsAsTheOnScreenDrawing() throws {
        let g = try exampleGeometry()
        let svg = PlanformSVG.make(g, size: size)
        let d = g.scaleDenominator(fitting: size)

        func points(_ list: [CGPoint]) -> String {
            list.map { p -> String in
                let q = g.screenPoint(p, in: size, denominator: d)
                return String(format: "%.3f,%.3f", q.x, q.y)
            }.joined(separator: " ")
        }
        XCTAssertTrue(svg.contains("points=\"\(points(g.rightHalf))\""))
        XCTAssertTrue(svg.contains("points=\"\(points(g.leftHalf))\""))
    }

    func testDefaultWingStillMakesAValidDrawing() {
        let svg = PlanformSVG.make(PlanformGeometry.defaults, size: size)
        XCTAssertTrue(XMLParser(data: Data(svg.utf8)).parse())
        XCTAssertTrue(svg.contains(">Scale = 1/20</text>"))
    }
}
