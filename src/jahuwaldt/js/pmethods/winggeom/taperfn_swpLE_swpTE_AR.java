/*
*   taperfn_swpLE_swpTE_AR - Method for calculating taper as a function of sweepLE, sweepTE and AR.
*
*   Copyright (C) 2011 by Joseph A. Huwaldt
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


import javax.measure.quantity.Dimensionless;
import javax.measure.unit.SI;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  <p>  Calculates wing taper ratio based on leading edge sweep angle,
*       quarter chord sweep angle and wing aspect ratio.
*  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  February 6, 1999
*  @version  September 10, 2011
**/
public class taperfn_swpLE_swpTE_AR extends AbstractParamMethod<Dimensionless> {

	/**
	*  Constructor for this method.
	*
	*  @param  sweepLE  Label for the "leading edge sweep" parameter.
	*  @param  sweep4  Label for the "trailing edge sweep" parameter.
	*  @param  AR  Label for the "aspect ratio" parameter.
	**/
	public taperfn_swpLE_swpTE_AR( String sweepLE, String sweepTE, String AR ) {
		_inputLabels = new String [ 3 ];
		_inputLabels[0] = sweepLE;
		_inputLabels[1] = sweepTE;
		_inputLabels[2] = AR;
	}

	/**
	*  Calculates wing taper ratio based on leading edge sweep angle,
	*  quarter chord sweep angle and wing aspect ratio.
	*  Method:  taper = (4-AR*(tan(sweepLE)-tan(sweepTE)))/(4+AR*(tan(sweepLE)-tan(sweepTE)))
	*
	*  @param  inputs  Array of input parameters.
	*                  [0=leading edge sweep angle (sweepLE),
	*                   1=trailing edge sweep angle (sweepTE)
	*                   2=wing aspect ratio (AR)].
	*  @return  Wing taper ratio (taper).
	**/
	public Parameter<Dimensionless> calc( Parameter[] inputs ) {
		double sweepLE = inputs[0].doubleValue(SI.RADIAN);
		double sweepTE = inputs[1].doubleValue(SI.RADIAN);
		double AR = inputs[2].getValue();
		double temp = Math.tan( sweepLE ) - Math.tan( sweepTE );
		double taper = (4 - AR * temp) / (4 + AR * temp);
		return Parameter.valueOf(taper, Dimensionless.UNIT);
	}


}


