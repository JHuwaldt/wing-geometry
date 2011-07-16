/*
*   Param - Base class for all parameter value objects.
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
package jahuwaldt.tools.ParamTools;

import java.text.NumberFormat;
import java.text.ParseException;

import javax.measure.unit.Unit;
import javax.measure.converter.ConversionException;


/**
*  <p>  A generic parameter class for use in my engineering
*       programs.  The Param object provides a package that
*       contains an extended amount of information on a single
*       parameter or value such as the units and an identifying
*       label.  </p>
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author  Joseph A. Huwaldt   Date: November 23, 1997
*  @version April 24, 2009
**/
public class Param implements java.io.Serializable {

	/**
	*  The value of this parameter.
	**/
	private double _theValue;

	/**
	* Is this parameter defined?
	**/
	private boolean _defined;

	/**
	*  String containing a label for this parameter.
	**/
	private String _labelStr;

	/**
	*  The units of this parameter object.
	**/
	private Unit _theUnits;

	/**
	*   Array of available units for this parameter.
	**/
	protected Unit[] _availUnits;

	/**
	*  Value of this parameter in the reference units.
	**/
	private double _valueRU;

	/**
	*  The number format used when displaying this parameter.
	**/
	private NumberFormat _numFormat = null;
	
	
	//-----------------------------------------------------------------------------
	/**
	*  Constructs a parameter object using a label string.
	*  Sets the parameter to an initial value of <code>Double.NaN</code>
	*  (makes parameter undefined).
	*
	*  @param  The label to be attached to this object.
	**/
	public Param( String label ) {
		_labelStr = label;
		_theValue = Double.NaN;
		_valueRU = Double.NaN;
		_defined = false;
	}

	/**
	*  Constructs a parameter object using a label string
	*  and a <code>double</code> value for the parameter.
	*
	*  @param   label  The label to be attached to this object.
	*  @param   value  The initial value for the parameter to hold.
	**/
	public Param( String label, double value ) {
		_labelStr = label;
		_theValue = value;
		_valueRU = value;
		_defined = true;
	}

	/**
	*  Constructs a parameter object using a label string
	*  and the units for the parameter while setting the
	*  parameter's initial value to <code>Double.NaN</code> (undefined).
	*
	*  @param  label    The label to be attached to this object.
	*  @param  theUnits The units associated with this parameter.
	**/
	public Param( String label, Unit theUnits ) {
		_labelStr = label;
		_theUnits = theUnits;
		_theValue = Double.NaN;
		_valueRU = Double.NaN;
		_defined = false;
	}

	/**
	*  Constructs a parameter object using a label string,
	*  <code>double</code> value, and units for the parameter.
	*
	*  @param  label    The label to be attached to this object.
	*  @param  value    The value for the parameter to hold in the specified units.
	*  @param  theUnits The units associated with this parameter.
	**/
	public Param( String label, double value, Unit theUnits ) {
		_labelStr = label;
		_theUnits = theUnits;
		_defined = true;
		_theValue = value;
		
		//	Store "value" in the reference units for this type of unit.
		if ( theUnits != null )
			_valueRU = theUnits.toStandardUnit().convert( value);
		else
			_valueRU = value;
		
	}

	//-----------------------------------------------------------------------------
	/**
	*  Method to return the current value of this parameter in the
	*  current units.
	*
	*  @return  The value of this parameter in the current units
	**/
	public double getValue() {
		return _theValue;
	}

	/**
	*  Method to return the current value of this parameter in the parameter's
	*  reference units (if the parameter has been assigned a unit type).
	*
	*  @return  The value of this parameter in reference units
	**/
	public double getValueRU() {
		return _valueRU;
	}

	/**
	*  Method to set the value of this parameter in the current units.
	*  Makes the parameter "defined".
	*
	*  @param   value  The value that the parameter object should be set to
	*                  in the current units of this parameter object.
	**/
	public void setValue( double value ) {
		_theValue = value;
		
		if ( !Double.isNaN( value ) ) {
		
			//	Convert this value to the reference units for this parameter's unit type.
			if ( _theUnits != null )
				_valueRU = _theUnits.toStandardUnit().convert( value);
			else
				_valueRU = value;
			
			_defined = true;
			
		} else
			makeUndefined();
		
	}

