import XCTest
import ParamTools
@testable import WingGeom

/// Tests the real wing database (`WingDatabase.make()`): all 34 methods wired as in the Java app.
/// Default units are feet / square feet / degrees, so the plain numbers below are in those units.
///
/// The reference wing: bw = 10, Crw = 2, Ctw = 1  =>  taperw = 1/2, Sw = 15, ARw = 20/3,
/// MACw = 14/9, EtaMACw = 4/9, yMACw = 20/9; with SweepLEw = 30°, (1-taper)/(1+taper)/AR = 1/20.
final class WingNetworkTests: XCTestCase {

    private struct Wing {
        let db: ParamDatabase
        subscript(_ label: String) -> Param { db[label]! }
    }

    private func makeWing() throws -> Wing {
        let db = try WingDatabase.make()
        return Wing(db: db)
    }

    private let deg = Double.pi / 180
    private func val(_ p: Param, file: StaticString = #filePath, line: UInt = #line) throws -> Double {
        try XCTUnwrap(p.value, "\(p.label) should be defined", file: file, line: line)
    }

    // MARK: Network behavior

    func testWholePlanformFromSpanChordsAndTaper() throws {
        let w = try makeWing()
        try w["bw"].enter(10)
        try w["Crw"].enter(2)
        try w["Ctw"].enter(1)
        try w["taperw"].enter(0.5)

        XCTAssertEqual(try val(w["Sw"]), 15, accuracy: 1e-9)
        XCTAssertEqual(try val(w["ARw"]), 20.0 / 3.0, accuracy: 1e-9)
        XCTAssertEqual(try val(w["MACw"]), 14.0 / 9.0, accuracy: 1e-9)
        XCTAssertEqual(try val(w["EtaMACw"]), 4.0 / 9.0, accuracy: 1e-9)

        // A leading-edge sweep then fixes the other two sweeps.
        try w["SweepLEw"].enter(30)
        let tanLE = tan(30 * deg)
        XCTAssertEqual(try val(w["Sweep1/4cw"]), atan(tanLE - 0.05) / deg, accuracy: 1e-9)
        XCTAssertEqual(try val(w["SweepTEw"]), atan(tanLE - 0.20) / deg, accuracy: 1e-9)
    }

    func testSameWingFromAreaSpanAndTaper() throws {
        let w = try makeWing()
        try w["Sw"].enter(15)
        try w["bw"].enter(10)
        try w["taperw"].enter(0.5)

        XCTAssertEqual(try val(w["Crw"]), 2, accuracy: 1e-9)
        XCTAssertEqual(try val(w["Ctw"]), 1, accuracy: 1e-9)
        XCTAssertEqual(try val(w["ARw"]), 20.0 / 3.0, accuracy: 1e-9)
        XCTAssertEqual(try val(w["MACw"]), 14.0 / 9.0, accuracy: 1e-9)
    }

    func testSweepChainFromQuarterChordSweep() throws {
        let w = try makeWing()
        try w["bw"].enter(10)
        try w["Crw"].enter(2)
        try w["Ctw"].enter(1)
        try w["taperw"].enter(0.5)

        try w["Sweep1/4cw"].enter(20)

        let le = atan(tan(20 * deg) + 0.05)
        XCTAssertEqual(try val(w["SweepLEw"]), le / deg, accuracy: 1e-9)
        XCTAssertEqual(try val(w["SweepTEw"]), atan(tan(le) - 0.20) / deg, accuracy: 1e-9)
    }

    func testLeadingEdgeSweepFromMACPositionWithMixedUnits() throws {
        let w = try makeWing()
        w["xMACw"].changeUnit(to: UnitLength.meters)
        try w["yMACw"].enter(20.0 / 9.0)                                    // feet
        try w["xMACw"].enter((20.0 / 9.0) * tan(30 * deg) * 0.3048)         // metres

        XCTAssertEqual(try val(w["SweepLEw"]), 30, accuracy: 1e-6)
    }

    func testRemovingTheSpanUndefinesWhatDependsOnIt() throws {
        let w = try makeWing()
        try w["bw"].enter(10)
        try w["Crw"].enter(2)
        try w["Ctw"].enter(1)
        try w["taperw"].enter(0.5)
        XCTAssertNotNil(w["Sw"].value)
        XCTAssertNotNil(w["yMACw"].value)

        try w["bw"].enter(nil)

        XCTAssertNil(w["Sw"].value)
        XCTAssertNil(w["ARw"].value)
        XCTAssertNil(w["yMACw"].value)
        XCTAssertEqual(try val(w["MACw"]), 14.0 / 9.0, accuracy: 1e-9, "MACw needs only Crw and taperw")
    }

    func testClearAllThenReuse() throws {
        let w = try makeWing()
        try w["bw"].enter(10)
        try w["Crw"].enter(2)
        try w["Ctw"].enter(1)
        try w["taperw"].enter(0.5)

        try w.db.clearAll()
        for p in w.db { XCTAssertNil(p.value, p.label) }
        XCTAssertFalse(w["bw"].isManuallyInput)

        try w["Sw"].enter(15)
        try w["bw"].enter(10)
        try w["taperw"].enter(0.5)
        XCTAssertEqual(try val(w["Crw"]), 2, accuracy: 1e-9)
    }

