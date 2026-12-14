/*
*   sweepLEfn_xLEb_W -- Leading edge sweep from the side of body location: sweepLE = atan(2*xLEb/Wf).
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
import javax.measure.quantity.Angle;
import javax.measure.unit.SI;

/**
 * Leading edge sweep from the side of body location: sweepLE = atan(2*xLEb/Wf).
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class sweepLEfn_xLEb_W extends AbstractParamMethod<Angle> {

    public sweepLEfn_xLEb_W(String xLEb, String W) {
        _inputLabels = new String[]{xLEb, W};
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        return ((Parameter)pdb.get(inputs[1]).get()).doubleValue(SI.METER) > 0;
    }

    @Override
    public Parameter<Angle> calc(Parameter[] inputs) {
        double x = inputs[0].doubleValue(SI.METER);
        double W = inputs[1].doubleValue(SI.METER);
        return Parameter.valueOf(Math.atan(2 * x / W), SI.RADIAN);
    }

}
