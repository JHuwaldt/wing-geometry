import Foundation
import ParamTools

/// Builds the wing's parameter database: a port of `initParams()` from the Java main window.
///
/// Everything here is copied from the Java: labels (also the keys in saved files, so never rename
/// them), default units, the order of each pop-up menu's units, which verifier guards which
/// parameter, and the ORDER of each parameter's methods (the first usable method wins).
/// The Java also called `aParam.addObserver(this)` so the window could redraw; in Swift the view
/// observes each `Param` (they are `ObservableObject`s) instead.
public enum WingDatabase {

    /// Parameter labels in the order the Java created them (also the default display order).
    public static let labels = [
        "bw", "ARw", "Sw", "Crw", "Ct", "taperw", "MACw", "EtaMACw",
        "yMACw", "xMACw", "xMAC4w", "SweepLE", "Sweep1/4c", "SweepTE",
    ]

    /// Creates a fresh, empty (all undefined) wing parameter database, fully linked.
    public static func make() throws -> ParamDatabase {
        typealias W = WingMethods
        let db = ParamDatabase()

        let areaUnits: [Dimension] = [UnitArea.squareFeet, UnitArea.squareInches,
                                      UnitArea.squareMeters, UnitArea.squareCentimeters]
        let lengthUnits: [Dimension] = [UnitLength.feet, UnitLength.inches,
                                        UnitLength.meters, UnitLength.centimeters]
        let angularUnits: [Dimension] = [UnitAngle.degrees, UnitAngle.radians]

        /// `units == nil` means a single fixed unit (shown as plain text, not a pop-up menu).
        /// `symbol` is the image asset used in place of the text label; `help` is the HTML help page.
        func add(_ label: String, _ unit: Dimension, units: [Dimension]? = nil,
                 tooltip: String, symbol: String, help: String,
                 verifier: ParamVerifier? = nil, methods: [any ParamMethod]) {
            let p = Param(label: label, unit: unit, availableUnits: units, methods: methods, in: db)
            p.summary = tooltip
            p.symbolName = symbol
            p.helpPage = help
            p.verifier = verifier
        }

        add("bw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing span from tip-to-tip.", symbol: "bw", help: "bw.html",
            verifier: W.bVerifier,
            methods: [
                W.bfn_S_AR("Sw", "ARw"),
                W.bfn_S_Cr_Ct("Sw", "Crw", "Ct"),
                W.bfn_AR_Cr_Ct("ARw", "Crw", "Ct"),
                W.bfn_yMAC_etaMAC("yMACw", "EtaMACw"),
            ])

        add("ARw", UnitRatio.unity,
            tooltip: "Trapezoidal wing aspect ratio.", symbol: "ARw", help: "ARw.html",
            verifier: W.ARVerifier,
            methods: [
                W.ARfn_b_S("bw", "Sw"),
                W.ARfn_b_Cr_Ct("bw", "Crw", "Ct"),
                W.ARfn_sweepLE_sweep4_taper("SweepLE", "Sweep1/4c", "taperw"),
                W.ARfn_sweepLE_sweepTE_taper("SweepLE", "SweepTE", "taperw"),
            ])

        add("Sw", UnitArea.squareFeet, units: areaUnits,
            tooltip: "Trapezoidal projected wing area.", symbol: "Sw", help: "Sw.html",
            verifier: W.SVerifier,
            methods: [
                W.Sfn_b_AR("bw", "ARw"),
                W.Sfn_b_Cr_Ct("bw", "Crw", "Ct"),
            ])

        add("Crw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing root chord length.", symbol: "Crw", help: "Crw.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Crfn_S_b_Ct("Sw", "bw", "Ct"),
                W.Crfn_taper_Ct("taperw", "Ct"),
                W.Crfn_S_b_taper("Sw", "bw", "taperw"),
                W.Crfn_Cbar_taper("MACw", "taperw"),
            ])

        add("Ct", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing tip chord length.", symbol: "Ct", help: "Ct.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Ctfn_S_b_Cr("Sw", "bw", "Crw"),
                W.Ctfn_taper_Cr("taperw", "Crw"),
            ])

        add("taperw", UnitRatio.unity,
            tooltip: "Wing tip-to-root chord taper ratio.", symbol: "taperw", help: "taperw.html",
            verifier: W.taperVerifier,
            methods: [
                W.taperfn_Cr_Ct("Crw", "Ct"),
                W.taperfn_Cr_Cbar("Crw", "MACw"),
                W.taperfn_etaMAC("EtaMACw"),
                W.taperfn_swpLE_swp4_AR("SweepLE", "Sweep1/4c", "ARw"),
                W.taperfn_swpLE_swpTE_AR("SweepLE", "SweepTE", "ARw"),
            ])

        add("MACw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing mean geometric chord length.", symbol: "MACw", help: "Cbarw.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Cbarfn_Cr_taper("Crw", "taperw"),
            ])

        add("EtaMACw", UnitRatio.unity,
            tooltip: "Wing fractional spanwise location of mean geometric chord.",
            symbol: "etaMACw", help: "etaMACw.html",
            verifier: W.EtaMACVerifier,
            methods: [
                W.etaMACfn_taper("taperw"),
                W.etaMACfn_yMAC_b("yMACw", "bw"),
            ])

        add("yMACw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing spanwise location of mean geometric chord.",
            symbol: "yMACw", help: "yMACw.html",
            verifier: W.yMACVerifier,
            methods: [
                W.yMACfn_etaMAC_b("EtaMACw", "bw"),
                W.yMACfn_xMAC_sweepLE("xMACw", "SweepLE"),
            ])

        add("xMACw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing leading edge of MAC distance aft of apex.",
            symbol: "xMACw", help: "xMACw.html",
            methods: [
                W.xMACfn_yMAC_sweepLE("yMACw", "SweepLE"),
                W.xMACfn_xMAC4_Cbar("xMAC4w", "MACw"),
            ])

        add("xMAC4w", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing 1/4 MAC distance aft of the apex.",
            symbol: "xMAC4w", help: "xMAC4w.html",
            methods: [
                W.xMAC4fn_xMAC_Cbar("xMACw", "MACw"),
            ])

        add("SweepLE", UnitAngle.degrees, units: angularUnits,
            tooltip: "Wing leading edge sweep angle.", symbol: "sweepLE", help: "sweepLE.html",
            methods: [
                W.sweepLEfn_sweep4_AR_taper("Sweep1/4c", "ARw", "taperw"),
                W.sweepLEfn_sweepTE_AR_taper("SweepTE", "ARw", "taperw"),
                W.sweepLEfn_xMAC_yMAC("xMACw", "yMACw"),
            ])

        add("Sweep1/4c", UnitAngle.degrees, units: angularUnits,
            tooltip: "Wing 1/4 chord sweep angle.", symbol: "sweep4", help: "sweep4.html",
            methods: [
                W.sweep4fn_sweepLE_AR_taper("SweepLE", "ARw", "taperw"),
            ])

        add("SweepTE", UnitAngle.degrees, units: angularUnits,
            tooltip: "Wing trailing edge sweep angle.", symbol: "sweepTE", help: "sweepTE.html",
            methods: [
                W.sweepTEfn_sweepLE_AR_taper("SweepLE", "ARw", "taperw"),
            ])

        // Have each parameter link up with the parameters it depends on.
        try db.linkAll()
        return db
    }
}
