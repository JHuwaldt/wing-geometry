import Foundation
import ParamTools

/// Builds the wing's parameter database: a port of the Java `WingParams`.
///
/// Everything here is copied from the Java: labels (also the keys in saved files, so don't rename
/// them), default units, the order of each pop-up menu's units, which verifier guards which
/// parameter, and the ORDER of each parameter's methods (the first usable method wins).
/// Labels end in "w" (full wing), "e" (exposed wing) or "p" (wing panel); the tip chord and sweep
/// angles are the same for all three and have no suffix.
public enum WingDatabase {

    /// Parameter labels in the order the Java creates them.
    public static let labels = [
        "bw", "ARw", "Sw", "Crw", "Ct", "taperw", "MACw", "EtaMACw",
        "yMACw", "xMACw", "xMAC4w", "SweepLE", "Sweep1/4c", "SweepTE",
        "Wf", "be/2", "ARe", "Se", "Cb", "tapere", "MACe", "EtaMACe",
        "yMACe", "xMACe", "xMAC4e", "xLEb", "xTEb",
        "bp", "ARp", "Sp", "Crp", "taperp", "MACp", "EtaMACp",
        "yMACp", "xMACp", "xMAC4p",
    ]

    /// The parameters shown on the Full Wing tab, row by row (Java: `WingParams.FULL_LABELS`).
    public static let fullLabels = [
        "bw", "ARw", "Sw", "Crw", "Ct", "taperw", "SweepLE", "Sweep1/4c", "SweepTE",
        "MACw", "EtaMACw", "yMACw", "xMACw", "xMAC4w",
    ]

    /// The parameters shown on the Exposed Wing tab.
    public static let exposedLabels = [
        "Wf", "be/2", "ARe", "Se", "Cb", "Ct", "tapere", "SweepLE", "Sweep1/4c", "SweepTE",
        "MACe", "EtaMACe", "yMACe", "xMACe", "xMAC4e", "xLEb", "xTEb",
    ]

