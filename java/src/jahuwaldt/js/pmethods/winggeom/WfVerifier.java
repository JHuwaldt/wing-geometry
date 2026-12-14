/*
*   WfVerifier -- Checks the fuselage width.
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

import jahuwaldt.js.ParamTools.*;
import jahuwaldt.js.param.Parameter;
import java.awt.Component;
import javax.swing.*;

/**
 * Verifies that the fuselage width the user entered is not less than zero.
 *
 * @author Joseph A. Huwaldt, Date: December 11, 2026
 */
@SuppressWarnings("serial")
public class WfVerifier implements ParamVerifier {

    @Override
    public Parameter check(Component root, Parameter value) {
        Parameter outValue = value;

        if (outValue.getValue() < 0) {
            outValue = Parameter.valueOf(0, value.getUnit());
            JOptionPane.showMessageDialog(root, "Fuselage width must not be less than zero!",
                    "Out of Range",
                    JOptionPane.ERROR_MESSAGE);
        }

        return outValue;
    }

}
