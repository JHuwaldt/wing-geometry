import Foundation
import ParamTools

/// Wing-geometry calculation methods and verifiers.
///
/// Each function replaces one Java `ParamMethod` class (same name, so the two are easy to
/// compare) and takes the *labels* of the parameters it reads, in the same order as the Java
/// constructors. Inside each formula, inputs are converted to SI (m, m², rad, ratio), so the
/// user's choice of display units never matters. Java's `Parameter` arithmetic did that
/// bookkeeping for you.
///
/// Write `try` once at the front of an expression: it covers every unit-checked read inside it.
public enum WingMethods {

    // MARK: Aspect ratio (AR)

    /// AR = 2·b / (Cr + Ct)
    public static func ARfn_b_Cr_Ct(_ b: String, _ Cr: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [b, Cr, Ct]) { q in
            try .ratio(2 * q[0].meters / (q[1].meters + q[2].meters))
        }
    }

    /// AR = b² / S
    public static func ARfn_b_S(_ b: String, _ S: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [b, S]) { q in
            try .ratio(q[0].meters * q[0].meters / q[1].squareMeters)
        }
    }

    /// AR = (1 − taper) / (1 + taper) / (tan(sweepLE) − tan(sweep4))
    public static func ARfn_sweepLE_sweep4_taper(_ sweepLE: String, _ sweep4: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepLE, sweep4, taper]) { q in
            let (le, c4, t) = try (q[0].radians, q[1].radians, q[2].dimensionless)
            return .ratio((1 - t) / (1 + t) / (tan(le) - tan(c4)))
        }
    }

    /// AR = 4·(1 − taper) / (1 + taper) / (tan(sweepLE) − tan(sweepTE))
    public static func ARfn_sweepLE_sweepTE_taper(_ sweepLE: String, _ sweepTE: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepLE, sweepTE, taper]) { q in
            let (le, te, t) = try (q[0].radians, q[1].radians, q[2].dimensionless)
            return .ratio(4 * (1 - t) / (1 + t) / (tan(le) - tan(te)))
        }
    }

    // MARK: Span (b)

    /// b = ½ · AR · (Cr + Ct)
    public static func bfn_AR_Cr_Ct(_ AR: String, _ Cr: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [AR, Cr, Ct]) { q in
            try .length(0.5 * q[0].dimensionless * (q[1].meters + q[2].meters))
        }
    }

    /// b = √(S · AR)
    public static func bfn_S_AR(_ S: String, _ AR: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [S, AR]) { q in
            try .length((q[0].squareMeters * q[1].dimensionless).squareRoot())
        }
    }

    /// b = 2·S / (Cr + Ct)
    public static func bfn_S_Cr_Ct(_ S: String, _ Cr: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [S, Cr, Ct]) { q in
            try .length(2 * q[0].squareMeters / (q[1].meters + q[2].meters))
        }
    }

    /// b = 2·yMAC / etaMAC   (etaMAC may be shown as a fraction or as a percent; both work)
    public static func bfn_yMAC_etaMAC(_ yMAC: String, _ etaMAC: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [yMAC, etaMAC]) { q in
            try .length(2 * q[0].meters / q[1].dimensionless)
        }
    }

    // MARK: Planform area (S)

    /// S = b² / AR
    public static func Sfn_b_AR(_ b: String, _ AR: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [b, AR]) { q in
            try .area(q[0].meters * q[0].meters / q[1].dimensionless)
        }
    }

    /// S = ½ · b · (Cr + Ct)
    public static func Sfn_b_Cr_Ct(_ b: String, _ Cr: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [b, Cr, Ct]) { q in
            try .area(0.5 * q[0].meters * (q[1].meters + q[2].meters))
        }
    }

    // MARK: Root chord (Cr)

    /// Cr = 3/2 · Cbar · (1 + taper) / (1 + taper + taper²)
    public static func Crfn_Cbar_taper(_ Cbar: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [Cbar, taper]) { q in
            let t = try q[1].dimensionless
            return try .length(1.5 * q[0].meters * (1 + t) / (1 + t + t * t))
        }
    }

    /// Cr = 2·S / b − Ct
    public static func Crfn_S_b_Ct(_ S: String, _ b: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [S, b, Ct]) { q in
            try .length(2 * q[0].squareMeters / q[1].meters - q[2].meters)
        }
    }

    /// Cr = 2·S / b / (1 + taper)
    public static func Crfn_S_b_taper(_ S: String, _ b: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [S, b, taper]) { q in
            try .length(2 * q[0].squareMeters / q[1].meters / (1 + q[2].dimensionless))
        }
    }

    /// Cr = Ct / taper
    public static func Crfn_taper_Ct(_ taper: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [taper, Ct]) { q in
            try .length(q[1].meters / q[0].dimensionless)
        }
    }

    // MARK: Tip chord (Ct)

    /// Ct = 2·S / b − Cr
    public static func Ctfn_S_b_Cr(_ S: String, _ b: String, _ Cr: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [S, b, Cr]) { q in
            try .length(2 * q[0].squareMeters / q[1].meters - q[2].meters)
        }
    }

    /// Ct = Cr · taper
    public static func Ctfn_taper_Cr(_ taper: String, _ Cr: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [taper, Cr]) { q in
            try .length(q[1].meters * q[0].dimensionless)
        }
    }

    // MARK: Mean aerodynamic chord (Cbar) and its spanwise location (etaMAC)

    /// Cbar = 2/3 · Cr · (1 + taper + taper²) / (1 + taper)
    public static func Cbarfn_Cr_taper(_ Cr: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [Cr, taper]) { q in
            let t = try q[1].dimensionless
            return try .length(2.0 / 3.0 * q[0].meters * (1 + t + t * t) / (1 + t))
        }
    }

    /// etaMAC = (1 + 2·taper) / (1 + taper) / 3
    public static func etaMACfn_taper(_ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [taper]) { q in
            let t = try q[0].dimensionless
            return .ratio((1 + 2 * t) / (1 + t) / 3.0)
        }
    }

    /// etaMAC = 2·yMAC / b
    public static func etaMACfn_yMAC_b(_ yMAC: String, _ b: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [yMAC, b]) { q in
            try .ratio(2 * q[0].meters / q[1].meters)
        }
    }

    // MARK: Sweep angles

    /// sweep4 = atan( tan(sweepLE) − (1 − taper) / (1 + taper) / AR )
    public static func sweep4fn_sweepLE_AR_taper(_ sweepLE: String, _ AR: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepLE, AR, taper]) { q in
            let (le, ar, t) = try (q[0].radians, q[1].dimensionless, q[2].dimensionless)
            return .angle(atan(tan(le) - (1 - t) / (1 + t) / ar))
        }
    }

    /// sweepLE = atan( tan(sweep4) + (1 − taper) / (1 + taper) / AR )
    public static func sweepLEfn_sweep4_AR_taper(_ sweep4: String, _ AR: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweep4, AR, taper]) { q in
            let (c4, ar, t) = try (q[0].radians, q[1].dimensionless, q[2].dimensionless)
            return .angle(atan(tan(c4) + (1 - t) / (1 + t) / ar))
        }
    }

    /// sweepLE = atan( tan(sweepTE) + 4 / AR · (1 − taper) / (1 + taper) )
    public static func sweepLEfn_sweepTE_AR_taper(_ sweepTE: String, _ AR: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepTE, AR, taper]) { q in
            let (te, ar, t) = try (q[0].radians, q[1].dimensionless, q[2].dimensionless)
            return .angle(atan(tan(te) + 4 / ar * (1 - t) / (1 + t)))
        }
    }

    /// sweepLE = atan( xMAC / yMAC )
    /// Java divided the raw numbers, so xMAC in feet with yMAC in meters gave a wrong angle.
    /// Here both are converted to meters first.
    public static func sweepLEfn_xMAC_yMAC(_ xMAC: String, _ yMAC: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [xMAC, yMAC]) { q in
            try .angle(atan(q[0].meters / q[1].meters))
        }
    }

    /// sweepTE = atan( tan(sweepLE) − 4 / AR · (1 − taper) / (1 + taper) )
    public static func sweepTEfn_sweepLE_AR_taper(_ sweepLE: String, _ AR: String, _ taper: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepLE, AR, taper]) { q in
            let (le, ar, t) = try (q[0].radians, q[1].dimensionless, q[2].dimensionless)
            return .angle(atan(tan(le) - 4 / ar * (1 - t) / (1 + t)))
        }
    }

    // MARK: Taper ratio

    /// taper = Ct / Cr
    public static func taperfn_Cr_Ct(_ Cr: String, _ Ct: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [Cr, Ct]) { q in
            try .ratio(q[1].meters / q[0].meters)
        }
    }

    /// taper = (3·Cbar − 2·Cr + √(3·(Cbar + 2·Cr)·(3·Cbar − 2·Cr))) / (4·Cr)
    /// A mean chord shorter than 2/3 of the root chord can't exist; the square root is then NaN
    /// and the engine leaves the parameter undefined.
    public static func taperfn_Cr_Cbar(_ Cr: String, _ Cbar: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [Cr, Cbar]) { q in
            let (cr, cbar) = try (q[0].meters, q[1].meters)
            let root = (3 * (cbar + 2 * cr) * (3 * cbar - 2 * cr)).squareRoot()
            return .ratio((3 * cbar - 2 * cr + root) * 0.25 / cr)
        }
    }

    /// taper = (3·etaMAC − 1) / (2 − 3·etaMAC)
    public static func taperfn_etaMAC(_ etaMAC: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [etaMAC]) { q in
            let eta = try q[0].dimensionless
            return .ratio((3 * eta - 1) / (2 - 3 * eta))
        }
    }

    /// taper = (1 − AR·(tan(sweepLE) − tan(sweep4))) / (1 + AR·(tan(sweepLE) − tan(sweep4)))
    public static func taperfn_swpLE_swp4_AR(_ sweepLE: String, _ sweep4: String, _ AR: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepLE, sweep4, AR]) { q in
            let (le, c4, ar) = try (q[0].radians, q[1].radians, q[2].dimensionless)
            let temp = tan(le) - tan(c4)
            return .ratio((1 - ar * temp) / (1 + ar * temp))
        }
    }

    /// taper = (4 − AR·(tan(sweepLE) − tan(sweepTE))) / (4 + AR·(tan(sweepLE) − tan(sweepTE)))
    public static func taperfn_swpLE_swpTE_AR(_ sweepLE: String, _ sweepTE: String, _ AR: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [sweepLE, sweepTE, AR]) { q in
            let (le, te, ar) = try (q[0].radians, q[1].radians, q[2].dimensionless)
            let temp = tan(le) - tan(te)
            return .ratio((4 - ar * temp) / (4 + ar * temp))
        }
    }

    // MARK: MAC position (xMAC longitudinal, yMAC spanwise, xMAC4 = quarter-MAC longitudinal)

    /// xMAC4 = xMAC + Cbar / 4
    public static func xMAC4fn_xMAC_Cbar(_ xMAC: String, _ Cbar: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [xMAC, Cbar]) { q in
            try .length(q[0].meters + q[1].meters / 4)
        }
    }

    /// xMAC = xMAC4 − Cbar / 4
    public static func xMACfn_xMAC4_Cbar(_ xMAC4: String, _ Cbar: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [xMAC4, Cbar]) { q in
            try .length(q[0].meters - q[1].meters / 4)
        }
    }

    /// xMAC = yMAC · tan(sweepLE)
    public static func xMACfn_yMAC_sweepLE(_ yMAC: String, _ sweepLE: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [yMAC, sweepLE]) { q in
            try .length(q[0].meters * tan(q[1].radians))
        }
    }

    /// yMAC = etaMAC · b / 2
    public static func yMACfn_etaMAC_b(_ etaMAC: String, _ b: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [etaMAC, b]) { q in
            try .length(q[0].dimensionless * q[1].meters / 2)
        }
    }

    /// yMAC = xMAC / tan(sweepLE)
    public static func yMACfn_xMAC_sweepLE(_ xMAC: String, _ sweepLE: String) -> ClosureParamMethod {
        ClosureParamMethod(inputs: [xMAC, sweepLE]) { q in
            try .length(q[0].meters / tan(q[1].radians))
        }
    }

    // MARK: Verifiers
    //
    // Java showed a dialog from inside the verifier. These just return the correction and a
    // message; `Param.enter` hands the message back and the view presents it.
    // "Replace with 1" corrections keep the unit the user was working in, as the Java did.

    /// Span must be > 0; otherwise it becomes 1.
    public static let bVerifier: ParamVerifier = { q in
        guard q.value <= 0 else { return .valid }
        return .corrected(Quantity(value: 1, unit: q.unit),
                          message: "Span must be a non-zero positive number!")
    }

    /// Area must be > 0; otherwise it becomes 1.
    public static let SVerifier: ParamVerifier = { q in
        guard q.value <= 0 else { return .valid }
        return .corrected(Quantity(value: 1, unit: q.unit),
                          message: "Area must be a non-zero positive number!")
    }

    /// Aspect ratio must be > 0; otherwise it becomes 1.
    /// (The Java tested `< 0`, which let 0 through despite its "non-zero positive" message;
    /// this tests `<= 0`, which is what the message says.)
    public static let ARVerifier: ParamVerifier = { q in
        guard q.value <= 0 else { return .valid }
        return .corrected(Quantity(value: 1, unit: q.unit),
                          message: "Aspect Ratio must be a non-zero positive number!")
    }

    /// Chord lengths must not be negative; otherwise they become 1.
    /// NOTE: also `< 0` in Java, so 0 is accepted. That is useful for a tip chord (a pointed,
    /// delta-style tip) even though the message says "non-zero positive".
    public static let ChordVerifier: ParamVerifier = { q in
        guard q.value < 0 else { return .valid }
        return .corrected(Quantity(value: 1, unit: q.unit),
                          message: "Chord length's can't be negative!")
    }

    /// etaMAC must lie between 1/3 and 2/3 (the range any taper ratio can produce).
    /// Compares in plain ratio terms, so it also behaves if etaMAC is shown as a percent
    /// (Java compared the raw number, which would misfire in percent).
    public static let EtaMACVerifier: ParamVerifier = { q in
        guard let x = try? q.dimensionless else { return .valid }
        if x < 1.0 / 3.0 {
            return .corrected(.ratio(1.0 / 3.0),
                              message: "Spanwise Location of the MAC must be greater than 1/3.")
        }
        if x > 2.0 / 3.0 {
            return .corrected(.ratio(2.0 / 3.0),
                              message: "Spanwise Location of the MAC must be less than 2/3.")
        }
        return .valid
    }

    /// Taper ratio must not be negative; otherwise it becomes 0 (not 1, unlike the others).
    /// NOTE: Java tests `< 0`, so 0 itself is accepted. That is right for a delta wing (pointed
    /// tip) even though the message says "positive".
    public static let taperVerifier: ParamVerifier = { q in
        guard q.value < 0 else { return .valid }
        return .corrected(Quantity(value: 0, unit: q.unit),
                          message: "Taper ratio must be a positive number!")
    }

    /// Spanwise MAC location must be > 0; otherwise it becomes 1.
    public static let yMACVerifier: ParamVerifier = { q in
        guard q.value <= 0 else { return .valid }
        return .corrected(Quantity(value: 1, unit: q.unit),
                          message: "Spanwise Location of the MAC must be greater than zero!")
    }
}