    /// The parameters shown on the Wing Panel tab.
    public static let panelLabels = [
        "bp", "ARp", "Sp", "Crp", "Ct", "taperp", "SweepLE", "Sweep1/4c", "SweepTE",
        "MACp", "EtaMACp", "yMACp", "xMACp", "xMAC4p",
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
                W.twice("bp"),
                W.bfn_bExpHalf_W("be/2", "Wf"),
            ])

        add("ARw", UnitRatio.unity,
            tooltip: "Trapezoidal wing aspect ratio.", symbol: "ARw", help: "ARw.html",
            verifier: W.ARVerifier,
            methods: [
                W.ARfn_b_S("bw", "Sw"),
                W.ARfn_b_Cr_Ct("bw", "Crw", "Ct"),
                W.ARfn_sweepLE_sweep4_taper("SweepLE", "Sweep1/4c", "taperw"),
                W.ARfn_sweepLE_sweepTE_taper("SweepLE", "SweepTE", "taperw"),
                W.twice("ARp"),
            ])

        add("Sw", UnitArea.squareFeet, units: areaUnits,
            tooltip: "Trapezoidal projected wing area.", symbol: "Sw", help: "Sw.html",
            verifier: W.SVerifier,
            methods: [
                W.Sfn_b_AR("bw", "ARw"),
                W.Sfn_b_Cr_Ct("bw", "Crw", "Ct"),
                W.twice("Sp"),
            ])

        add("Crw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing root chord length.", symbol: "Crw", help: "Crw.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Crfn_S_b_Ct("Sw", "bw", "Ct"),
                W.Crfn_taper_Ct("taperw", "Ct"),
                W.Crfn_S_b_taper("Sw", "bw", "taperw"),
                W.Crfn_Cbar_taper("MACw", "taperw"),
                W.same("Crp"),
                W.Crfn_Cb_Ct_bExpHalf_W("Cb", "Ct", "be/2", "Wf"),
            ])

        add("Ct", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing tip chord length.", symbol: "Ct", help: "Ct.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Ctfn_S_b_Cr("Sw", "bw", "Crw"),
                W.Ctfn_taper_Cr("taperw", "Crw"),
                W.ScaledMethod(W.Ctfn_S_b_Cr("Se", "be/2", "Cb"), inputScales: [1, 2]),
                W.Ctfn_taper_Cr("tapere", "Cb"),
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
                W.same("taperp"),
            ])

        add("MACw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing mean geometric chord length.", symbol: "MACw", help: "Cbarw.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Cbarfn_Cr_taper("Crw", "taperw"),
                W.same("MACp"),
            ])

        add("EtaMACw", UnitRatio.unity,
            tooltip: "Wing fractional spanwise location of mean geometric chord.",
            symbol: "etaMACw", help: "etaMACw.html",
            verifier: W.EtaMACVerifier,
            methods: [
                W.etaMACfn_taper("taperw"),
                W.etaMACfn_yMAC_b("yMACw", "bw"),
                W.same("EtaMACp"),
            ])

        add("yMACw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing spanwise location of mean geometric chord.",
            symbol: "yMACw", help: "yMACw.html",
            verifier: W.yMACVerifier,
            methods: [
                W.yMACfn_etaMAC_b("EtaMACw", "bw"),
                W.yMACfn_xMAC_sweepLE("xMACw", "SweepLE"),
                W.same("yMACp"),
            ])

        add("xMACw", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing leading edge of MAC distance aft of apex.",
            symbol: "xMACw", help: "xMACw.html",
            methods: [
                W.xMACfn_yMAC_sweepLE("yMACw", "SweepLE"),
                W.xMACfn_xMAC4_Cbar("xMAC4w", "MACw"),
                W.same("xMACp"),
            ])

        add("xMAC4w", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing 1/4 MAC distance aft of the apex.",
            symbol: "xMAC4w", help: "xMAC4w.html",
            methods: [
                W.xMAC4fn_xMAC_Cbar("xMACw", "MACw"),
                W.same("xMAC4p"),
            ])

        add("SweepLE", UnitAngle.degrees, units: angularUnits,
            tooltip: "Wing leading edge sweep angle.", symbol: "sweepLE", help: "sweepLE.html",
            methods: [
                W.sweepLEfn_sweep4_AR_taper("Sweep1/4c", "ARw", "taperw"),
                W.sweepLEfn_sweepTE_AR_taper("SweepTE", "ARw", "taperw"),
                W.sweepLEfn_xMAC_yMAC("xMACw", "yMACw"),
                W.sweepLEfn_sweep4_AR_taper("Sweep1/4c", "ARe", "tapere"),
                W.sweepLEfn_sweepTE_AR_taper("SweepTE", "ARe", "tapere"),
                W.sweepLEfn_xMAC_yMAC("xMACe", "yMACe"),
                W.sweepLEfn_xLEb_W("xLEb", "Wf"),
            ])

        add("Sweep1/4c", UnitAngle.degrees, units: angularUnits,
            tooltip: "Wing 1/4 chord sweep angle.", symbol: "sweep4", help: "sweep4.html",
            methods: [
                W.sweep4fn_sweepLE_AR_taper("SweepLE", "ARw", "taperw"),
                W.sweep4fn_sweepLE_AR_taper("SweepLE", "ARe", "tapere"),
            ])

        add("SweepTE", UnitAngle.degrees, units: angularUnits,
            tooltip: "Wing trailing edge sweep angle.", symbol: "sweepTE", help: "sweepTE.html",
            methods: [
                W.sweepTEfn_sweepLE_AR_taper("SweepLE", "ARw", "taperw"),
                W.sweepTEfn_sweepLE_AR_taper("SweepLE", "ARe", "tapere"),
            ])

        // The exposed wing: the part outside a fuselage of width Wf.

        add("Wf", UnitLength.feet, units: lengthUnits,
            tooltip: "Fuselage width.",
            symbol: "Wf", help: "Wf.html",
            verifier: W.WfVerifier,
            methods: [
                W.Wffn_b_bExpHalf("bw", "be/2"),
                W.Wffn_xLEb_sweepLE("xLEb", "SweepLE"),
            ])

        add("be/2", UnitLength.feet, units: lengthUnits,
            tooltip: "Exposed wing semi-span, from the side of the body to the tip.",
            symbol: "be", help: "be.html",
            verifier: W.bVerifier,
            methods: [
                W.bExpHalffn_b_W("bw", "Wf"),
                W.semiSpanResult(W.bfn_S_AR("Se", "ARe")),
                W.semiSpanResult(W.bfn_S_Cr_Ct("Se", "Cb", "Ct")),
                W.semiSpanResult(W.bfn_AR_Cr_Ct("ARe", "Cb", "Ct")),
                W.bExpHalffn_yMAC_etaMAC_W("yMACe", "EtaMACe", "Wf"),
            ])

        add("ARe", UnitRatio.unity,
            tooltip: "Trapezoidal exposed wing aspect ratio.",
            symbol: "ARe", help: "ARe.html",
            verifier: W.ARVerifier,
            methods: [
                W.semiSpanInput(W.ARfn_b_S("be/2", "Se")),
                W.semiSpanInput(W.ARfn_b_Cr_Ct("be/2", "Cb", "Ct")),
                W.ARfn_sweepLE_sweep4_taper("SweepLE", "Sweep1/4c", "tapere"),
                W.ARfn_sweepLE_sweepTE_taper("SweepLE", "SweepTE", "tapere"),
            ])

        add("Se", UnitArea.squareFeet, units: areaUnits,
            tooltip: "Trapezoidal exposed projected wing area (both sides).",
            symbol: "Se", help: "Se.html",
            verifier: W.SVerifier,
            methods: [
                W.semiSpanInput(W.Sfn_b_AR("be/2", "ARe")),
                W.semiSpanInput(W.Sfn_b_Cr_Ct("be/2", "Cb", "Ct")),
            ])

        add("Cb", UnitLength.feet, units: lengthUnits,
            tooltip: "Exposed wing chord length at the side of the body.",
            symbol: "Cb", help: "Cb.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Cbfn_Cr_Ct_b_W("Crw", "Ct", "bw", "Wf"),
                W.Cbfn_xTEb_xLEb("xTEb", "xLEb"),
                W.ScaledMethod(W.Crfn_S_b_Ct("Se", "be/2", "Ct"), inputScales: [1, 2]),
                W.Crfn_taper_Ct("tapere", "Ct"),
                W.ScaledMethod(W.Crfn_S_b_taper("Se", "be/2", "tapere"), inputScales: [1, 2]),
                W.Crfn_Cbar_taper("MACe", "tapere"),
            ])

        add("tapere", UnitRatio.unity,
            tooltip: "Exposed wing tip-to-side-of-body chord taper ratio.",
            symbol: "tapere", help: "tapere.html",
            verifier: W.taperVerifier,
            methods: [
                W.taperfn_Cr_Ct("Cb", "Ct"),
                W.taperfn_Cr_Cbar("Cb", "MACe"),
                W.taperfn_etaMAC("EtaMACe"),
                W.taperfn_swpLE_swp4_AR("SweepLE", "Sweep1/4c", "ARe"),
                W.taperfn_swpLE_swpTE_AR("SweepLE", "SweepTE", "ARe"),
            ])

        add("MACe", UnitLength.feet, units: lengthUnits,
            tooltip: "Exposed wing mean geometric chord length.",
            symbol: "Cbare", help: "Cbare.html",
            verifier: W.ChordVerifier,
            methods: [
                W.Cbarfn_Cr_taper("Cb", "tapere"),
            ])

        add("EtaMACe", UnitRatio.unity,
            tooltip: "Exposed wing fractional semi-span location of mean geometric chord, from the side of the body.",
            symbol: "etaMACe", help: "etaMACe.html",
            verifier: W.EtaMACVerifier,
            methods: [
                W.etaMACfn_taper("tapere"),
                W.etaMACExpfn_yMAC_bExpHalf_W("yMACe", "be/2", "Wf"),
            ])

        add("yMACe", UnitLength.feet, units: lengthUnits,
            tooltip: "Exposed wing spanwise location of mean geometric chord, from the centerline.",
            symbol: "yMACe", help: "yMACe.html",
            verifier: W.yMACVerifier,
            methods: [
                W.yMACExpfn_etaMAC_bExpHalf_W("EtaMACe", "be/2", "Wf"),
                W.yMACfn_xMAC_sweepLE("xMACe", "SweepLE"),
            ])

        add("xMACe", UnitLength.feet, units: lengthUnits,
            tooltip: "Exposed wing mean geometric chord leading edge location, from the wing apex.",
            symbol: "xMACe", help: "xMACe.html",
            methods: [
                W.xMACfn_yMAC_sweepLE("yMACe", "SweepLE"),
                W.xMACfn_xMAC4_Cbar("xMAC4e", "MACe"),
            ])

        add("xMAC4e", UnitLength.feet, units: lengthUnits,
            tooltip: "Exposed wing mean geometric chord quarter chord location, from the wing apex.",
            symbol: "xMAC4e", help: "xMAC4e.html",
            methods: [
                W.xMAC4fn_xMAC_Cbar("xMACe", "MACe"),
            ])

        add("xLEb", UnitLength.feet, units: lengthUnits,
            tooltip: "Leading edge location at the side of the body, from the wing apex.",
            symbol: "xLEb", help: "xLEb.html",
            methods: [
                W.xLEbfn_W_sweepLE("Wf", "SweepLE"),
                W.xLEbfn_xTEb_Cb("xTEb", "Cb"),
            ])

        add("xTEb", UnitLength.feet, units: lengthUnits,
            tooltip: "Trailing edge location of the side of body chord, from the wing apex.",
            symbol: "xTEb", help: "xTEb.html",
            methods: [
                W.xTEbfn_xLEb_Cb("xLEb", "Cb"),
            ])

        // One wing panel, half of the full wing. Each value matches a full wing value,
        // so the full wing does the solving.

        add("bp", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing panel span, from the centerline to the tip.",
            symbol: "bp", help: "bp.html",
            verifier: W.bVerifier,
            methods: [
                W.half("bw"),
            ])

        add("ARp", UnitRatio.unity,
            tooltip: "Trapezoidal wing panel aspect ratio.",
            symbol: "ARp", help: "ARp.html",
            verifier: W.ARVerifier,
            methods: [
                W.half("ARw"),
            ])

        add("Sp", UnitArea.squareFeet, units: areaUnits,
            tooltip: "Trapezoidal wing panel projected area.",
            symbol: "Sp", help: "Sp.html",
            verifier: W.SVerifier,
            methods: [
                W.half("Sw"),
            ])

        add("Crp", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing panel root chord length.",
            symbol: "Crp", help: "Crp.html",
            verifier: W.ChordVerifier,
            methods: [
                W.same("Crw"),
            ])

        add("taperp", UnitRatio.unity,
            tooltip: "Wing panel tip-to-root chord taper ratio.",
            symbol: "taperp", help: "taperp.html",
            verifier: W.taperVerifier,
            methods: [
                W.same("taperw"),
            ])

        add("MACp", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing panel mean geometric chord length.",
            symbol: "Cbarp", help: "Cbarp.html",
            verifier: W.ChordVerifier,
            methods: [
                W.same("MACw"),
            ])

        add("EtaMACp", UnitRatio.unity,
            tooltip: "Wing panel fractional spanwise location of mean geometric chord.",
            symbol: "etaMACp", help: "etaMACp.html",
            verifier: W.EtaMACVerifier,
            methods: [
                W.same("EtaMACw"),
            ])

        add("yMACp", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing panel spanwise location of mean geometric chord.",
            symbol: "yMACp", help: "yMACp.html",
            verifier: W.yMACVerifier,
            methods: [
                W.same("yMACw"),
            ])

        add("xMACp", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing panel mean geometric chord leading edge location.",
            symbol: "xMACp", help: "xMACp.html",
            methods: [
                W.same("xMACw"),
            ])

        add("xMAC4p", UnitLength.feet, units: lengthUnits,
            tooltip: "Wing panel mean geometric chord quarter chord location.",
            symbol: "xMAC4p", help: "xMAC4p.html",
            methods: [
                W.same("xMAC4w"),
            ])

        // Have each parameter link up with the parameters it depends on.
        try db.linkAll()

        // Values tied directly to each other: entering one releases the other.
        for label in ["b", "AR", "S", "Cr", "taper", "MAC", "EtaMAC", "yMAC", "xMAC", "xMAC4"] {
            Param.makeEquivalent([db[label + "w"]!, db[label + "p"]!])
        }
        return db
    }
}
