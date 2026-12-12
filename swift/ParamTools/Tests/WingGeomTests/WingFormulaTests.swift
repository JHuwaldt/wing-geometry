import XCTest
import ParamTools
@testable import WingGeom

/// Checks every ported formula directly against one hand-worked wing:
///   b = 10, Cr = 2, Ct = 1  =>  taper = 1/2, S = 15, AR = 20/3,
///   Cbar = 14/9, etaMAC = 4/9, yMAC = 20/9,
///   sweepLE = 30°, and with (1−taper)/(1+taper)/AR = 1/20:
///   tan(sweep4) = tan(LE) − 1/20,  tan(sweepTE) = tan(LE) − 4/20.
final class WingFormulaTests: XCTestCase {

    private let b = 10.0, Cr = 2.0, Ct = 1.0, S = 15.0, taper = 0.5
    private let AR = 20.0 / 3.0, Cbar = 14.0 / 9.0, eta = 4.0 / 9.0, yMAC = 20.0 / 9.0
    private let LE = 30.0 * Double.pi / 180

    private var sweep4: Double { atan(tan(LE) - 0.05) }
    private var sweepTE: Double { atan(tan(LE) - 0.20) }
    private var xMAC: Double { yMAC * tan(LE) }

    private func len(_ x: Double) -> Quantity { .length(x) }
    private func ratio(_ x: Double) -> Quantity { .ratio(x) }
    private func ang(_ x: Double) -> Quantity { .angle(x) }
    private func area(_ x: Double) -> Quantity { .area(x) }

    private func check(_ name: String, _ method: ClosureParamMethod, _ inputs: [Quantity],
                       expect: Quantity, file: StaticString = #filePath, line: UInt = #line) throws {
        let out = try method.calc(inputs)
        XCTAssertEqual(try out.checked(expect.unit), expect.value, accuracy: 1e-9, name, file: file, line: line)
    }

    func testEveryFormulaAgreesWithTheWorkedExample() throws {
        typealias W = WingMethods

        try check("AR b,Cr,Ct", W.ARfn_b_Cr_Ct("b", "Cr", "Ct"), [len(b), len(Cr), len(Ct)], expect: ratio(AR))
        try check("AR b,S", W.ARfn_b_S("b", "S"), [len(b), area(S)], expect: ratio(AR))
        try check("AR LE,4,taper", W.ARfn_sweepLE_sweep4_taper("a", "b", "c"),
                  [ang(LE), ang(sweep4), ratio(taper)], expect: ratio(AR))
        try check("AR LE,TE,taper", W.ARfn_sweepLE_sweepTE_taper("a", "b", "c"),
                  [ang(LE), ang(sweepTE), ratio(taper)], expect: ratio(AR))

        try check("b AR,Cr,Ct", W.bfn_AR_Cr_Ct("a", "b", "c"), [ratio(AR), len(Cr), len(Ct)], expect: len(b))
        try check("b S,AR", W.bfn_S_AR("a", "b"), [area(S), ratio(AR)], expect: len(b))
        try check("b S,Cr,Ct", W.bfn_S_Cr_Ct("a", "b", "c"), [area(S), len(Cr), len(Ct)], expect: len(b))
        try check("b yMAC,eta", W.bfn_yMAC_etaMAC("a", "b"), [len(yMAC), ratio(eta)], expect: len(b))

        try check("S b,AR", W.Sfn_b_AR("a", "b"), [len(b), ratio(AR)], expect: area(S))
        try check("S b,Cr,Ct", W.Sfn_b_Cr_Ct("a", "b", "c"), [len(b), len(Cr), len(Ct)], expect: area(S))

        try check("Cr Cbar,taper", W.Crfn_Cbar_taper("a", "b"), [len(Cbar), ratio(taper)], expect: len(Cr))
        try check("Cr S,b,Ct", W.Crfn_S_b_Ct("a", "b", "c"), [area(S), len(b), len(Ct)], expect: len(Cr))
        try check("Cr S,b,taper", W.Crfn_S_b_taper("a", "b", "c"), [area(S), len(b), ratio(taper)], expect: len(Cr))
        try check("Cr taper,Ct", W.Crfn_taper_Ct("a", "b"), [ratio(taper), len(Ct)], expect: len(Cr))

        try check("Ct S,b,Cr", W.Ctfn_S_b_Cr("a", "b", "c"), [area(S), len(b), len(Cr)], expect: len(Ct))
        try check("Ct taper,Cr", W.Ctfn_taper_Cr("a", "b"), [ratio(taper), len(Cr)], expect: len(Ct))

        try check("Cbar Cr,taper", W.Cbarfn_Cr_taper("a", "b"), [len(Cr), ratio(taper)], expect: len(Cbar))
        try check("eta taper", W.etaMACfn_taper("a"), [ratio(taper)], expect: ratio(eta))
        try check("eta yMAC,b", W.etaMACfn_yMAC_b("a", "b"), [len(yMAC), len(b)], expect: ratio(eta))

        try check("sweep4 LE,AR,taper", W.sweep4fn_sweepLE_AR_taper("a", "b", "c"),
                  [ang(LE), ratio(AR), ratio(taper)], expect: ang(sweep4))
        try check("LE sweep4,AR,taper", W.sweepLEfn_sweep4_AR_taper("a", "b", "c"),
                  [ang(sweep4), ratio(AR), ratio(taper)], expect: ang(LE))
        try check("LE TE,AR,taper", W.sweepLEfn_sweepTE_AR_taper("a", "b", "c"),
                  [ang(sweepTE), ratio(AR), ratio(taper)], expect: ang(LE))
        try check("LE xMAC,yMAC", W.sweepLEfn_xMAC_yMAC("a", "b"), [len(xMAC), len(yMAC)], expect: ang(LE))
        try check("TE LE,AR,taper", W.sweepTEfn_sweepLE_AR_taper("a", "b", "c"),
                  [ang(LE), ratio(AR), ratio(taper)], expect: ang(sweepTE))
    }

