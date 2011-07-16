/*
*   EtaMACVerifier - Verifies that values of etaMAC are reasonable.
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

import java.awt.Component;
import javax.swing.*;
import javax.measure.quantity.Dimensionless;

import jahuwaldt.js.param.Parameter;
import jahuwaldt.js.ParamTools.*;


/**
*  <p>  Verifies that the Fractional Spanwise Location of the MAC that the user
*       entered is greater than 1/3 and less than 2/3.		</p>
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author   Joseph A. Huwaldt   Date:  October 6, 1998
*  @version  April 26, 2009
**/
public class EtaMACVerifier implements ParamVerifier {

	/**
	*  Check to see if the input value is valid for this parameter.
	*
	*  @param   root   The root component containing the parameter input text field
	*                  for the parameter being verified.
	*  @param   value  The value of the parameter as input by the user.
	*  @return  If "value" is valid, it should be output.  If "value" is invalid or
	*           out of range, a valid value is output or Double.NaN if nothing else.
	*           If ParamInput (which calls this routine) recieves a value of Double.NaN,
	*           it will clear the parameter.
	**/
	public Parameter check( Component root, Parameter value ) {
		Parameter outValue = value;
		
		if ( outValue.getValue() < 1. / 3. ) {
			outValue = Parameter.valueOf(1. / 3., Dimensionless.UNIT);
			JOptionPane.showMessageDialog ( root, "Spanwise Location of the MAC must be greater than 1/3.",
											"Out of Range",
											JOptionPane.ERROR_MESSAGE );
		
		} else if ( outValue.getValue() > 2. / 3. ) {
			outValue = Parameter.valueOf(2./3., Dimensionless.UNIT);
			JOptionPane.showMessageDialog ( root, "Spanwise Location of the MAC must be less than 2/3.",
											"Out of Range",
											JOptionPane.ERROR_MESSAGE );
		}
		
		return outValue;
	}

}


