import XCTest
import UniformTypeIdentifiers
import ParamTools
import WingGeom
@testable import WingGeomUI

final class WingDocumentTests: XCTestCase {

    private func makeUndoManager() -> UndoManager {
        let manager = UndoManager()
        manager.groupsByEvent = false          // no run loop in a unit test: we group by hand
        return manager
    }

    /// One user action = one undo group.
    private func action(_ manager: UndoManager, _ body: () throws -> Void) rethrows {
        manager.beginUndoGrouping()
        defer { manager.endUndoGrouping() }
        try body()
    }

    func testEditCanBeUndoneAndRedone() throws {
        let doc = WingDocument()
        let undo = makeUndoManager()
        let bw = try XCTUnwrap(doc.database["bw"])

        try action(undo) { try doc.enter(10, into: bw, undoManager: undo) }
        XCTAssertEqual(bw.value, 10)
        XCTAssertTrue(undo.canUndo)

        undo.undo()
        XCTAssertNil(bw.value)
        XCTAssertTrue(undo.canRedo)

        undo.redo()
        XCTAssertEqual(bw.value, 10)
    }

    func testUndoAlsoRestoresWhatDependsOnTheEdit() throws {
        let doc = WingDocument()
        let undo = makeUndoManager()
        let db = doc.database

        try action(undo) { try doc.enter(10, into: db["bw"]!, undoManager: undo) }
        try action(undo) { try doc.enter(2, into: db["Crw"]!, undoManager: undo) }
        try action(undo) { try doc.enter(1, into: db["Ct"]!, undoManager: undo) }
        XCTAssertEqual(try XCTUnwrap(db["Sw"]?.value), 15, accuracy: 1e-9)

        undo.undo()                                   // take back Ct
        XCTAssertNil(db["Ct"]?.value)
        XCTAssertNil(db["Sw"]?.value)

        undo.redo()
        XCTAssertEqual(try XCTUnwrap(db["Sw"]?.value), 15, accuracy: 1e-9)
    }

    func testToggleManualIsUndoable() throws {
        let doc = WingDocument()
        let undo = makeUndoManager()
        let bw = try XCTUnwrap(doc.database["bw"])
        try action(undo) { try doc.enter(10, into: bw, undoManager: undo) }
        XCTAssertTrue(bw.isManuallyInput)

        try action(undo) { try doc.setManual(false, for: bw, undoManager: undo) }
        XCTAssertFalse(bw.isManuallyInput)
        XCTAssertNil(bw.value)

        undo.undo()
        XCTAssertTrue(bw.isManuallyInput)
        XCTAssertEqual(bw.value, 10)
    }

    func testClearAllIsUndoable() throws {
        let doc = WingDocument()
        let undo = makeUndoManager()
        let db = doc.database
        try action(undo) { try doc.enter(10, into: db["bw"]!, undoManager: undo) }
        try action(undo) { try doc.enter(2, into: db["Crw"]!, undoManager: undo) }
        try action(undo) { try doc.enter(1, into: db["Ct"]!, undoManager: undo) }

        try action(undo) { try doc.clearAll(undoManager: undo) }
        for p in db { XCTAssertNil(p.value, p.label) }

        undo.undo()
        XCTAssertEqual(db["bw"]?.value, 10)
        XCTAssertEqual(db["Crw"]?.value, 2)
        XCTAssertEqual(try XCTUnwrap(db["Sw"]?.value), 15, accuracy: 1e-9)

        undo.redo()
        for p in db { XCTAssertNil(p.value, p.label) }
    }

    /// Typing a panel span releases the typed full wing span, and undo must bring it back.
    func testUndoRestoresAReleasedEquivalent() throws {
        let doc = WingDocument()
        let undo = makeUndoManager()
        let bw = try XCTUnwrap(doc.database["bw"])
        let bp = try XCTUnwrap(doc.database["bp"])
        try action(undo) { try doc.enter(10, into: bw, undoManager: undo) }
        try action(undo) { try doc.enter(4, into: bp, undoManager: undo) }
        XCTAssertFalse(bw.isManuallyInput)
        XCTAssertEqual(bw.value, 8)

        undo.undo()
        XCTAssertTrue(bw.isManuallyInput)
        XCTAssertEqual(bw.value, 10)
        XCTAssertFalse(bp.isManuallyInput)
        XCTAssertEqual(bp.value, 5)

        undo.redo()
        XCTAssertTrue(bp.isManuallyInput)
        XCTAssertFalse(bw.isManuallyInput)
        XCTAssertEqual(bw.value, 8)
    }

    func testVerifierMessageIsReturnedAndValueCorrected() throws {
        let doc = WingDocument()
        let bw = try XCTUnwrap(doc.database["bw"])
        let message = try doc.enter(0, into: bw, undoManager: nil)
        XCTAssertEqual(message, "Span must be a non-zero positive number!")
        XCTAssertEqual(bw.value, 1)
    }

    func testSavedDataOpensAsTheSameWing() throws {
        let doc = WingDocument()
        let db = doc.database
        try doc.enter(10, into: db["bw"]!, undoManager: nil)
        try doc.enter(2, into: db["Crw"]!, undoManager: nil)
        try doc.enter(1, into: db["Ct"]!, undoManager: nil)
        try doc.enter(30, into: db["SweepLE"]!, undoManager: nil)

        let data = try doc.snapshot(contentType: .wingGeometry)
        let copy = try WingDocument(wgeomData: data)

        for label in WingDatabase.fullLabels + WingDatabase.panelLabels {
            let a = try XCTUnwrap(db[label]?.value, label)
            let b = try XCTUnwrap(copy.database[label]?.value, label)
            XCTAssertEqual(a, b, accuracy: 1e-9, label)
        }
    }

    func testTheFileTypeUsesTheWgeomExtension() {
        XCTAssertTrue(UTType.wingGeometry.identifier.hasSuffix("wgeom"))
        XCTAssertEqual(WingDocument.readableContentTypes, [.wingGeometry])
    }
}