    func testInputsInOtherUnitsGiveTheSameAnswers() throws {
        typealias W = WingMethods
        let feet = Quantity(value: 10 / 0.3048, unit: UnitLength.feet)             // 10 m
        let sqFt = Quantity(value: 15 * 10.76391041671, unit: UnitArea.squareFeet) // 15 m²
        let deg30 = Quantity(value: 30, unit: UnitAngle.degrees)
        let percent = Quantity(value: 100.0 * 4.0 / 9.0, unit: UnitRatio.percent)

        try check("b S(ft²),AR", W.bfn_S_AR("a", "b"), [sqFt, ratio(AR)], expect: len(b))
        try check("eta in percent", W.bfn_yMAC_etaMAC("a", "b"), [len(yMAC), percent], expect: len(b))
        try check("sweep4 LE in degrees", W.sweep4fn_sweepLE_AR_taper("a", "b", "c"),
                  [deg30, ratio(AR), ratio(taper)], expect: ang(sweep4))
        try check("eta yMAC,b in feet", W.etaMACfn_yMAC_b("a", "b"), [len(yMAC), feet], expect: ratio(eta))
    }

    func testXMACOverYMACIsUnitSafeUnlikeTheJava() throws {
        let xFeet = Quantity(value: xMAC / 0.3048, unit: UnitLength.feet)
        try check("LE xMAC(ft),yMAC(m)", WingMethods.sweepLEfn_xMAC_yMAC("a", "b"),
                  [xFeet, len(yMAC)], expect: ang(LE))
    }

    func testTaperAndMACPositionFormulas() throws {
        typealias W = WingMethods
        let xMAC4 = xMAC + Cbar / 4

        try check("taper Cr,Ct", W.taperfn_Cr_Ct("a", "b"), [len(Cr), len(Ct)], expect: ratio(taper))
        try check("taper Cr,Cbar", W.taperfn_Cr_Cbar("a", "b"), [len(Cr), len(Cbar)], expect: ratio(taper))
        try check("taper eta", W.taperfn_etaMAC("a"), [ratio(eta)], expect: ratio(taper))
        try check("taper LE,4,AR", W.taperfn_swpLE_swp4_AR("a", "b", "c"),
                  [ang(LE), ang(sweep4), ratio(AR)], expect: ratio(taper))
        try check("taper LE,TE,AR", W.taperfn_swpLE_swpTE_AR("a", "b", "c"),
                  [ang(LE), ang(sweepTE), ratio(AR)], expect: ratio(taper))

        try check("xMAC4 xMAC,Cbar", W.xMAC4fn_xMAC_Cbar("a", "b"), [len(xMAC), len(Cbar)], expect: len(xMAC4))
        try check("xMAC xMAC4,Cbar", W.xMACfn_xMAC4_Cbar("a", "b"), [len(xMAC4), len(Cbar)], expect: len(xMAC))
        try check("xMAC yMAC,LE", W.xMACfn_yMAC_sweepLE("a", "b"), [len(yMAC), ang(LE)], expect: len(xMAC))
        try check("yMAC eta,b", W.yMACfn_etaMAC_b("a", "b"), [ratio(eta), len(b)], expect: len(yMAC))
        try check("yMAC xMAC,LE", W.yMACfn_xMAC_sweepLE("a", "b"), [len(xMAC), ang(LE)], expect: len(yMAC))
    }

    func testImpossibleMeanChordGivesNaNInsteadOfCrashing() throws {
        // A mean chord shorter than 2/3 of the root chord cannot exist.
        let out = try WingMethods.taperfn_Cr_Cbar("a", "b").calc([len(2), len(1)])
        XCTAssertTrue(out.value.isNaN)
    }
}
