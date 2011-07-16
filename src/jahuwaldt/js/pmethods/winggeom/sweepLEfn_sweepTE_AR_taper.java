/*
*   sweepLEfn_sweepTE_AR_taper - Method for calculating LE sweep as a function of sweepTE, AR and taper.
*
*   Copyright (C) 1998-2009 by Joseph A. Huwaldt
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


import javax.measure.quantity.Angle;
import javax.measure.unit.SI;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  <p>  Calculates leading edge wing sweep angle based on the wing
*       trailing sweep angle, wing aspect ratio, and wing taper ratio.
*  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt   Date:  February 7, 1999
*  @version  April 26, 2009
**/
public class sweepLEfn_sweepTE_AR_taper extends AbstractParamMethod<Angle> {

	/**
	*  Constructor for this method.
	*
	*  @param  sweepTE  Label for the "sweep at the trailing edge" parameter.
	*  @param  AR  Label for the "aspect ratio" parameter.
	*  @param  taper  Label for the "taper ratio" parameter.
	**/
	public sweepLEfn_sweepTE_AR_taper( String sweepTE, String AR, String taper ) {
		_inputLabels = new String [ 3 ];
		_inputLabels[0] = sweepTE;
		_inputLabels[1] = AR;
		_inputLabels[2] = taper;
	}

	/**
	*  Calculates leading edge wing sweep angle based on the wing
	*  trailing edge sweep angle, wing aspect ratio, and wing taper ratio.
	*  Method:  sweepLE = atan( tan(sweepTE) - 4/AR*(0-1)*(1 - taper)/(1 + taper) )
	*
	*  @param   inputs  Array of input parameters.
	*           [0=wing trailing edge sweep angle (sweepTE), 1=wing aspect ratio (AR),
	*            2=wing taper ratio (taper)].
	*  @return  Wing sweep angle at the leading edge in base angular units (radians).
	**/
	public Parameter<Angle> calc( Parameter[] inputs ) {
		double sweepTE = inputs[0].doubleValue(SI.RADIAN);
		double AR = inputs[1].getValue();
		double taper = inputs[2].getValue();
		double sweepLE = Math.atan( Math.tan(sweepTE) + 4/AR*(1 - taper)/(1 + taper) );
		return Parameter.valueOf(sweepLE, SI.RADIAN).to(inputs[0].getUnit());
	}


}