	/**
	*  Method to set the value of this parameter in the current units
	*  using string input.  Makes this parameter "defined".
	*
	*  @param  value   The value that the parameter object should be set to.
	*  @throws NumberFormatException  if value string can't be converted to a double.
	*  @throws ParseException if value string can't be converted to a double.
	**/
	public void setValue( String value ) throws NumberFormatException, ParseException {
		if ( value == null || value.equals( "" ) )
			makeUndefined();
			
		else {
			if (_numFormat == null)
				_theValue = Double.valueOf( value ).doubleValue();
			else
				_theValue = _numFormat.parse(value).doubleValue();
			
			if ( !Double.isNaN( _theValue ) ) {
			
				//	Convert this value to the reference units for this parameter's unit type.
				if ( _theUnits != null )
					_valueRU = _theUnits.toStandardUnit().convert( _theValue );
				else
					_valueRU = _theValue;
				
				_defined = true;
				
			} else
				makeUndefined();
			
		}
	}

	/**
	*  Method to set the value of this parameter in reference units.  Makes
	*  the parameter "defined".  Does not change the current units of the
	*  parameter.
	*
	*  @param   value   The value in reference units that the parameter object
	*                   should be set to.
	**/
	public void setValueRU( double value ) {
		_valueRU = value;
		
		if ( !Double.isNaN( value ) ) {
		
			//	Convert this value to the current units from the reference units.
			if ( _theUnits != null )
				_theValue = _theUnits.toStandardUnit().convert( value);
			else
				_theValue = value;
			
			_defined = true;
			
		} else
			makeUndefined();
		
	}

	/**
	*  Method to return the string representation of the label of this
	*  parameter.
	*
	*  @return  Returns the string representation of the parameter label.
	**/
	public final String getLabel() {
		return _labelStr;
	}

	/**
	*  Method to change the label that is associated with this parameter.
	*
	*  @param   label   The label to be attached to this object.
	**/
	public void setLabel( String label ) {
		_labelStr = label;
	}

	/**
	*  Method to return the current units of this parameter.
	*
	*  @return  Returns the units of this parameter.
	**/
	public final Unit getUnits() {
		return _theUnits;
	}

	/**
	*  Method to change the units of this parameter <strong>without converting</strong>
	*  the value to the new units (value is left unchanged).
	*
	*  @param      newUnits   The new units to be assigned to this parameter.
	*  @exception  CannotConvertException   Unable to convert between the
	*              specified units.
	**/
	public void setUnits( Unit newUnits ) throws ConversionException {
		if ( newUnits == null )
			_theUnits = null;
			
		else if ( _theUnits == null )
			_theUnits = newUnits;
			
		else {
			//	Make sure the new units are compatible with the old units.
			if ( !_theUnits.isCompatible( newUnits ) )
				throw new ConversionException( "New units are inconsistant with the current units!" );
			_theUnits = newUnits;
		}
	}

	/**
	*  Method to convert the value of this parameter from the current
	*  units to the input units (value is changed).
	*
	*  @param      newUnits   The new units to convert this parameter to.
	*  @exception  CannotConvertException   Unable to convert between the
	*              specified units.
	**/
	public void changeUnits( Unit newUnits ) throws ConversionException {
		if ( newUnits == null )
			_theUnits = null;
			
		else if ( _theUnits == null )
			_theUnits = newUnits;
				
		else {
			//	Convert the value and change the units.
			_theValue = _theUnits.getConverterTo(newUnits).convert(_theValue);
			_theUnits = newUnits;
		}
	}

