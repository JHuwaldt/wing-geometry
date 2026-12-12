import XCTest
import CoreGraphics
import ImageIO
import ParamTools
import WingGeom
@testable import WingGeomUI

@MainActor
final class PlanformExportTests: XCTestCase {

    private func exampleDocument() throws -> WingDocument {
        let doc = WingDocument()
        let db = doc.database
        try doc.enter(10, into: db["bw"]!, undoManager: nil)
        try doc.enter(2, into: db["Crw"]!, undoManager: nil)
        try doc.enter(1, into: db["Ctw"]!, undoManager: nil)
        try doc.enter(30, into: db["SweepLEw"]!, undoManager: nil)
        return doc
    }

    func testPNGIsAnImageOfTheExpectedSize() throws {
        let data = try XCTUnwrap(PlanformExporter.data(for: .png, document: try exampleDocument()))
        XCTAssertEqual(Array(data.prefix(4)), [0x89, 0x50, 0x4E, 0x47])        // PNG signature

        let source = try XCTUnwrap(CGImageSourceCreateWithData(data as CFData, nil))
        let image = try XCTUnwrap(CGImageSourceCreateImageAtIndex(source, 0, nil))
        XCTAssertEqual(image.width, Int(PlanformExporter.size.width * PlanformExporter.pngScale))
        XCTAssertEqual(image.height, Int(PlanformExporter.size.height * PlanformExporter.pngScale))
        XCTAssertGreaterThan(data.count, 1000, "an image with a wing drawn in it is not tiny")
    }

    func testPDFIsOnePageTheSizeOfTheDrawing() throws {
        let data = try XCTUnwrap(PlanformExporter.data(for: .pdf, document: try exampleDocument()))
        XCTAssertEqual(String(decoding: data.prefix(4), as: UTF8.self), "%PDF")

        let provider = try XCTUnwrap(CGDataProvider(data: data as CFData))
        let pdf = try XCTUnwrap(CGPDFDocument(provider))
        XCTAssertEqual(pdf.numberOfPages, 1)
        let page = try XCTUnwrap(pdf.page(at: 1))
        let box = page.getBoxRect(.mediaBox)
        XCTAssertEqual(box.width, PlanformExporter.size.width, accuracy: 1)
        XCTAssertEqual(box.height, PlanformExporter.size.height, accuracy: 1)
    }

    func testSVGIsReadableXMLWithTheWing() throws {
        let data = try XCTUnwrap(PlanformExporter.data(for: .svg, document: try exampleDocument()))
        XCTAssertTrue(XMLParser(data: data).parse())
        XCTAssertTrue(String(decoding: data, as: UTF8.self).contains("<polygon"))
    }

    func testAnEmptyWingCanStillBeExported() throws {
        let doc = WingDocument()
        for format in ExportFormat.allCases {
            XCTAssertNotNil(PlanformExporter.data(for: format, document: doc), "\(format)")
        }
    }

    func testFormatsMapToTheRightFileTypes() {
        XCTAssertEqual(ExportFormat.png.contentType, .png)
        XCTAssertEqual(ExportFormat.svg.contentType, .svg)
        XCTAssertEqual(ExportFormat.pdf.contentType, .pdf)
    }
}
