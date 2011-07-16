/*
*   Crfn_S_b_Ct - Method for calculating Cr as a function of S, b and Ct.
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


import javax.measure.quantity.Length;
import javax.measure.unit.SI;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  <p>  Calculates wing root chord length based on planform area,
*       planform span and tip chord length.
*  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author  Joseph A. Huwaldt   Date:  February 6, 1999
*  @version April 26, 2009
**/
public class Crfn_S_b_Ct extends AbstractParamMethod<Length> {

	/**
	*  Constructor for this method.
	*
	*  @param  S  Label for the "planform area" parameter.
	*  @param  b  Label for the "span" parameter.
	*  @param  Ct  Label for the "tip chord" parameter.
	**/
	public Crfn_S_b_Ct( String S, String b, String Ct ) {
		_inputLabels = new String [ 3 ];
		_inputLabels[0] = S;
		_inputLabels[1] = b;
		_inputLabels[2] = Ct;
	}

	/**
	*  Calculates wing root chord length based on planform
	*  area, planform span and tip chord length.
	*  Method:  Cr = 2*S/b - Ct
	*
	*  @param   inputs  Array of input parameters.
	*           [0=planform area (S), 1=planform span (b), 2=tip chord length(Ct)].
	*  @return  Root chord length (Cr) in base units of length.
	**/
	public Parameter<Length> calc( Parameter[] inputs ) {
		Parameter S = inputs[0];
		Parameter b = inputs[1];
		Parameter Ct = inputs[2];
		Parameter Cr = S.times(2).divide(b.minus(Ct));		//	Cr = 2 * S / b - Ct
		return Cr.asType(Length.class);
	}


}