	/**
	*  Sets the list of unit types that are available for use
	*  by this parameter.  If this parameter does not already have units assigned,
	*  then the 1st unit of the unit list will become the current unit.
	*
	*  @param  newUnitArr  The array of Units to be made into the available unit list.
	*  @throws CannotConvertException  if unable to convert between the specified units.
	*  @throws IllegalArgumentException  if input unit array contains a null element.
	**/
	public void setAvailUnits( Unit[] newUnitArr ) throws ConversionException, IllegalArgumentException {
		
		// First check to see if the user is zeroing out the list of units.
		if ( newUnitArr == null ) {
			_availUnits = null;
			return;
		}
		
		// Make sure none of the units are blank.
		for ( int i = 0; i < newUnitArr.length; ++i ) {
			if ( newUnitArr[i] == null ) {
				throw new IllegalArgumentException( "Param(" + getLabel() + ") setAvailUnits newUnitArr["
								+ i + "] is null!" );
			}
		}
		
		if ( _availUnits != null && _availUnits.length > 0 ) {
		
			//	Test to see if a compatible unit type was passed to us.
			Unit testUnit = _availUnits[0];
			for ( int i = 1; i < newUnitArr.length; ++i ) {
				if ( ! testUnit.isCompatible( newUnitArr[i] ) ) {
					throw new ConversionException( "Param(" + getLabel() + ") setAvailUnits newUnitArr["
								+ i + "] not compatible with existing units!" );
				}
			}
			
			//	If we have gotten this far without an exception, then the types are compatible.
			//	Replace the old unit list with the new one.
			_availUnits = newUnitArr;
			
		} else {
		
			//	Test to see if all the input units are compatible with each other.
			Unit testUnit = newUnitArr[0];
			for ( int i = 1; i < newUnitArr.length; ++i ) {
				if ( ! testUnit.isCompatible( newUnitArr[i] ) ) {
					throw new ConversionException( "Param(" + getLabel() + ") setAvailUnits newUnitArr["
								+ i + "] inconsistant with other newUnitArr values!" );
				}
			}
			
			//	Are the new units compatible with the current parameter units?
			if ( _theUnits != null ) {
				if ( ! testUnit.isCompatible( _theUnits ) ) {
					throw new ConversionException( "Param(" + getLabel()
							+ ") setAvailUnits newUnitArr units are inconsistant with"
							+ " current parameter units!" );
				}
			}
			
			//	If we have gotten this far without an exception, then the types are compatible.
			_availUnits = newUnitArr;
		}
		
		// If no current units are set, set them to the 1st unit in the list.
		if ( _theUnits == null && _availUnits != null && _availUnits.length > 0 )
			setUnits(_availUnits[0]);
		
	}

	/**
	*  Gets the list of unit types that are available for use
	*  by this parameter.  If this parameter does not have a list of
	*  available units, null is returned.
	*
	*  @return An array of unit types available with this parameter
	*          or <code>null</code> if there is no available unit list.
	**/
	public Unit[] getAvailUnits() {
		return _availUnits;
	}

	/**
	*  Set the number format to use when displaying this parameter.
	*  If no number format is set, then a default will be used.
	**/
	public void setNumberFormat(NumberFormat nf) {
		_numFormat = nf;
	}
	
	/**
	*  Get the number format used when displaying this parameter.
	*  If no number format has been set, null is returned.
	**/
	public NumberFormat getNumberFormat() {
		return _numFormat;
	}
	
	/**
	*  Returns true if parameter is defined, false otherwise.
	*
	*  @return <code>true</code> if this parameter is defined,
	*          <code>false</code> if it is undefined.
	**/
	public boolean isDefined() {
		return _defined;
	}

	/**
	*  Method to make this parameter undefined.  The value is set to
	*  <code>Double.NaN</code>.
	**/
	public void makeUndefined() {
		_defined = false;
		_theValue = Double.NaN;
		_valueRU = Double.NaN;
	}

	/**
	*  Method to return the value of this parameter in current
	*  units as a string.
	*
	*  @return Returns a string representation of the value of this parameter
	*          in the current units.
	**/
	public String toString() {
		String s = null;
		if (_numFormat == null)
			s = Double.toString( _theValue );
		else
			s = _numFormat.format(_theValue);
			
		return s;
	}

}


