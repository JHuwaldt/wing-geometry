import XCTest
import ParamTools
@testable import WingGeom

final class WingMethodsTests: XCTestCase {

    private struct Planform {
        let db: ParamDatabase
        let b: Param, S: Param, AR: Param, Cr: Param, Ct: Param
    }

    /// b and AR are calculated; S, Cr and Ct are user inputs only (the other methods aren't ported yet).
    private func makePlanform() throws -> Planform {
        let db = ParamDatabase()
        let lengths: [Dimension] = [UnitLength.meters, UnitLength.feet]

        let b = Param(label: "b", unit: UnitLength.meters, availableUnits: lengths, methods: [
            WingMethods.bfn_S_AR("S", "AR"),
            WingMethods.bfn_AR_Cr_Ct("AR", "Cr", "Ct"),
            WingMethods.bfn_S_Cr_Ct("S", "Cr", "Ct"),
        ], in: db)
        b.verifier = WingMethods.bVerifier

        let S = Param(label: "S", unit: UnitArea.squareMeters,
                      availableUnits: [UnitArea.squareMeters, UnitArea.squareFeet], in: db)

        let AR = Param(label: "AR", unit: UnitRatio.unity, methods: [
            WingMethods.ARfn_b_S("b", "S"),
            WingMethods.ARfn_b_Cr_Ct("b", "Cr", "Ct"),
        ], in: db)
        AR.verifier = WingMethods.ARVerifier

        let Cr = Param(label: "Cr", unit: UnitLength.meters, availableUnits: lengths, in: db)
        let Ct = Param(label: "Ct", unit: UnitLength.meters, availableUnits: lengths, in: db)

        try db.linkAll()
        return Planform(db: db, b: b, S: S, AR: AR, Cr: Cr, Ct: Ct)
    }

    func testSpanFromAreaAndAspectRatio() throws {
        let w = try makePlanform()
        try w.S.enter(20)
        try w.AR.enter(5)
        XCTAssertEqual(try XCTUnwrap(w.b.value), 10, accuracy: 1e-9)      // sqrt(20·5)
    }

    func testAspectRatioFromSpanAndArea() throws {
        let w = try makePlanform()
        try w.b.enter(10)
        try w.S.enter(20)
        XCTAssertEqual(try XCTUnwrap(w.AR.value), 5, accuracy: 1e-9)      // 10²/20
    }

    func testAspectRatioFromSpanAndChords() throws {
        let w = try makePlanform()
        try w.b.enter(10)
        try w.Cr.enter(2)
        try w.Ct.enter(1)
        XCTAssertEqual(try XCTUnwrap(w.AR.value), 20.0 / 3.0, accuracy: 1e-9)   // 2·10/(2+1)
    }

    func testSpanFromAreaAndChords() throws {
        let w = try makePlanform()
        try w.S.enter(30)
        try w.Cr.enter(2)
        try w.Ct.enter(1)
        XCTAssertEqual(try XCTUnwrap(w.b.value), 20, accuracy: 1e-9)      // 2·30/(2+1)
    }

    func testSpanFromAspectRatioAndChords() throws {
        let w = try makePlanform()
        try w.AR.enter(6)
        try w.Cr.enter(2)
        try w.Ct.enter(1)
        XCTAssertEqual(try XCTUnwrap(w.b.value), 9, accuracy: 1e-9)       // 0.5·6·(2+1)
    }

    func testMixedUnitsDoNotMatter() throws {
        let w = try makePlanform()
        w.S.changeUnit(to: UnitArea.squareFeet)
        try w.S.enter(20 * 10.76391041671)          // 20 m² expressed in ft²
        try w.AR.enter(5)
        XCTAssertEqual(try XCTUnwrap(w.b.value), 10, accuracy: 1e-6)
    }