    // MARK: Taper and MAC chains

    func testTaperFromTheTwoChords() throws {
        let w = try makeWing()
        try w["Crw"].enter(2)
        try w["Ctw"].enter(1)

        XCTAssertEqual(try val(w["taperw"]), 0.5, accuracy: 1e-12)
        XCTAssertEqual(try val(w["EtaMACw"]), 4.0 / 9.0, accuracy: 1e-9)
    }

    func testTaperFromAspectRatioAndTwoSweeps() throws {
        let w = try makeWing()
        let tanLE = tan(30 * deg)
        try w["ARw"].enter(20.0 / 3.0)
        try w["SweepLEw"].enter(30)
        try w["Sweep1/4cw"].enter(atan(tanLE - 0.05) / deg)

        XCTAssertEqual(try val(w["taperw"]), 0.5, accuracy: 1e-9)
        XCTAssertEqual(try val(w["EtaMACw"]), 4.0 / 9.0, accuracy: 1e-9)
        XCTAssertEqual(try val(w["SweepTEw"]), atan(tanLE - 0.20) / deg, accuracy: 1e-9)
    }

    func testImpossibleMeanChordLeavesTaperUndefinedInsteadOfFailing() throws {
        let w = try makeWing()
        try w["Crw"].enter(2)
        XCTAssertNoThrow(try w["MACw"].enter(1))      // shorter than 2/3 of the root chord: impossible
        XCTAssertNil(w["taperw"].value)
    }

    func testMACPositionChainFromSpanTaperAndSweep() throws {
        let w = try makeWing()
        try w["bw"].enter(10)
        try w["taperw"].enter(0.5)
        try w["SweepLEw"].enter(30)
        try w["Crw"].enter(2)

        let yMAC = 20.0 / 9.0
        let xMAC = yMAC * tan(30 * deg)
        XCTAssertEqual(try val(w["yMACw"]), yMAC, accuracy: 1e-9)
        XCTAssertEqual(try val(w["xMACw"]), xMAC, accuracy: 1e-9)
        XCTAssertEqual(try val(w["xMAC4w"]), xMAC + 14.0 / 36.0, accuracy: 1e-9)
    }

    func testMACPositionsFromQuarterMACLocation() throws {
        let w = try makeWing()
        try w["xMAC4w"].enter(3)
        try w["Crw"].enter(2)
        try w["taperw"].enter(0.5)
        try w["SweepLEw"].enter(30)

        let xMAC = 3 - 14.0 / 36.0
        XCTAssertEqual(try val(w["xMACw"]), xMAC, accuracy: 1e-9)
        XCTAssertEqual(try val(w["yMACw"]), xMAC / tan(30 * deg), accuracy: 1e-9)
    }

    // MARK: Verifiers

    func testEtaMACVerifierClampsToOneThirdAndTwoThirds() throws {
        let w = try makeWing()

        XCTAssertEqual(try w["EtaMACw"].enter(0.2),
                       "Spanwise Location of the MAC must be greater than 1/3.")
        XCTAssertEqual(try val(w["EtaMACw"]), 1.0 / 3.0, accuracy: 1e-12)

        XCTAssertEqual(try w["EtaMACw"].enter(0.9),
                       "Spanwise Location of the MAC must be less than 2/3.")
        XCTAssertEqual(try val(w["EtaMACw"]), 2.0 / 3.0, accuracy: 1e-12)

        XCTAssertNil(try w["EtaMACw"].enter(0.5))
        XCTAssertEqual(try val(w["EtaMACw"]), 0.5, accuracy: 1e-12)
    }

    func testAreaChordAndSpanVerifiers() throws {
        let w = try makeWing()

        XCTAssertEqual(try w["Sw"].enter(0), "Area must be a non-zero positive number!")
        XCTAssertEqual(try val(w["Sw"]), 1, accuracy: 1e-12)

        XCTAssertEqual(try w["Crw"].enter(-3), "Chord length's can't be negative!")
        XCTAssertEqual(try val(w["Crw"]), 1, accuracy: 1e-12)

        XCTAssertNil(try w["Ctw"].enter(0), "a zero tip chord is allowed (pointed tip)")
        XCTAssertEqual(try val(w["Ctw"]), 0, accuracy: 1e-12)
    }

    func testTaperAndYMACVerifiers() throws {
        let w = try makeWing()

        XCTAssertEqual(try w["taperw"].enter(-0.5), "Taper ratio must be a positive number!")
        XCTAssertEqual(try val(w["taperw"]), 0, accuracy: 1e-12)           // corrected to 0, not 1

        XCTAssertEqual(try w["yMACw"].enter(0), "Spanwise Location of the MAC must be greater than zero!")
        XCTAssertEqual(try val(w["yMACw"]), 1, accuracy: 1e-12)

        XCTAssertNil(try w["taperw"].enter(0), "zero taper (a delta wing) is allowed")
    }
}
