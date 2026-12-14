/*
*   xLEbfn_W_sweepLE -- Leading edge location at the side of the body: xLEb = (Wf/2)*tan(sweepLE).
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
import jahuwaldt.js.param.Parameter;
import javax.measure.quantity.Length;
import javax.measure.unit.SI;

/**
 * Leading edge location at the side of the body: xLEb = (Wf/2)*tan(sweepLE).
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class xLEbfn_W_sweepLE extends AbstractParamMethod<Length> {

    public xLEbfn_W_sweepLE(String W, String sweepLE) {
        _inputLabels = new String[]{W, sweepLE};
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double x = 0.5 * inputs[0].doubleValue(SI.METER) * Math.tan(inputs[1].doubleValue(SI.RADIAN));
        return Parameter.valueOf(x, SI.METER).to(inputs[0].getUnit());
    }

}
