import XCTest
import CoreGraphics
import ParamTools
@testable import WingGeom

final class PlanformGeometryTests: XCTestCase {

    func testExposedAndPanelViewsSplitTheWing() throws {
        let db = try WingDatabase.make()
        for (label, value) in [("bw", 10.0), ("Crw", 2.5), ("Ct", 1.0), ("Wf", 2.0)] {
            try db[label]!.enter(value)
        }
        let ft = 0.3048

        let exposed = PlanformGeometry(database: db, view: .exposed)
        XCTAssertEqual(exposed.hiddenOutlines, [exposed.rightHalf, exposed.leftHalf])
        XCTAssertEqual(exposed.fuselageSides.count, 2)
        XCTAssertEqual(exposed.outlines.count, 2)
        XCTAssertEqual(exposed.outlines[0][0].x, 1 * ft, accuracy: 1e-9)           // side of body
        XCTAssertEqual(exposed.outlines[0][1].x, 5 * ft, accuracy: 1e-9)           // tip
        XCTAssertEqual(exposed.outlines[0][3].y, 2.2 * ft, accuracy: 1e-9)         // chord Cb

        let panel = PlanformGeometry(database: db, view: .panel)
        XCTAssertEqual(panel.outlines, [panel.rightHalf])
        XCTAssertEqual(panel.hiddenOutlines, [panel.leftHalf])
        XCTAssertTrue(panel.fuselageSides.isEmpty)
    }

    func testAnExposedWingAloneGivesTheFullWingExtent() throws {
        let db = try WingDatabase.make()
        for (label, value) in [("Wf", 2.0), ("be/2", 4.0), ("Cb", 2.0)] { try db[label]!.enter(value) }
        let g = PlanformGeometry(database: db, view: .exposed)
        XCTAssertEqual(g.span, 10 * 0.3048, accuracy: 1e-9)
    }

    private let deg = Double.pi / 180

    private func exampleWing() throws -> ParamDatabase {
        let db = try WingDatabase.make()
        try db["bw"]!.enter(10)          // feet
        try db["Crw"]!.enter(2)
        try db["Ct"]!.enter(1)
        try db["SweepLE"]!.enter(30)    // degrees
        return db
    }

    func testUndefinedParametersUseTheJavaDefaults() throws {
        let g = PlanformGeometry(database: try WingDatabase.make())
        XCTAssertEqual(g, PlanformGeometry.defaults)
        XCTAssertEqual(g.span, 4)
        XCTAssertEqual(g.rootChord, 1)
    }

    func testGeometryFromTheExampleWing() throws {
        let g = PlanformGeometry(database: try exampleWing())

        XCTAssertEqual(g.span, 3.048, accuracy: 1e-9)
        XCTAssertEqual(g.rootChord, 0.6096, accuracy: 1e-9)
        XCTAssertEqual(g.tipChord, 0.3048, accuracy: 1e-9)
        XCTAssertEqual(g.sweepLE, 30 * deg, accuracy: 1e-12)

        let xt = 1.524 * tan(30 * deg)
        let expected = [CGPoint(x: 0, y: 0), CGPoint(x: 1.524, y: xt),
                        CGPoint(x: 1.524, y: xt + 0.3048), CGPoint(x: 0, y: 0.6096)]
        for (p, e) in zip(g.rightHalf, expected) {
            XCTAssertEqual(p.x, e.x, accuracy: 1e-9)
            XCTAssertEqual(p.y, e.y, accuracy: 1e-9)
        }
        for (r, l) in zip(g.rightHalf, g.leftHalf) {
            XCTAssertEqual(l.x, -r.x, accuracy: 1e-12)
            XCTAssertEqual(l.y, r.y, accuracy: 1e-12)
        }

        XCTAssertEqual(g.minY, 0)
        XCTAssertEqual(g.maxY, xt + 0.3048, accuracy: 1e-9)       // tip trailing edge is the aftmost point
        XCTAssertEqual(g.minX, -1.524, accuracy: 1e-9)
    }

