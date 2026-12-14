/*
*   Cbfn_Cr_Ct_b_W -- Chord at the side of the body: Cb = Cr - (Cr - Ct)*Wf/b.
*
*   Copyright (C) 2026, by Joseph A. Huwaldt.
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
**/
package jahuwaldt.js.pmethods.winggeom;

import jahuwaldt.js.ParamTools.AbstractParamMethod;
import jahuwaldt.js.ParamTools.ParamDatabase;
import jahuwaldt.js.param.Parameter;
import javax.measure.quantity.Length;
import javax.measure.unit.SI;

/**
 * Chord at the side of the body: Cb = Cr - (Cr - Ct)*Wf/b.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class Cbfn_Cr_Ct_b_W extends AbstractParamMethod<Length> {

    public Cbfn_Cr_Ct_b_W(String Cr, String Ct, String b, String W) {
        _inputLabels = new String[]{Cr, Ct, b, W};
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        return ((Parameter)pdb.get(inputs[2]).get()).doubleValue(SI.METER) > ((Parameter)pdb.get(inputs[3]).get()).doubleValue(SI.METER);
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double Cr = inputs[0].doubleValue(SI.METER);
        double Ct = inputs[1].doubleValue(SI.METER);
        double b = inputs[2].doubleValue(SI.METER);
        double W = inputs[3].doubleValue(SI.METER);
        return Parameter.valueOf(Cr - (Cr - Ct) * W / b, SI.METER).to(inputs[0].getUnit());
    }

}
