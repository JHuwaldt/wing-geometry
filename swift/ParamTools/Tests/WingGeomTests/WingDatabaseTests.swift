import XCTest
import ParamTools
@testable import WingGeom

/// Checks that `WingDatabase.make()` matches the Java `initParams()`.
final class WingDatabaseTests: XCTestCase {

    func testParametersAndTheirOrderMatchTheJavaApp() throws {
        let db = try WingDatabase.make()
        XCTAssertEqual(db.labels, WingDatabase.labels)
        XCTAssertEqual(db.count, 14)
    }

    /// The Java adds each of the 34 method classes to exactly one parameter.
    func testEveryPortedMethodIsWiredExactlyOnce() throws {
        let expected: [String: Int] = [
            "bw": 4, "ARw": 4, "Sw": 2, "Crw": 4, "Ctw": 2, "taperw": 5, "MACw": 1,
            "EtaMACw": 2, "yMACw": 2, "xMACw": 2, "xMAC4w": 1,
            "SweepLEw": 3, "Sweep1/4cw": 1, "SweepTEw": 1,
        ]
        let db = try WingDatabase.make()
        for (label, count) in expected {
            XCTAssertEqual(db[label]?.methods.count, count, label)
        }
        XCTAssertEqual(db.reduce(0) { $0 + $1.methods.count }, 34)
    }

    func testDefaultUnitsAndUnitMenus() throws {
        let db = try WingDatabase.make()

        let bw = try XCTUnwrap(db["bw"])
        XCTAssertTrue(bw.unit == UnitLength.feet)
        XCTAssertEqual(bw.availableUnits.count, 4)               // ft, in, m, cm

        let sw = try XCTUnwrap(db["Sw"])
        XCTAssertTrue(sw.unit == UnitArea.squareFeet)
        XCTAssertEqual(sw.availableUnits.count, 4)               // ft², in², m², cm²

        let le = try XCTUnwrap(db["SweepLEw"])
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
        XCTAssertEqual(db["Sweep1/4cw"]?.symbolName, "sweep4w")
    }

    func testWhichParametersHaveVerifiers() throws {
        let guarded: Set<String> = ["bw", "ARw", "Sw", "Crw", "Ctw", "taperw", "MACw", "EtaMACw", "yMACw"]
        let db = try WingDatabase.make()
        for p in db {
            XCTAssertEqual(p.verifier != nil, guarded.contains(p.label), p.label)
        }
    }
}
