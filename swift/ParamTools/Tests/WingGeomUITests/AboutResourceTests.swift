import XCTest
@testable import WingGeomUI

final class AboutResourceTests: XCTestCase {

    func testTheSplashImageIsBundledWithThePackage() {
        XCTAssertNotNil(PackageImage.load("Splash", ext: "png"))
    }

    func testAMissingImageIsReportedAsNil() {
        XCTAssertNil(PackageImage.load("NoSuchPicture", ext: "png"))
    }

    func testProgramInfoMatchesTheJavaApp() {
        XCTAssertEqual(WingGeomInfo.name, "Wing Geometry")
        XCTAssertEqual(WingGeomInfo.version, "1.7.2")
    }
}