    func testSpanVerifierReplacesNonPositiveWithOneInTheEnteredUnit() throws {
        let w = try makePlanform()
        w.b.changeUnit(to: UnitLength.feet)

        let message = try w.b.enter(0)

        XCTAssertEqual(message, "Span must be a non-zero positive number!")
        XCTAssertEqual(try XCTUnwrap(w.b.value), 1, accuracy: 1e-12)
        XCTAssertTrue(w.b.unit == UnitLength.feet)
    }

    func testAspectRatioVerifierRejectsNegativeAndZero() throws {
        let w = try makePlanform()

        let message = try w.AR.enter(-2)
        XCTAssertEqual(message, "Aspect Ratio must be a non-zero positive number!")
        XCTAssertEqual(try XCTUnwrap(w.AR.value), 1, accuracy: 1e-12)

        XCTAssertEqual(try w.AR.enter(0), "Aspect Ratio must be a non-zero positive number!")
        XCTAssertEqual(try XCTUnwrap(w.AR.value), 1, accuracy: 1e-12)
    }

    func testAspectRatioFromSweepsAndTaper() throws {
        let db = ParamDatabase()
        let angles: [Dimension] = [UnitAngle.degrees, UnitAngle.radians]
        let LE = Param(label: "sweepLE", unit: UnitAngle.degrees, availableUnits: angles, in: db)
        let c4 = Param(label: "sweep4",  unit: UnitAngle.degrees, availableUnits: angles, in: db)
        let TE = Param(label: "sweepTE", unit: UnitAngle.degrees, availableUnits: angles, in: db)
        let taper = Param(label: "taper", unit: UnitRatio.unity, in: db)
        let AR = Param(label: "AR", unit: UnitRatio.unity, methods: [
            WingMethods.ARfn_sweepLE_sweep4_taper("sweepLE", "sweep4", "taper"),
            WingMethods.ARfn_sweepLE_sweepTE_taper("sweepLE", "sweepTE", "taper"),
        ], in: db)
        try db.linkAll()

        // AR = 6, taper = 0.5  =>  tan(sweepLE) = 1/18 with a straight quarter chord,
        // and tan(sweepTE) = -1/6.
        let toDegrees = 180 / Double.pi
        try LE.enter(atan(1.0 / 18) * toDegrees)
        try taper.enter(0.5)

        try TE.enter(atan(-1.0 / 6) * toDegrees)
        XCTAssertEqual(try XCTUnwrap(AR.value), 6, accuracy: 1e-9)        // trailing-edge form

        try TE.enter(nil)
        XCTAssertNil(AR.value)

        try c4.enter(0)
        XCTAssertEqual(try XCTUnwrap(AR.value), 6, accuracy: 1e-9)        // quarter-chord form
    }

    func testWiringALengthIntoAnAreaSlotFailsLoudlyAndRollsBack() throws {
        let db = ParamDatabase()
        let b = Param(label: "b", unit: UnitLength.meters, in: db)
        let wrongS = Param(label: "S", unit: UnitLength.meters, in: db)      // should be an area!
        _ = Param(label: "AR", unit: UnitRatio.unity,
                  methods: [WingMethods.ARfn_b_S("b", "S")], in: db)
        try db.linkAll()

        try b.enter(1)
        XCTAssertThrowsError(try wrongS.enter(2))
        XCTAssertNil(wrongS.value)
    }

    func testEtaMACVerifierComparesInRatioTermsEvenWhenShownAsPercent() {
        if case .valid = WingMethods.EtaMACVerifier(Quantity(value: 50, unit: UnitRatio.percent)) {
            // 50 % (= 0.5) is inside 1/3 ... 2/3.
        } else {
            XCTFail("50 % should be accepted")
        }

        if case .corrected(let q, _) = WingMethods.EtaMACVerifier(Quantity(value: 90, unit: UnitRatio.percent)) {
            XCTAssertEqual(q.value, 2.0 / 3.0, accuracy: 1e-12)
        } else {
            XCTFail("90 % should be clamped to 2/3")
        }
    }
}
