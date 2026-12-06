package authsys.core.types;

import java.awt.Color;
import java.awt.Point;
import authsys.core.sys.ALSystem;
import authsys.exceptions.NotAPointerException;
import authsys.exceptions.MismatchedTypeException;
import authsys.core.interfaces.iOperator;
import authsys.core.types.SimpleType;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.PointerHandler;
import authsys.core.sys.AnimationUtil;

/**
 * An implementation of the Type class for creating and using Pointers.
 * @author Russell Louks
 * @version 1
 */
public class Pointer extends Type implements iOperator
{
  /** The type name. */  
  public static final String _typeName = "Pointer";
  
  private AnimationUtil _animUtil = null;
  
  /**
   * Creates new Pointer.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param temporary true for temporary variable, false otherwise.
   */
  public Pointer(ALSystem sys, TypeHandler parent, String name, String value, boolean temporary)
  {
    super(sys, parent, _typeName, name, value, temporary);
    _bgColor = Color.lightGray;
    _fgColor = Color.gray;
  }
  
  // Override of Type.setValue.
  public void setValue(String v)
  {
    super.setValue(v);
    
    int memAdr = Integer.parseInt(getValue());
    if (memAdr >= 0 && _lastPoint.x >= 0  && _temporary == false)
    {
      if (_animUtil == null)
        _animUtil = new AnimationUtil(_alSys);
      
      Type other = _alSys.getMemory().getTypeFromAddr(memAdr);
      Type byRef = other.getBoundType();
      if (byRef != null)
        other = byRef;
      
      Point ptTo = (Point)other.getLastPoint().clone();
      Point ptFrm = (Point)_lastPoint.clone();
      
      // Drawn once?
      if (ptTo.x >= 0 && ptFrm.x >= 0)
      {
        int w = other.getWidth();
        int h = other.getHeight();
        
        ptFrm.translate(_width/2, _height/2);
        ptTo.translate(w/2, h/2);
        
        _animUtil.animateArrow(ptFrm, ptTo);
      }
      
    }
  }
  
  /**
   * Create a copy of the Pointer.
   * Passes a reference to the ALSystem instead of cloning it.
   * @return a you must cast this to a Type.
   */
  public Type createTempCopy()
  {
    Type clone = new Pointer(
    _alSys,
    _parent,
    new String((char[])_name.toCharArray().clone()),
    new String((char[])getValue().toCharArray().clone()),
    true);

    return clone;
  }
  
  /**
   * Returns the value of the Pointer.
   * @return a the value of the Pointer as a Type.
   */  
  public Type valueOf()
  {
    if (!getValue().equalsIgnoreCase("null"))
    {
      int adrs = Integer.parseInt(getValue(), 10);
      return _alSys.getMemory().getTypeFromAddr(adrs);
    }
    
    return null;
  }
  
  /**
   * Checks whether the Pointer evaluates to true or false.
   * @return a the boolean value of Type.
   */
  public boolean bool()
  {
    return getValue() != "null";
  }
  
  /**
   * Checks if the rhs and lhs are equal.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */  
  public boolean equals(Type rhs) throws MismatchedTypeException
  {
    if (!isPointer(rhs))
        throw new MismatchedTypeException("RHS not a pointer");

    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("Not valid with null pointer");
    
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return (ilhs == irhs);
  }
  
  /**
   * Checks if the lhs is less than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types
   * @return a boolean from the resulting comparison.
   */
  public boolean lessThan(Type rhs) throws MismatchedTypeException
  {
    if (!isPointer(rhs))
        throw new MismatchedTypeException("RHS not a pointer");

    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("Not valid with null pointer");
    
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());
    
    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return (ilhs < irhs);
  }
  
  /**
   * Checks if the lhs if greater than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */ 
  public boolean greaterThan(Type rhs) throws MismatchedTypeException
  {
    if (!isPointer(rhs))
        throw new MismatchedTypeException("RHS not a pointer");

    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("Not valid with null pointer");
    
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return (ilhs > irhs);
  }
  
  /**
   * Checks if the lhs is less than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */  
  public boolean lessThanEqualTo(Type rhs) throws MismatchedTypeException
  {
    if (!isPointer(rhs))
        throw new MismatchedTypeException("RHS not a pointer");

    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("Not valid with null pointer");
    
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return (ilhs <= irhs);
  }
  
  /**
   * Checks if the lhs is greater than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */  
  public boolean greaterThanEqualTo(Type rhs) throws MismatchedTypeException
  {
    if (!isPointer(rhs))
        throw new MismatchedTypeException("RHS not a pointer");
        
    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("Not valid with null pointer");
    
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return (ilhs >= irhs);
  }
  
  /**
   * Assigns the rhs to the lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */ 
  public void assign(Type rhs) throws MismatchedTypeException
  {
    if (!isPointer(rhs))
      throw new MismatchedTypeException("RHS not a pointer");
    
    setValue(rhs.getValue());
  }
  
  /**
   * Divides the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void divide(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Division not supported on pointers");
  }
  
  /**
   * Modulos the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void modulo(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Modulo not supported on pointers");
  }
  
  /**
   * Subtracts the rhs from the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void subtract(Type rhs) throws MismatchedTypeException
  {
    if (!isInteger(rhs))
      throw new MismatchedTypeException("Pointer arithmetic with integers only");
    
    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("Not valid with null pointer");
   
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());
    
    setValue(String.valueOf(ilhs - irhs));
    
    _modified = true;    
  }
  
  /**
   * Adds the rhs to the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void add(Type rhs) throws MismatchedTypeException
  {
    if (!isInteger(rhs))
      throw new MismatchedTypeException("Pointer arithmetic with integers only");

    if (getValue().equalsIgnoreCase("null") || rhs.getValue().equalsIgnoreCase("null"))
      throw new MismatchedTypeException("No valid with null pointer");
    
    int ilhs = Integer.parseInt(getValue());
    int irhs = Integer.parseInt(rhs.getValue());
    
    setValue(String.valueOf(ilhs + irhs));

    _modified = true;
  }
  
  /**
   * Multiplies the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void multiply(Type rhs) throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Multiplication not supported on pointers");
  }
  
  /**
   * Checks whether the specified Type is a Pointer.
   * @param type the Type to check.
   * @return a boolean from the resulting comparison.
   */  
  private boolean isPointer(Type type)
  {
    Pointer other;
    try
    {
      other = (Pointer)type;
    }
    catch (ClassCastException cce)
    {
      return false;
    }
    
    return true;
  }
  
  /**
   * Checks whether the specified Type is an integer.
   * @param type the Type to check.
   * @return a boolean from the resulting comparison.
   */  
  private boolean isInteger(Type type)
  {
    SimpleType other;
    try
    {
      other = (SimpleType)type;
    }
    catch (ClassCastException cce)
    {
      return false;
    }
    
    if (type._type.compareTo(SimpleType.getTypeName(SimpleType.ST_INT)) == 0)
      return true;
    
    return false;
  }
  
  /** Destroys the Type and frees the memory it resides in.  */
  public void destroy()
  {
    super.destroy();
  }
  
  /**
   * Checks if the lhs is greater than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */
  public void negate() throws MismatchedTypeException
  {
    throw new MismatchedTypeException("Negation not supported on pointers");
  }
  
}
