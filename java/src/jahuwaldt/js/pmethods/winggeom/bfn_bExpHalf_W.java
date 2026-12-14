/*
*   bfn_bExpHalf_W -- Full wing span from exposed semi-span and fuselage width: b = 2*(be/2) + Wf.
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
 * Full wing span from exposed semi-span and fuselage width: b = 2*(be/2) + Wf.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class bfn_bExpHalf_W extends AbstractParamMethod<Length> {

    public bfn_bExpHalf_W(String bExpHalf, String W) {
        _inputLabels = new String[]{bExpHalf, W};
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        Parameter b = inputs[0].times(2).plus(inputs[1]);
        return b.asType(Length.class);
    }

}
