/*
*   xTEbfn_xLEb_Cb -- Trailing edge location of the side of body chord: xTEb = xLEb + Cb.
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

/**
 * Trailing edge location of the side of body chord: xTEb = xLEb + Cb.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class xTEbfn_xLEb_Cb extends AbstractParamMethod<Length> {

    public xTEbfn_xLEb_Cb(String xLEb, String Cb) {
        _inputLabels = new String[]{xLEb, Cb};
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        Parameter x = inputs[0].plus(inputs[1]);
        return x.asType(Length.class);
    }

}