    func testForwardSweptWingReachesAboveTheApex() {
        let g = PlanformGeometry(rootChord: 2, tipChord: 1, span: 8, sweepLE: -30 * deg)
        XCTAssertEqual(g.minY, 4 * tan(-30 * deg), accuracy: 1e-12)
        XCTAssertLessThan(g.minY, 0)
        XCTAssertEqual(g.maxY, 2, accuracy: 1e-12)                // root trailing edge is aftmost
    }

    func testTipLongerThanRootStillFitsInTheBounds() {
        // The Java sized the bounds with the root chord here and would clip this wing.
        let g = PlanformGeometry(rootChord: 1, tipChord: 3, span: 4, sweepLE: 0)
        XCTAssertEqual(g.maxY, 3, accuracy: 1e-12)
    }

    func testCenterLineExtendsPastTheWing() {
        let g = PlanformGeometry(rootChord: 1, tipChord: 1, span: 4, sweepLE: 0)
        XCTAssertEqual(g.symmetryLine.from.y, -0.25, accuracy: 1e-12)
        XCTAssertEqual(g.symmetryLine.to.y, 1.25, accuracy: 1e-12)
        XCTAssertEqual(g.symmetryLine.from.x, 0)
    }

    func testScaleDenominatorPicksTheTightestNiceScale() throws {
        let g = PlanformGeometry(database: try exampleWing())
        // 3.048 m across needs 1/13.5 or smaller on a 640-wide panel; the next "nice" scale is 1/20.
        XCTAssertEqual(g.scaleDenominator(fitting: CGSize(width: 640, height: 250)), 20)
        // A panel twice as big has room for 1/10.
        XCTAssertEqual(g.scaleDenominator(fitting: CGSize(width: 1280, height: 500)), 10)

        // Default wing: 4 m span on 640 pt needs 1/17.7 or smaller -> 1/20.
        XCTAssertEqual(PlanformGeometry.defaults.scaleDenominator(fitting: CGSize(width: 640, height: 250)), 20)
    }

    func testScaleIsHeightLimitedForALongNarrowWing() {
        let g = PlanformGeometry(rootChord: 1, tipChord: 3, span: 4, sweepLE: 0)
        // Height 3 m on 250 pt needs 1/34 or smaller -> 1/50 (the width alone would allow 1/20).
        XCTAssertEqual(g.scaleDenominator(fitting: CGSize(width: 640, height: 250)), 50)
    }

    func testTheWingIsCenteredInTheView() throws {
        let g = PlanformGeometry(database: try exampleWing())
        let size = CGSize(width: 640, height: 250)
        let d = g.scaleDenominator(fitting: size)

        let tipLE = g.screenPoint(g.rightHalf[1], in: size, denominator: d)
        let tipLEleft = g.screenPoint(g.leftHalf[1], in: size, denominator: d)
        XCTAssertEqual((tipLE.x + tipLEleft.x) / 2, 320, accuracy: 1e-9)       // centered left-right

        let top = g.screenPoint(CGPoint(x: 0, y: g.minY), in: size, denominator: d)
        let bottom = g.screenPoint(CGPoint(x: 0, y: g.maxY), in: size, denominator: d)
        XCTAssertEqual((top.y + bottom.y) / 2, 125, accuracy: 1e-9)            // centered top-bottom
        XCTAssertGreaterThanOrEqual(top.y, 0)
        XCTAssertLessThanOrEqual(bottom.y, 250)
    }

    func testLineStylesMatchTheJavaPointSizes() {
        XCTAssertEqual(PlanformStyle.outlineWidth, 1.984, accuracy: 0.001)
        XCTAssertEqual(PlanformStyle.centerLineWidth, 0.992, accuracy: 0.001)
        XCTAssertEqual(PlanformStyle.centerLineDash.count, 4)
    }
}
