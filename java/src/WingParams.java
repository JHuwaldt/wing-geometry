/*
 *   WingParams - Builds the network of wing geometry parameters.
 *
 *   Copyright (C) 2000-2026 by Joseph A. Huwaldt
 *   All rights reserved.
 *
 *   This library is free software; you can redistribute it and/or
 *   modify it under the terms of the GNU Lesser General Public
 *   License as published by the Free Software Foundation; either
 *   version 2.1 of the License, or (at your option) any later version.
 *
 *   This library is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *   Library General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *  Or visit:  http://www.gnu.org/licenses/lgpl.html
 */

import jahuwaldt.js.ParamTools.*;
import jahuwaldt.js.pmethods.winggeom.*;
import jahuwaldt.util.GeneralFormat;
import jahuwaldt.util.HelpSystem;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Observer;
import java.util.ResourceBundle;
import javax.measure.quantity.Area;
import javax.measure.quantity.Dimensionless;
import javax.measure.unit.NonSI;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;
import javax.swing.Icon;

/**
 * Builds the wing geometry parameters and the methods that link them. There are three
 * sets of parameters, one for each tab of the window:
 * <ul>
 * <li>the full trapezoidal wing (labels ending in "w"),</li>
 * <li>the wing exposed outside a fuselage of width Wf (labels ending in "e"), and</li>
 * <li>a single wing panel, which is half of the full wing (labels ending in "p").</li>
 * </ul>
 * Methods connect the sets in both directions, so a value entered in any one of them is
 * used by the others.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
final class WingParams {

    /**
     * Supplies the help for a parameter.
     */
    interface HelpSource {

        HelpSystem getHelp(String fileName) throws IOException;
    }

    /**
     * Full wing parameter labels in the order they are displayed.
     */
    static final List<String> FULL_LABELS = Collections.unmodifiableList(Arrays.asList(
            "bw", "ARw", "Sw", "Crw", "Ctw", "taperw", "SweepLEw", "Sweep1/4cw", "SweepTEw",
            "MACw", "EtaMACw", "yMACw", "xMACw", "xMAC4w"));

    /**
     * Exposed wing parameter labels in the order they are displayed.
     */
    static final List<String> EXPOSED_LABELS = Collections.unmodifiableList(Arrays.asList(
            "Wf", "be/2", "ARe", "Se", "Cb", "Cte", "tapere", "SweepLEe", "Sweep1/4ce", "SweepTEe",
            "MACe", "EtaMACe", "yMACe", "xMACe", "xMAC4e", "xLEb", "xTEb"));

    /**
     * Wing panel parameter labels in the order they are displayed.
     */
    static final List<String> PANEL_LABELS = Collections.unmodifiableList(Arrays.asList(
            "bp", "ARp", "Sp", "Crp", "Ctp", "taperp", "SweepLEp", "Sweep1/4cp", "SweepTEp",
            "MACp", "EtaMACp", "yMACp", "xMACp", "xMAC4p"));

    private static final Unit<?>[] AREA_UNITS = {
        NonSI.SQUARE_FOOT,
        NonSI.SQUARE_INCH,
        SI.METRE.times(SI.METRE).asType(Area.class),
        SI.CENTIMETER.times(SI.CENTIMETER).asType(Area.class)};
    private static final Unit<?>[] LENGTH_UNITS = {NonSI.FOOT, NonSI.INCH, SI.METER, SI.CENTIMETER};
    private static final Unit<?>[] ANGLE_UNITS = {NonSI.DEGREE_ANGLE, SI.RADIAN};

    private final ParamDatabase _pdb;
    private final ResourceBundle _resBundle;
    private final Observer _observer;
    private final URL _helpIconURL;
    private final HelpSource _help;
    private final GeneralFormat _nf = new GeneralFormat();

    private WingParams(ParamDatabase pdb, ResourceBundle resBundle, Observer observer,
            URL helpIconURL, HelpSource help) {
        _pdb = pdb;
        _resBundle = resBundle;
        _observer = observer;
        _helpIconURL = helpIconURL;
        _help = help;
    }

    /**
     * Create all the parameters, store them in the database and link them together.
     *
     * @param pdb         The database to store the parameters in.
     * @param resBundle   Resources containing the parameter descriptions.
     * @param observer    Notified when any parameter changes. May be null.
     * @param helpIconURL The image used for the help buttons. May be null.
     * @param help        Supplies the help pages. May be null if helpIconURL is null.
     * @throws Exception if a help page could not be found or the parameters not linked.
     */
    static void build(ParamDatabase pdb, ResourceBundle resBundle, Observer observer,
            URL helpIconURL, HelpSource help) throws Exception {
        WingParams p = new WingParams(pdb, resBundle, observer, helpIconURL, help);
        p.fullWing();
        p.exposedWing();
        p.wingPanel();
        AutoParam.linkAllParams(pdb);
        p.tieEquivalents();
    }

    //-----------------------------------------------------------------------------
    //  Helpers that create one parameter of each type.
    private AutoParam add(String label, String descKey, Icon symbol, Unit<?> units, Unit<?>[] availUnits,
            ParamVerifier verifier, String helpFile, ParamMethod<?>... methods) throws IOException {
        AutoParamInputs inputs = new AutoParamInputs();
        inputs.theDatabase = _pdb;
        inputs.label = label;
        inputs.desc = _resBundle.getString(descKey);
        inputs.symbolIcon = symbol;
        inputs.theUnits = units;
        inputs.availUnits = availUnits;
        inputs.verifierMethod = verifier;

        //  Creating the object stores it in the database.
        AutoParam param = new AutoParam(inputs);
        param.setNumberFormat(_nf);
        if (_helpIconURL != null)
            param.setHelp(_helpIconURL, _help.getHelp(helpFile));
        for (ParamMethod<?> method : methods)
            param.addMethod(method);
        if (_observer != null)
            param.addObserver(_observer);
        return param;
    }

    private void length(String label, String descKey, Icon symbol, ParamVerifier verifier,
            String helpFile, ParamMethod<?>... methods) throws IOException {
        add(label, descKey, symbol, NonSI.FOOT, LENGTH_UNITS, verifier, helpFile, methods);
    }

    private void area(String label, String descKey, Icon symbol, String helpFile,
            ParamMethod<?>... methods) throws IOException {
        add(label, descKey, symbol, NonSI.SQUARE_FOOT, AREA_UNITS, new SVerifier(), helpFile, methods);
    }

    private void ratio(String label, String descKey, Icon symbol, ParamVerifier verifier,
            String helpFile, ParamMethod<?>... methods) throws IOException {
        add(label, descKey, symbol, Dimensionless.UNIT, null, verifier, helpFile, methods);
    }

    private void angle(String label, String descKey, Icon symbol, String helpFile,
            ParamMethod<?>... methods) throws IOException {
        add(label, descKey, symbol, NonSI.DEGREE_ANGLE, ANGLE_UNITS, null, helpFile, methods);
    }

    private static SymbolIcon symbol(String symbol, String subscript) {
        return new SymbolIcon(symbol, subscript);
    }

    private static SymbolIcon sweepSymbol(String subscript) {
        return new SymbolIcon("Λ", subscript, true);
    }

    private static ParamMethod<?> same(String label) {
        return new ScaleFn<>(1, label);
    }

    private static ParamMethod<?> twice(String label) {
        return new ScaleFn<>(2, label);
    }

    private static ParamMethod<?> half(String label) {
        return new ScaleFn<>(0.5, label);
    }

    //  Wraps a method that takes a full span, given the semi-span as the specified input.
    private static ParamMethod<?> semiSpanInput(ParamMethod<?> method) {
        return new ScaledMethod<>(method, 1, 2);
    }

    //  Wraps a method that calculates a full span, so that it calculates a semi-span.
    private static ParamMethod<?> semiSpanResult(ParamMethod<?> method) {
        return new ScaledMethod<>(method, 0.5);
    }

    //-----------------------------------------------------------------------------
    private void fullWing() throws IOException {
        length("bw", "bwToolTip", symbol("b", "w"), new bVerifier(), "bw.html",
                new bfn_S_AR("Sw", "ARw"),
                new bfn_S_Cr_Ct("Sw", "Crw", "Ctw"),
                new bfn_AR_Cr_Ct("ARw", "Crw", "Ctw"),
                new bfn_yMAC_etaMAC("yMACw", "EtaMACw"),
                twice("bp"),
                new bfn_bExpHalf_W("be/2", "Wf"));

        ratio("ARw", "ARwToolTip", symbol("AR", "w"), new ARVerifier(), "ARw.html",
                new ARfn_b_S("bw", "Sw"),
                new ARfn_b_Cr_Ct("bw", "Crw", "Ctw"),
                new ARfn_sweepLE_sweep4_taper("SweepLEw", "Sweep1/4cw", "taperw"),
                new ARfn_sweepLE_sweepTE_taper("SweepLEw", "SweepTEw", "taperw"),
                twice("ARp"));

        area("Sw", "SwToolTip", symbol("S", "w"), "Sw.html",
                new Sfn_b_AR("bw", "ARw"),
                new Sfn_b_Cr_Ct("bw", "Crw", "Ctw"),
                twice("Sp"));

        length("Crw", "CrwToolTip", symbol("c", "Rw"), new ChordVerifier(), "Crw.html",
                new Crfn_S_b_Ct("Sw", "bw", "Ctw"),
                new Crfn_taper_Ct("taperw", "Ctw"),
                new Crfn_S_b_taper("Sw", "bw", "taperw"),
                new Crfn_Cbar_taper("MACw", "taperw"),
                same("Crp"),
                new Crfn_Cb_Ct_bExpHalf_W("Cb", "Cte", "be/2", "Wf"));

        length("Ctw", "CtwToolTip", symbol("c", "Tw"), new ChordVerifier(), "Ctw.html",
                new Ctfn_S_b_Cr("Sw", "bw", "Crw"),
                new Ctfn_taper_Cr("taperw", "Crw"),
                same("Ctp"),
                same("Cte"));

        ratio("taperw", "taperwToolTip", symbol("λ", "w"), new taperVerifier(), "taperw.html",
                new taperfn_Cr_Ct("Crw", "Ctw"),
                new taperfn_Cr_Cbar("Crw", "MACw"),
                new taperfn_etaMAC("EtaMACw"),
                new taperfn_swpLE_swp4_AR("SweepLEw", "Sweep1/4cw", "ARw"),
                new taperfn_swpLE_swpTE_AR("SweepLEw", "SweepTEw", "ARw"),
                same("taperp"));

        length("MACw", "MACwToolTip", symbol("c̄", "w"), new ChordVerifier(), "Cbarw.html",
                new Cbarfn_Cr_taper("Crw", "taperw"),
                same("MACp"));

        ratio("EtaMACw", "EtaMACwToolTip", symbol("η", "c̄w"), new EtaMACVerifier(), "etaMACw.html",
                new etaMACfn_taper("taperw"),
                new etaMACfn_yMAC_b("yMACw", "bw"),
                same("EtaMACp"));

        length("yMACw", "yMACwToolTip", symbol("y", "c̄w"), new yMACVerifier(), "yMACw.html",
                new yMACfn_etaMAC_b("EtaMACw", "bw"),
                new yMACfn_xMAC_sweepLE("xMACw", "SweepLEw"),
                same("yMACp"));

        length("xMACw", "xMACwToolTip", symbol("x", "c̄w"), null, "xMACw.html",
                new xMACfn_yMAC_sweepLE("yMACw", "SweepLEw"),
                new xMACfn_xMAC4_Cbar("xMAC4w", "MACw"),
                same("xMACp"));

        length("xMAC4w", "xMAC4wToolTip", symbol("x", "c̄/4w"), null, "xMAC4w.html",
                new xMAC4fn_xMAC_Cbar("xMACw", "MACw"),
                same("xMAC4p"));

        angle("SweepLEw", "SweepLEwToolTip", sweepSymbol("LEw"), "sweepLEw.html",
                new sweepLEfn_sweep4_AR_taper("Sweep1/4cw", "ARw", "taperw"),
                new sweepLEfn_sweepTE_AR_taper("SweepTEw", "ARw", "taperw"),
                new sweepLEfn_xMAC_yMAC("xMACw", "yMACw"),
                same("SweepLEp"),
                same("SweepLEe"));

        angle("Sweep1/4cw", "Sweep4cwToolTip", sweepSymbol("c̄/4w"), "sweep4w.html",
                new sweep4fn_sweepLE_AR_taper("SweepLEw", "ARw", "taperw"),
                same("Sweep1/4cp"),
                same("Sweep1/4ce"));

        angle("SweepTEw", "SweepTEwToolTip", sweepSymbol("TEw"), "sweepTEw.html",
                new sweepTEfn_sweepLE_AR_taper("SweepLEw", "ARw", "taperw"),
                same("SweepTEp"),
                same("SweepTEe"));
    }

    //-----------------------------------------------------------------------------
    //  The exposed wing is a trapezoid with root chord Cb at the side of the body.
    //  It shows the semi-span, so formulas written for a full span are wrapped.
    private void exposedWing() throws IOException {
        length("Wf", "WfToolTip", symbol("W", "f"), new WfVerifier(), "Wf.html",
                new Wffn_b_bExpHalf("bw", "be/2"),
                new Wffn_xLEb_sweepLE("xLEb", "SweepLEe"));

        length("be/2", "beToolTip", new SymbolIcon("b", "e", "/2"), new bVerifier(), "be.html",
                new bExpHalffn_b_W("bw", "Wf"),
                semiSpanResult(new bfn_S_AR("Se", "ARe")),
                semiSpanResult(new bfn_S_Cr_Ct("Se", "Cb", "Cte")),
                semiSpanResult(new bfn_AR_Cr_Ct("ARe", "Cb", "Cte")),
                new bExpHalffn_yMAC_etaMAC_W("yMACe", "EtaMACe", "Wf"));

        ratio("ARe", "AReToolTip", symbol("AR", "e"), new ARVerifier(), "ARe.html",
                semiSpanInput(new ARfn_b_S("be/2", "Se")),
                semiSpanInput(new ARfn_b_Cr_Ct("be/2", "Cb", "Cte")),
                new ARfn_sweepLE_sweep4_taper("SweepLEe", "Sweep1/4ce", "tapere"),
                new ARfn_sweepLE_sweepTE_taper("SweepLEe", "SweepTEe", "tapere"));

        area("Se", "SeToolTip", symbol("S", "e"), "Se.html",
                semiSpanInput(new Sfn_b_AR("be/2", "ARe")),
                semiSpanInput(new Sfn_b_Cr_Ct("be/2", "Cb", "Cte")));

        length("Cb", "CbToolTip", symbol("c", "b"), new ChordVerifier(), "Cb.html",
                new Cbfn_Cr_Ct_b_W("Crw", "Ctw", "bw", "Wf"),
                new Cbfn_xTEb_xLEb("xTEb", "xLEb"),
                new ScaledMethod<>(new Crfn_S_b_Ct("Se", "be/2", "Cte"), 1, 1, 2),
                new Crfn_taper_Ct("tapere", "Cte"),
                new ScaledMethod<>(new Crfn_S_b_taper("Se", "be/2", "tapere"), 1, 1, 2),
                new Crfn_Cbar_taper("MACe", "tapere"));

        length("Cte", "CteToolTip", symbol("c", "Te"), new ChordVerifier(), "Cte.html",
                same("Ctw"),
                new ScaledMethod<>(new Ctfn_S_b_Cr("Se", "be/2", "Cb"), 1, 1, 2),
                new Ctfn_taper_Cr("tapere", "Cb"));

        ratio("tapere", "tapereToolTip", symbol("λ", "e"), new taperVerifier(), "tapere.html",
                new taperfn_Cr_Ct("Cb", "Cte"),
                new taperfn_Cr_Cbar("Cb", "MACe"),
                new taperfn_etaMAC("EtaMACe"),
                new taperfn_swpLE_swp4_AR("SweepLEe", "Sweep1/4ce", "ARe"),
                new taperfn_swpLE_swpTE_AR("SweepLEe", "SweepTEe", "ARe"));

        length("MACe", "MACeToolTip", symbol("c̄", "e"), new ChordVerifier(), "Cbare.html",
                new Cbarfn_Cr_taper("Cb", "tapere"));

        ratio("EtaMACe", "EtaMACeToolTip", symbol("η", "c̄e"), new EtaMACVerifier(), "etaMACe.html",
                new etaMACfn_taper("tapere"),
                new etaMACExpfn_yMAC_bExpHalf_W("yMACe", "be/2", "Wf"));

        //  The mean chord location is measured from the centerline and the full wing apex.
        length("yMACe", "yMACeToolTip", symbol("y", "c̄e"), new yMACVerifier(), "yMACe.html",
                new yMACExpfn_etaMAC_bExpHalf_W("EtaMACe", "be/2", "Wf"),
                new yMACfn_xMAC_sweepLE("xMACe", "SweepLEe"));

        length("xMACe", "xMACeToolTip", symbol("x", "c̄e"), null, "xMACe.html",
                new xMACfn_yMAC_sweepLE("yMACe", "SweepLEe"),
                new xMACfn_xMAC4_Cbar("xMAC4e", "MACe"));

        length("xMAC4e", "xMAC4eToolTip", symbol("x", "c̄/4e"), null, "xMAC4e.html",
                new xMAC4fn_xMAC_Cbar("xMACe", "MACe"));

        angle("SweepLEe", "SweepLEeToolTip", sweepSymbol("LEe"), "sweepLEe.html",
                same("SweepLEw"),
                new sweepLEfn_sweep4_AR_taper("Sweep1/4ce", "ARe", "tapere"),
                new sweepLEfn_sweepTE_AR_taper("SweepTEe", "ARe", "tapere"),
                new sweepLEfn_xMAC_yMAC("xMACe", "yMACe"),
                new sweepLEfn_xLEb_W("xLEb", "Wf"));

        angle("Sweep1/4ce", "Sweep4ceToolTip", sweepSymbol("c̄/4e"), "sweep4e.html",
                same("Sweep1/4cw"),
                new sweep4fn_sweepLE_AR_taper("SweepLEe", "ARe", "tapere"));

        angle("SweepTEe", "SweepTEeToolTip", sweepSymbol("TEe"), "sweepTEe.html",
                same("SweepTEw"),
                new sweepTEfn_sweepLE_AR_taper("SweepLEe", "ARe", "tapere"));

        length("xLEb", "xLEbToolTip", symbol("x", "LEb"), null, "xLEb.html",
                new xLEbfn_W_sweepLE("Wf", "SweepLEe"),
                new xLEbfn_xTEb_Cb("xTEb", "Cb"));

        length("xTEb", "xTEbToolTip", symbol("x", "TEb"), null, "xTEb.html",
                new xTEbfn_xLEb_Cb("xLEb", "Cb"));
    }

    //-----------------------------------------------------------------------------
    //  Values that are tied directly to each other, without depending on anything else.
    //  Entering one of them releases any of the others that were inputs.
    private void tieEquivalents() {
        for (String label : new String[]{"b", "AR", "S", "Cr", "taper", "MAC", "EtaMAC",
            "yMAC", "xMAC", "xMAC4"})
            tie(label + "w", label + "p");
        tie("Ctw", "Ctp", "Cte");
        for (String label : new String[]{"SweepLE", "Sweep1/4c", "SweepTE"})
            tie(label + "w", label + "p", label + "e");
    }

    private void tie(String... labels) {
        AutoParam<?>[] params = new AutoParam<?>[labels.length];
        for (int i = 0; i < labels.length; ++i)
            params[i] = (AutoParam<?>)_pdb.get(labels[i]);
        AutoParam.makeEquivalent(params);
    }

    //-----------------------------------------------------------------------------
    //  Every panel value matches a full wing value, so the full wing does the solving.
    private void wingPanel() throws IOException {
        length("bp", "bpToolTip", symbol("b", "p"), new bVerifier(), "bp.html", half("bw"));
        ratio("ARp", "ARpToolTip", symbol("AR", "p"), new ARVerifier(), "ARp.html", half("ARw"));
        area("Sp", "SpToolTip", symbol("S", "p"), "Sp.html", half("Sw"));
        length("Crp", "CrpToolTip", symbol("c", "Rp"), new ChordVerifier(), "Crp.html", same("Crw"));
        length("Ctp", "CtpToolTip", symbol("c", "Tp"), new ChordVerifier(), "Ctp.html", same("Ctw"));
        ratio("taperp", "taperpToolTip", symbol("λ", "p"), new taperVerifier(), "taperp.html",
                same("taperw"));
        length("MACp", "MACpToolTip", symbol("c̄", "p"), new ChordVerifier(), "Cbarp.html",
                same("MACw"));
        ratio("EtaMACp", "EtaMACpToolTip", symbol("η", "c̄p"), new EtaMACVerifier(),
                "etaMACp.html", same("EtaMACw"));
        length("yMACp", "yMACpToolTip", symbol("y", "c̄p"), new yMACVerifier(), "yMACp.html",
                same("yMACw"));
        length("xMACp", "xMACpToolTip", symbol("x", "c̄p"), null, "xMACp.html", same("xMACw"));
        length("xMAC4p", "xMAC4pToolTip", symbol("x", "c̄/4p"), null, "xMAC4p.html", same("xMAC4w"));
        angle("SweepLEp", "SweepLEpToolTip", sweepSymbol("LEp"), "sweepLEp.html", same("SweepLEw"));
        angle("Sweep1/4cp", "Sweep4cpToolTip", sweepSymbol("c̄/4p"), "sweep4p.html",
                same("Sweep1/4cw"));
        angle("SweepTEp", "SweepTEpToolTip", sweepSymbol("TEp"), "sweepTEp.html", same("SweepTEw"));
    }

}
