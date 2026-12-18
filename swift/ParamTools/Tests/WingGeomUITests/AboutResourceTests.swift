import XCTest
@testable import WingGeomUI
import WingGeom

final class AboutResourceTests: XCTestCase {

    func testTheSplashImageIsBundledWithThePackage() {
        XCTAssertNotNil(WingGeomInfo.about.splash)
    }

    func testProgramInfoMatchesTheJavaApp() {
        XCTAssertEqual(WingGeomInfo.name, "Wing Geometry")
        XCTAssertEqual(WingGeomInfo.version, "2.0.0")
        XCTAssertEqual(WingGeomInfo.about.name, "Wing Geometry")
    }

    func testEveryWingParameterHasASymbol() throws {
        let db = try WingDatabase.make()
        for p in db {
            XCTAssertNotNil(WingSymbols.table[p.label], p.label)
        }
    }
}
