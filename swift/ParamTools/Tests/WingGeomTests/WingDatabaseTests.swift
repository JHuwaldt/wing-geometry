import XCTest
import ParamTools
@testable import WingGeom

/// Checks that `WingDatabase.make()` matches the Java `initParams()`.
final class WingDatabaseTests: XCTestCase {

    func testParametersAndTheirOrderMatchTheJavaApp() throws {
        let db = try WingDatabase.make()
        XCTAssertEqual(db.labels, WingDatabase.labels)
        XCTAssertEqual(db.count, 37)
        XCTAssertEqual(Set(WingView.allCases.flatMap { $0.labels }), Set(db.labels), "every one is on a tab")
    }

    func testMethodCountsMatchTheJavaApp() throws {
        let expected: [String: Int] = [
            "bw": 6, "ARw": 5, "Sw": 3, "Crw": 6, "Ct": 4, "taperw": 6, "MACw": 2,
            "EtaMACw": 3, "yMACw": 3, "xMACw": 3, "xMAC4w": 2,
            "SweepLE": 7, "Sweep1/4c": 2, "SweepTE": 2,
            "Wf": 2, "be/2": 5, "ARe": 4, "Se": 2, "Cb": 6, "tapere": 5, "MACe": 1,
            "EtaMACe": 2, "yMACe": 2, "xMACe": 2, "xMAC4e": 1, "xLEb": 2, "xTEb": 1,
        ]
        let db = try WingDatabase.make()
        for p in db {
            XCTAssertEqual(p.methods.count, expected[p.label] ?? 1, p.label)     // panel values: 1
        }
    }

    func testDefaultUnitsAndUnitMenus() throws {
        let db = try WingDatabase.make()

        let bw = try XCTUnwrap(db["bw"])
        XCTAssertTrue(bw.unit == UnitLength.feet)
        XCTAssertEqual(bw.availableUnits.count, 4)               // ft, in, m, cm

        let sw = try XCTUnwrap(db["Sw"])
        XCTAssertTrue(sw.unit == UnitArea.squareFeet)
        XCTAssertEqual(sw.availableUnits.count, 4)               // ft², in², m², cm²

        let le = try XCTUnwrap(db["SweepLE"])
        XCTAssertTrue(le.unit == UnitAngle.degrees)
        XCTAssertEqual(le.availableUnits.count, 2)               // degrees, radians

        for label in ["ARw", "taperw", "EtaMACw"] {
            XCTAssertEqual(db[label]?.availableUnits.count, 1, "\(label) has a single fixed unit")
        }
    }

    func testMetadata() throws {
        let db = try WingDatabase.make()
        XCTAssertEqual(db["bw"]?.summary, "Wing span from tip-to-tip.")
        XCTAssertEqual(db["bw"]?.helpPage, "bw.html")
        XCTAssertEqual(db["MACw"]?.helpPage, "Cbarw.html")          // MACw uses the Cbarw help page
        XCTAssertEqual(db["Sweep1/4c"]?.symbolName, "sweep4")
    }

    func testWhichParametersHaveVerifiers() throws {
        let guarded: Set<String> = [
            "bw", "ARw", "Sw", "Crw", "Ct", "taperw", "MACw", "EtaMACw", "yMACw",
            "Wf", "be/2", "ARe", "Se", "Cb", "tapere", "MACe", "EtaMACe", "yMACe",
            "bp", "ARp", "Sp", "Crp", "taperp", "MACp", "EtaMACp", "yMACp",
        ]
        let db = try WingDatabase.make()
        for p in db {
            XCTAssertEqual(p.verifier != nil, guarded.contains(p.label), p.label)
        }
    }
}
