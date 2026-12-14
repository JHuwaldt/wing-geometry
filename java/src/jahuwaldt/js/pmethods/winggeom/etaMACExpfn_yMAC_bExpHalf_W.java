/*
*   etaMACExpfn_yMAC_bExpHalf_W -- Exposed MAC span fraction from the centerline location: etaMAC = (yMAC - Wf/2)/(be/2).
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
import javax.measure.quantity.Dimensionless;
import javax.measure.unit.SI;

/**
 * Exposed MAC span fraction from the centerline location: etaMAC = (yMAC - Wf/2)/(be/2).
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class etaMACExpfn_yMAC_bExpHalf_W extends AbstractParamMethod<Dimensionless> {

    public etaMACExpfn_yMAC_bExpHalf_W(String yMAC, String bExpHalf, String W) {
        _inputLabels = new String[]{yMAC, bExpHalf, W};
    }

    @Override
    public Parameter<Dimensionless> calc(Parameter[] inputs) {
        double y = inputs[0].doubleValue(SI.METER);
        double be2 = inputs[1].doubleValue(SI.METER);
        double W = inputs[2].doubleValue(SI.METER);
        return Parameter.valueOf((y - 0.5 * W) / be2, Dimensionless.UNIT);
    }

}
