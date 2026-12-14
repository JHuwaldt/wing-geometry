/*
*   ScaleFn -- A parameter that is a constant multiple of another one.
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
import javax.measure.quantity.Quantity;

/**
 * Calculates a parameter as a constant factor times another parameter. With a factor of
 * 1 it links two parameters that are always equal, such as the root chord of the full
 * wing and of a wing panel.
 *
 * @param <Q> The quantity of the parameter.
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class ScaleFn<Q extends Quantity> extends AbstractParamMethod<Q> {

    private final double _factor;

    public ScaleFn(double factor, String input) {
        _factor = factor;
        _inputLabels = new String[]{input};
    }

    @Override
    public Parameter<Q> calc(Parameter[] inputs) {
        Parameter<Q> input = inputs[0];
        return _factor == 1 ? input : input.times(_factor);
    }

}
