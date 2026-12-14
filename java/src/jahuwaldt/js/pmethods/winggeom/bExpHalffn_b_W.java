/*
*   bExpHalffn_b_W -- Exposed wing semi-span from full wing span and fuselage width: be/2 = (b - Wf)/2.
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
 * Exposed wing semi-span from full wing span and fuselage width: be/2 = (b - Wf)/2.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class bExpHalffn_b_W extends AbstractParamMethod<Length> {

    public bExpHalffn_b_W(String b, String W) {
        _inputLabels = new String[]{b, W};
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        //  The fuselage must be narrower than the span.
        return ((Parameter)pdb.get(inputs[0]).get()).doubleValue(SI.METER) > ((Parameter)pdb.get(inputs[1]).get()).doubleValue(SI.METER);
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        Parameter be2 = inputs[0].minus(inputs[1]).times(0.5);
        return be2.asType(Length.class);
    }

}
