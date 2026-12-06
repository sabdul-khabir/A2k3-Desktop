package authsys.core.types;

import authsys.core.sys.ALSystem;
import java.util.ArrayList;
import java.awt.Graphics2D;
import java.awt.Point;
import authsys.core.interfaces.iArray;
import authsys.core.interfaces.iProperty;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.TypeHandlers;
import authsys.core.handlers.ArrayHandler;
import authsys.core.types.SimpleType;
import authsys.core.interfaces.iOperator;
import authsys.exceptions.UnsupportedOperatorException;
import authsys.exceptions.MismatchedTypeException;

/**
 * A Type to emulate an array.
 * @author Russell Louks
 * @version 1.0
 * @changes Sulaiman Abdul-Khabir Feb 17,'03
 * @additions Added ability to assign arrays to one another
 */
public class Array extends Type implements iArray, iProperty, iOperator
{
  /** The elements in the Array. */
  private ArrayList _elements = null;
  
  /**
   * Creates new Array.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param temporary true for temporary variable, false otherwise.
   */
  public Array(ALSystem sys, TypeHandler parent, String type, String name, boolean temporary)
  {
    super(sys, parent, type, name, "0", temporary);
    _elements = new ArrayList();
   //_value = new String("This is an array type.");
   setValue(new String("This is an array type."));
  }
  
  /**
   * Creates a temporary copy of the current Type.
   * @return a the copy of the current Type.
   */
  public Type createTempCopy()
  {
    Type clone = new Array(
    _alSys,
    _parent,
    new String((char[])_type.toCharArray().clone()),
    new String((char[])_name.toCharArray().clone()),
    true);
    
    int count = _elements.size();
    int sizes[] = {count};
   
    ((iArray)clone).setSize(sizes);
    
    for (int i=0; i < count; i++)
    {
      int pos[] = {i};
      Type eleX = ((iArray)clone).getElement(pos);
      Type eleY = (Type)_elements.get(i);
      eleX.setValue(eleY.getValue());
    }
    
    return clone;
  }
  
  /** overide of Type.bindType */
  public void bindType(Type boundType)
  {
    super.bindType(boundType);
    
    iArray other = (iArray)boundType;
    
    // Assume single dimension.
    int count = other.getSize(0);
    
    for (int i = 0; i < count; i++)
    {
      Type eleLHS = (Type)_elements.get(i);
    
      int pos[] = {i};
      Type eleRHS = other.getElement(pos);

      eleLHS.bindType(eleRHS);
    }
  }  
  
  /**
   * Gets the elements specified.
   * @param index the index at which to retrieve the element.
   * @return a the Type at the specified index.
   */
  public Type getElement(int[] index)
  {
    if (_elements.size() == 0)
      return null;
    
    int idx = index[0];
    return (Type)_elements.get(idx);
  }
  
  /**
   * Sets the size of the Array.
   * @param dimensions the dimensions to set the Array to.
   */
  public void setSize(int[] dimensions)
  {
    TypeHandlers ths = _alSys.getTypeHandlers();
    
    int count = dimensions[0];
    for (int i=0; i < count; i++)
    {
      // Array will be acting as a surrogate parent, so pass true as last parameter (external)
      // to indicate that these types will be managed and drawn by this object.
      _elements.add(ths.createInstance(_type, _name + "[" + String.valueOf(i) + "]", null, true));
    }
    
    ((ArrayHandler)_parent).onResizeArray(this, count);
  }
  
  /**
   * Gets the size of the array at the specified dimension.
   * @param dimension the dimension to retrieve the size for.
   * @return a the size of the specified dimension.
   */
  public int getSize(int dimension)
  {
    return _elements.size();
  }
  
  
  /**
   * Draws the cell for the Array object
   * @param x is the x position to draw at.
   * @param y is the y position to draw at.
   */
  public void draw(Graphics2D g, int x, int y)
  {
    int count = _elements.size();
    
    for (int i=0; i < count; i++)
    {
      Type t = (Type)_elements.get(i);
      t.bufferedDraw(g, x + i * t.getWidth(), y);
    }
  }
  
  /**
   * Gets the ID specified by the property name.
   * @param propertyName the property name.
   * @return a the ID associated with the property name specified.
   */
  public int getID(String propertyName)
  {
    if (propertyName.equalsIgnoreCase("Swap"))
      return 0;
    if (propertyName.equalsIgnoreCase("Randomize"))
      return 1;
    
    return -1;
  }
  
