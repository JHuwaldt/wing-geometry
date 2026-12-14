/*
*   Wffn_b_bExpHalf -- Fuselage width from full span and exposed semi-span: Wf = b - 2*(be/2).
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
 * Fuselage width from full span and exposed semi-span: Wf = b - 2*(be/2).
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class Wffn_b_bExpHalf extends AbstractParamMethod<Length> {

    public Wffn_b_bExpHalf(String b, String bExpHalf) {
        _inputLabels = new String[]{b, bExpHalf};
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        //  A negative width is not allowed.
        return ((Parameter)pdb.get(inputs[0]).get()).doubleValue(SI.METER)
                >= 2 * ((Parameter)pdb.get(inputs[1]).get()).doubleValue(SI.METER) * (1 - 1e-12);
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        Parameter W = inputs[0].minus(inputs[1].times(2));
        if (W.getValue() < 0)
            W = Parameter.valueOf(0, W.getUnit());
        return W.asType(Length.class);
    }

}
