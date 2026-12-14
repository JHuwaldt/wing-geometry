/*
*   bExpHalffn_yMAC_etaMAC_W -- Exposed wing semi-span from the MAC location: be/2 = (yMAC - Wf/2)/etaMAC.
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
 * Exposed wing semi-span from the MAC location: be/2 = (yMAC - Wf/2)/etaMAC.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class bExpHalffn_yMAC_etaMAC_W extends AbstractParamMethod<Length> {

    public bExpHalffn_yMAC_etaMAC_W(String yMAC, String etaMAC, String W) {
        _inputLabels = new String[]{yMAC, etaMAC, W};
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        return ((Parameter)pdb.get(inputs[1]).get()).getValue() > 0;
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double y = inputs[0].doubleValue(SI.METER);
        double eta = inputs[1].getValue();
        double W = inputs[2].doubleValue(SI.METER);
        return Parameter.valueOf((y - 0.5 * W) / eta, SI.METER).to(inputs[0].getUnit());
    }

}
