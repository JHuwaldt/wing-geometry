/*
*   Wffn_xLEb_sweepLE -- Fuselage width from the side of body leading edge location: Wf = 2*xLEb/tan(sweepLE).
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
 * Fuselage width from the side of body leading edge location: Wf = 2*xLEb/tan(sweepLE).
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class Wffn_xLEb_sweepLE extends AbstractParamMethod<Length> {

    public Wffn_xLEb_sweepLE(String xLEb, String sweepLE) {
        _inputLabels = new String[]{xLEb, sweepLE};
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        //  Needs a swept leading edge and a result that is not negative.
        double tan = Math.tan(((Parameter)pdb.get(inputs[1]).get()).doubleValue(SI.RADIAN));
        double x = ((Parameter)pdb.get(inputs[0]).get()).doubleValue(SI.METER);
        return Math.abs(tan) > 1e-9 && x / tan >= 0;
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double tan = Math.tan(inputs[1].doubleValue(SI.RADIAN));
        double W = 2 * inputs[0].doubleValue(SI.METER) / tan;
        return Parameter.valueOf(W, SI.METER).to(inputs[0].getUnit());
    }

}