  /**
   * Gets the property specified by the property ID
   * and an array of Type arguments.
   * @param propID the property ID.
   * @param arguments the array of Type arguments.
   * @throws UnsupportedOperatorException when the property is unsupported.
   * @return a the Type returned by the property.
   */
  public Type getProperty(int propID, Type[] arguments) throws UnsupportedOperatorException
  {
    if (propID < 0 || propID > 1)
      throw new UnsupportedOperatorException("No such property or method");
    
    if (propID == 0)
    {
      if (arguments.length == 2)
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());
        int idx2 = Integer.parseInt(arguments[1].getValue());
        ((ArrayHandler)_parent).onSwap(this, idx1, idx2);
        Type t1 = (Type)_elements.get(idx1);
        Type t2 = (Type)_elements.get(idx2);
        String temp = t1.getValue();
        t1.setValue(t2.getValue());
        t2.setValue(temp);
      }
      return null;
    }
    
    if (propID == 1)
    {
      Type test = (Type)_elements.get(0);
      
      try
      {
        Integer.parseInt(test.getValue());
      }
      catch(NumberFormatException e)
      {
        throw new UnsupportedOperatorException("Supported on integers only");
      }
      
      int min = 0;
      int max = 100;
      if(arguments.length == 1)
        max = Integer.parseInt(arguments[0].getValue());
      else if(arguments.length == 2)
      {
        min = Integer.parseInt(arguments[0].getValue());
        max = Integer.parseInt(arguments[1].getValue());
      }
      for(int i = 0 ; i < _elements.size() ; ++i)
      {
        Type t = (Type)_elements.get(i);
        t.setValue(String.valueOf((int)((max - min + 1)*Math.random() + min)));
      }
      return null;
    }
    
    return null;
  }
  
  /** Destroys the Type and frees the memory it resides in.  */
  public void destroy()
  {
    super.destroy();
  }
  
  public void invalidate(boolean invalid)
  {
    for (int i=0; i < _elements.size(); i++)
    {
      ((Type)_elements.get(i)).invalidate(invalid);
    }
  }
  
  /**
   * Checks if the lhs is less than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types
   * @return a boolean from the resulting comparison.
   */
  public boolean lessThan(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Checks if the lhs is less than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  public boolean lessThanEqualTo(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  public String getName()
{
	return _name;
}
  /**
   * Assigns the rhs to the lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   */
  public boolean copyArray(Type rhs)
  {
    //Check for special values arrays have
    if(true == getValue().equalsIgnoreCase(rhs.getValue()))
    {
      Array tarry = (Array)rhs;
      int s = tarry.getSize(1);
      int []e = {0};
      Type t = tarry.getElement(e);
      //Ensure the arrays are the same type
      if(true == t.getType().equalsIgnoreCase(_type))
      {
        //Enforce our rule that the left-hand array must be bigger or equal to rhs
        if(_elements.size() < s)return false;

        /* No resize
        _elements.clear();
        int []as = {s};
        setSize(as);
        */
        for(int x= 0;x < s;x++)
        {	
          e[0] = x;
          Type op = (Type)tarry.getElement(e);
          Type eleY = (Type)_elements.get(x);
          eleY.setValue(op.getValue());
        }
        //invalidate canvas
        /* No resize
        ((ArrayHandler)_parent).onResizeArray(this,_elements.size());
         */
        TypeHandlers ths = _alSys.getTypeHandlers();
        ths.clearCanvas();
        return true;
      } 	
    }
    return false;
  }
  public void assign(Type rhs) throws MismatchedTypeException
  {
    try
    {
      // Valid when the array holds chars, and the rhs is a string.
      SimpleType t = (SimpleType)_elements.get(0);
      if (t._typeID == SimpleType.ST_CHAR)
      {
        t = (SimpleType)rhs;

        if (t._typeID == SimpleType.ST_STR)
        {
          String v = t.getValue();
          
          int myLen = _elements.size();
          int len = v.length();
          
          if (myLen > len)
          {
            for (int i=0; i < len; i++)
              ((Type)_elements.get(i)).setValue(v.substring(i,i+1));
            
            // Null terminator.
            ((Type)_elements.get(len)).setValue("0");

            return;
          }
          else
            throw new MismatchedTypeException("Not enough space in array for assignment");
        }
      }
      else
        if(true == copyArray(rhs))return;
    }
    catch(ClassCastException e)
    {
    }
    
    throw new MismatchedTypeException("Operator invalid when applied to arrays or type mismatch or array too small");
  }
  
  /**
   * Checks if the rhs and lhs are equal.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  public boolean equals(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Checks whether the Type evaluates to true or false.
   * @return a the boolean value of Type.
   */
  public boolean bool()
  {
    return true;
  }
  
  /**
   * Divides the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  public void divide(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Modulos the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  public void modulo(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Subtracts the rhs from the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  public void subtract(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Adds the rhs to the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  public void add(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Checks if the lhs if greater than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  public boolean greaterThan(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Modifies the value of the type to it's inverse (Applicable to numeric types).
   * @return a boolean from the resulting comparison.
   */
  public void negate() throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Multiplies the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */
  public void multiply(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }
  
  /**
   * Checks if the lhs is greater than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  public boolean greaterThanEqualTo(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Operator invalid when applied to arrays");
  }

  /** override of getLastPoint. */
  public Point getLastPoint()
  {
    return ((Type)_elements.get(0)).getLastPoint();
  }
  
  /**
   * Gets the dimension sizes of the Array
   * @param dimensions the number of dimensions.
   */
  public int[] getSize()
  {
    int ret[] = {_elements.size()};
    return ret;
  }
  
}