import SwiftUI
import UniformTypeIdentifiers
import ParamTools
import WingGeom

public extension UTType {
    /// The `.wgeom` file type. The identifier must match the "Exported Type Identifier" you add
    /// to the app target (see AppTemplate/SETUP.md); change it in both places if you prefer another.
    static let wingGeometry = UTType(exportedAs: "com.huwaldt.wingGeometry.wgeom", conformingTo: .xml)
}

/// One open wing: its parameter database, plus reading, writing and undo.
/// Replaces the Java app's per-window `_pdb`, `readFile` and `saveFile`.
public final class WingDocument: ReferenceFileDocument {

    public typealias Snapshot = Data

    public static var readableContentTypes: [UTType] { [.wingGeometry] }
    public static var writableContentTypes: [UTType] { [.wingGeometry] }

    public let database: ParamDatabase

    // MARK: Creating

    /// A new, empty wing.
    public init() {
        database = Self.makeDatabase()
    }

    /// A wing loaded from the bytes of a `.wgeom` file.
    public init(wgeomData data: Data) throws {
        let db = Self.makeDatabase()
        try WgeomFile(data: data).apply(to: db)
        database = db
    }

    public convenience init(configuration: ReadConfiguration) throws {
        guard let data = configuration.file.regularFileContents else {
            throw CocoaError(.fileReadCorruptFile)
        }
        try self.init(wgeomData: data)
    }

    private static func makeDatabase() -> ParamDatabase {
        do {
            return try WingDatabase.make()
        } catch {
            preconditionFailure("The wing parameter database could not be set up: \(error)")
        }
    }

    // MARK: Saving

    public func snapshot(contentType: UTType) throws -> Data {
        WgeomFile.capture(database).encoded()
    }

    public func fileWrapper(snapshot: Data, configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: snapshot)
    }

    // MARK: Editing (each user action registers one undo step, which also marks the document edited)

    /// The user typed a value (`nil` = blanked the field). Returns a message to show if the
    /// verifier corrected or rejected the value. Throws if a calculation failed (already rolled back).
    @discardableResult
    public func enter(_ value: Double?, into param: Param, undoManager: UndoManager?) throws -> String? {
        try recordEdit(of: param, undoManager: undoManager) { try param.enter(value) }
    }

    /// The "Manually Input" check box was toggled.
    public func setManual(_ manual: Bool, for param: Param, undoManager: UndoManager?) throws {
        _ = try recordEdit(of: param, undoManager: undoManager) {
            try param.setManual(manual)
            return nil
        }
    }

    /// The "Clear All" button.
    public func clearAll(undoManager: UndoManager?) throws {
        try replaceAll(with: WgeomFile(), actionName: "Clear All", undoManager: undoManager)
    }

    private func recordEdit(of param: Param, undoManager: UndoManager?,
                            _ change: () throws -> String?) throws -> String? {
        let before = param.snapshot()
        let notice = try change()
        let after = param.snapshot()
        registerUndo(of: param, restoring: before, otherwise: after, undoManager: undoManager)
        return notice
    }

    /// Registers "put `target` back"; when that runs it registers the opposite, so undo and redo alternate.
    private func registerUndo(of param: Param, restoring target: Param.Snapshot, otherwise opposite: Param.Snapshot,
                              undoManager: UndoManager?) {
        guard let undoManager else { return }
        undoManager.registerUndo(withTarget: self) { document in
            try? param.restore(target)
            document.registerUndo(of: param, restoring: opposite, otherwise: target, undoManager: undoManager)
        }
        undoManager.setActionName("Change \(param.label)")
    }

    /// Resets everything, then loads `file` (including the units it was saved with). Undoable.
    private func replaceAll(with file: WgeomFile, actionName: String, undoManager: UndoManager?) throws {
        let previous = WgeomFile.capture(database)
        try database.clearAll()
        try file.apply(to: database, restoreUnits: true)
        guard let undoManager else { return }
        undoManager.registerUndo(withTarget: self) { document in
            try? document.replaceAll(with: previous, actionName: actionName, undoManager: undoManager)
        }
        undoManager.setActionName(actionName)
    }
}
