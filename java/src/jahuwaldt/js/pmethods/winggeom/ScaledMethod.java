/*
*   ScaledMethod -- Wraps a method, scaling its inputs and result.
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
import jahuwaldt.js.ParamTools.ParamMethod;
import jahuwaldt.js.param.Parameter;
import javax.measure.quantity.Quantity;

/**
 * Wraps another method, multiplying chosen inputs and the result by constants. This lets
 * a formula written for a full wing span be used with a semi-span.
 *
 * @param <Q> The quantity of the parameter.
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class ScaledMethod<Q extends Quantity> extends AbstractParamMethod<Q> {

    private final ParamMethod<Q> _method;
    private final double _resultScale;
    private final double[] _inputScales;

    /**
     * @param method      The method to wrap.
     * @param resultScale The factor applied to the result of the method.
     * @param inputScales The factors applied to the leading inputs of the method. Inputs
     *                    without a factor are passed through unchanged.
     */
    public ScaledMethod(ParamMethod<Q> method, double resultScale, double... inputScales) {
        _method = method;
        _resultScale = resultScale;
        _inputScales = inputScales;
        _inputLabels = method.getAllLabels();
    }

    @Override
    public boolean validInputs(ParamDatabase pdb, String[] inputs) {
        return _method.validInputs(pdb, inputs);
    }

    @Override
    public Parameter<Q> calc(Parameter[] inputs) throws Exception {
        Parameter[] scaled = inputs.clone();
        for (int i = 0; i < _inputScales.length; ++i)
            if (_inputScales[i] != 1)
                scaled[i] = scaled[i].times(_inputScales[i]);
        Parameter<Q> result = _method.calc(scaled);
        return _resultScale == 1 ? result : result.times(_resultScale);
    }

}
