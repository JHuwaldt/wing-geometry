import XCTest
import ParamTools
@testable import WingGeom

/// Uses a real file written by the Java app (Example_Wing.wgeom) as the reference.
final class WgeomFileTests: XCTestCase {

    private let exampleXML = #"""
<?xml version="1.0" encoding="UTF-8" ?>
<Comments>
	<String value="File created by: Wing Geometry, 1.7.2"/>
	<String value="Date written: Nov 14, 2026 at 9:58:30 AM"/>
</Comments>
<Inputs>
	<Param label="bw">
		<Parameter value="10.0" unit="ft"/>
	</Param>
	<Param label="Crw">
		<Parameter value="24.0" unit="in"/>
	</Param>
	<Param label="Ctw">
		<Parameter value="12.0" unit="in"/>
	</Param>
	<Param label="SweepLEw">
		<Parameter value="30.0" unit="deg"/>
	</Param>
</Inputs>
<Outputs>
	<Param label="ARw">
		<Parameter value="6.666666666666666" unit=""/>
	</Param>
	<Param label="Sw">
		<Parameter value="15.000000000000002" unit="ft²"/>
	</Param>
	<Param label="taperw">
		<Parameter value="0.5" unit=""/>
	</Param>
	<Param label="MACw">
		<Parameter value="1.5555555555555554" unit="ft"/>
	</Param>
	<Param label="EtaMACw">
		<Parameter value="0.4444444444444444" unit=""/>
	</Param>
	<Param label="yMACw">
		<Parameter value="0.6773333333333333" unit="m"/>
	</Param>
	<Param label="xMACw">
		<Parameter value="39.10585823311065" unit="cm"/>
	</Param>
	<Param label="xMAC4w">
		<Parameter value="50.959191566443977" unit="cm"/>
	</Param>
	<Param label="Sweep1/4cw">
		<Parameter value="27.804935012313997" unit="deg"/>
	</Param>
	<Param label="SweepTEw">
		<Parameter value="20.674012425716075" unit="deg"/>
	</Param>
</Outputs>
"""#

    private func valueIn(_ db: ParamDatabase, _ label: String, _ unit: Dimension) throws -> Double {
        let q = try XCTUnwrap(db[label]?.quantity, "\(label) should be defined")
        return try q.checked(unit)
    }

    func testParsesTheJavaFile() throws {
        let file = try WgeomFile(data: Data(exampleXML.utf8))

        XCTAssertEqual(file.comments.count, 2)
        XCTAssertEqual(file.comments.first, "File created by: Wing Geometry, 1.7.2")

        XCTAssertEqual(file.inputs.map(\.label), ["bw", "Crw", "Ct", "SweepLE"])
        XCTAssertEqual(file.inputs.map(\.unit), ["ft", "in", "in", "deg"])
        XCTAssertEqual(file.inputs.map(\.value), [10, 24, 12, 30])

        XCTAssertEqual(file.outputs.count, 10)
        let sw = try XCTUnwrap(file.outputs.first { $0.label == "Sw" })
        XCTAssertEqual(sw.unit, "ft²")
        XCTAssertEqual(sw.value, 15.000000000000002)
    }

    /// The real test: feed in only the four inputs and get the same ten outputs the Java computed.
    func testLoadingTheInputsReproducesTheJavaOutputs() throws {
        let file = try WgeomFile(data: Data(exampleXML.utf8))
        let db = try WingDatabase.make()
        try file.apply(to: db)

        let ft = UnitLength.feet, m = UnitLength.meters, cm = UnitLength.centimeters
        XCTAssertEqual(try valueIn(db, "ARw", UnitRatio.unity), 6.666666666666666, accuracy: 1e-9)
        XCTAssertEqual(try valueIn(db, "Sw", UnitArea.squareFeet), 15.000000000000002, accuracy: 1e-9)
        XCTAssertEqual(try valueIn(db, "taperw", UnitRatio.unity), 0.5, accuracy: 1e-12)
        XCTAssertEqual(try valueIn(db, "MACw", ft), 1.5555555555555554, accuracy: 1e-9)
        XCTAssertEqual(try valueIn(db, "EtaMACw", UnitRatio.unity), 0.4444444444444444, accuracy: 1e-9)
        XCTAssertEqual(try valueIn(db, "yMACw", m), 0.6773333333333333, accuracy: 1e-9)
        XCTAssertEqual(try valueIn(db, "xMACw", cm), 39.10585823311065, accuracy: 1e-8)
        XCTAssertEqual(try valueIn(db, "xMAC4w", cm), 50.959191566443977, accuracy: 1e-8)
        XCTAssertEqual(try valueIn(db, "Sweep1/4c", UnitAngle.degrees), 27.804935012313997, accuracy: 1e-9)
        XCTAssertEqual(try valueIn(db, "SweepTE", UnitAngle.degrees), 20.674012425716075, accuracy: 1e-9)

        for label in ["bw", "Crw", "Ct", "SweepLE"] {
            XCTAssertTrue(db[label]?.isManuallyInput == true, label)
        }
        XCTAssertFalse(db["Sw"]?.isManuallyInput ?? true)
    }

    func testValuesAreConvertedIntoTheCurrentUnitsLikeTheJava() throws {
        let file = try WgeomFile(data: Data(exampleXML.utf8))
        let db = try WingDatabase.make()
        try file.apply(to: db)

        let crw = try XCTUnwrap(db["Crw"])
        XCTAssertTrue(crw.unit == UnitLength.feet)                    // file said inches; Java keeps feet
        XCTAssertEqual(try XCTUnwrap(crw.value), 2, accuracy: 1e-12)
    }

    func testRestoreUnitsKeepsTheUnitsSavedInTheFile() throws {
        let file = try WgeomFile(data: Data(exampleXML.utf8))
        let db = try WingDatabase.make()
        try file.apply(to: db, restoreUnits: true)

        let crw = try XCTUnwrap(db["Crw"])
        XCTAssertTrue(crw.unit == UnitLength.inches)
        XCTAssertEqual(try XCTUnwrap(crw.value), 24, accuracy: 1e-9)
        XCTAssertTrue(try XCTUnwrap(db["xMACw"]).unit == UnitLength.centimeters)
        XCTAssertEqual(try XCTUnwrap(db["xMACw"]?.value), 39.10585823311065, accuracy: 1e-8)
    }

    func testSavedFileReadsBackToTheSameWing() throws {
        let original = try WingDatabase.make()
        try WgeomFile(data: Data(exampleXML.utf8)).apply(to: original)

        let saved = WgeomFile.capture(original, date: Date(timeIntervalSince1970: 0))
        XCTAssertEqual(saved.inputs.map(\.label), ["bw", "Crw", "Ct", "SweepLE"])
        XCTAssertEqual(saved.outputs.map(\.label),
                       ["ARw", "Sw", "taperw", "MACw", "EtaMACw", "yMACw", "xMACw", "xMAC4w",
                        "Sweep1/4c", "SweepTE", "bp", "ARp", "Sp", "Crp", "taperp", "MACp",
                        "EtaMACp", "yMACp", "xMACp", "xMAC4p"])

        let text = String(decoding: saved.encoded(), as: UTF8.self)
        XCTAssertTrue(text.contains("<Inputs>"))
        XCTAssertTrue(text.contains("<Param label=\"Crw\">"))
        XCTAssertTrue(text.contains("unit=\"ft²\""))

        let reread = try WgeomFile(data: saved.encoded())
        XCTAssertEqual(reread, saved)

        let copy = try WingDatabase.make()
        try reread.apply(to: copy)
        for label in WingDatabase.fullLabels + WingDatabase.panelLabels {
            let a = try XCTUnwrap(original[label]?.value, label)
            let b = try XCTUnwrap(copy[label]?.value, label)
            XCTAssertEqual(a, b, accuracy: 1e-9, label)
        }
    }

    func testUnknownParameterAndUnitAreReported() throws {
        let badLabel = WgeomFile(inputs: [.init(label: "zzz", value: 1, unit: "ft")])
        XCTAssertThrowsError(try badLabel.apply(to: try WingDatabase.make())) { error in
            guard case WgeomError.unknownParameter("zzz") = error else { return XCTFail("\(error)") }
        }

        let badUnit = WgeomFile(inputs: [.init(label: "bw", value: 1, unit: "furlong")])
        XCTAssertThrowsError(try badUnit.apply(to: try WingDatabase.make())) { error in
            guard case WgeomError.unknownUnit("furlong", _) = error else { return XCTFail("\(error)") }
        }

        let wrongKind = WgeomFile(inputs: [.init(label: "bw", value: 1, unit: "deg")])
        XCTAssertThrowsError(try badUnit.apply(to: try WingDatabase.make()))
        XCTAssertThrowsError(try wrongKind.apply(to: try WingDatabase.make()))
    }

    func testGarbageIsRejected() {
        XCTAssertThrowsError(try WgeomFile(data: Data("<Inputs><Param".utf8)))
        XCTAssertThrowsError(try WgeomFile(data: Data([0xFF, 0xFE, 0x00])))
    }
}
