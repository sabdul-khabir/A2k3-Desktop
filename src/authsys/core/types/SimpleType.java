package authsys.core.types;

import authsys.core.sys.ALSystem;
import authsys.exceptions.MismatchedTypeException;
import authsys.core.interfaces.iOperator;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.SimpleTypeHandler;
import authsys.core.sys.AnimationUtil;

/**
 * A Simple Type.
 * @author Russell Louks
 * @version 1.0
 */
public class SimpleType extends Type implements iOperator
{
  // Supported type enum
  /** char */  
  public static final int ST_CHAR = 0;
  /** integer */  
  public static final int ST_INT  = 1;
  /** boolean */  
  public static final int ST_BOOL = 2;
  /** real */  
  public static final int ST_REAL = 3;
  /** string */  
  public static final int ST_STR  = 4;
  
  /** The String array of type names. */  
  protected static String _typeNames[] =
    {"char","integer","boolean","real","string"};
  /**The String array of default values. */  
  protected static String _defaultValues[] = 
    {"", "0", "true", "0.0", ""};
  /** The type ID. */  
  protected int _typeID;
  
  /**
   * Creates new Pointer.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param value the instance value.
   * @param temporary true for temporary variable, false otherwise.
   */
  public SimpleType(ALSystem sys, TypeHandler parent, String type, String name, String value, boolean temporary)
  {
    super(sys, parent, type, name, value, temporary);
    
    for (_typeID=0; _typeID < _typeNames.length;)
    {
      if (type.compareToIgnoreCase(_typeNames[_typeID])== 0)
        break;
      
      _typeID++;
    }
  }
  
  /**
   * Gets the count of type names.
   * @return a the count of type names.
   */  
  public static int getTypeNameCount()
  {
    return _typeNames.length;
  }
  
  /**
   * Gets the type name at the specified index.
   * @param index the index at which to retrieve the type name.
   * @return a the type name at the specified index.
   */  
  public static String getTypeName(int index)
  {
    return _typeNames[index];
  }
  
  /**
   * Gets the default value for the type name at the specified index.
   * @param index the index at which to retrieve the default value.
   * @return a the default value for the type name at the specified index.
   */  
  public static String getDefaultValueForType(int index)
  {
    return _defaultValues[index];
  }
  
  /**
   * Creates a copy of the current SimpleType.
   * @return a the Type copy.
   */  
  public Type createTempCopy()
  {
    Type clone = new SimpleType(
    _alSys,
    _parent,
    new String((char[])_type.toCharArray().clone()),
    new String((char[])_name.toCharArray().clone()),
    new String((char[])getValue().toCharArray().clone()),
    true);
    
    return clone;
  }
  
  /**
   * Checks whether the Type evaluates to true or false.
   * @return a the boolean value of Type.
   */  
  public boolean bool()
  {
    if (isNumeric(this))
    {
      if (_typeID == ST_INT)
        return (!getValue().equals("0"));
      
      double d = Double.parseDouble(getValue());
      return (d > 0d || d < 0d);
    }
    
    if (_typeID == ST_BOOL)
      return (Integer.parseInt(getValue()) == 1);
  
    // string case (non-null string = true)
    return getValue() != "";
  }
  
  /**
   * Checks if the rhs and lhs are equal.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */  
  public boolean equals(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");
    
    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);

    // TODO handle doubles compared to ints (check modulus).
    return (getValue().compareTo(rhs.getValue()) == 0);
  }
  
  /**
   * Checks if the lhs is less than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types
   * @return a boolean from the resulting comparison.
   */ 
  public boolean lessThan(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    if (isNumeric(this))
    {
      double dlhs = Double.parseDouble(getValue());
      double drhs = Double.parseDouble(rhs.getValue());
      return (dlhs < drhs);
    }
    
    return (getValue().compareTo(rhs.getValue()) < 0);
  }
  
  /**
   * Checks if the lhs if greater than the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */  
  public boolean greaterThan(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    if (isNumeric(this))
    {
      double dlhs = Double.parseDouble(getValue());
      double drhs = Double.parseDouble(rhs.getValue());
      return (dlhs > drhs);
    }
    
    return (getValue().compareTo(rhs.getValue()) > 0);
  }
  
  /**
   * Checks if the lhs is less than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */ 
  public boolean lessThanEqualTo(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return (lessThan(rhs) || equals(rhs));
  }
  
  /**
   * Checks if the lhs is greater than or equal to the rhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   * @return a boolean from the resulting comparison.
   */  
  public boolean greaterThanEqualTo(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");

    AnimationUtil au = new AnimationUtil(_alSys);
    au.animateComparison(this, rhs);
    
    return greaterThan(rhs) || equals(rhs);
  }
  
  /**
   * Assigns the rhs to the lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void assign(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");
    
    // Special case format if real.
    if (_typeID == ST_REAL)
      setValue(String.valueOf(Double.parseDouble(rhs.getValue())));
    else
      setValue(rhs.getValue());
  }
  
  /**
   * Divides the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void divide(Type rhs) throws MismatchedTypeException
  {
    if (!isNumeric(this))
      throw new UnsupportedOperationException();
    
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");
    
    //TODO is loss of precision ok when double mixed with integer?
    
    double dlhs = Double.parseDouble(getValue());
    double drhs = Double.parseDouble(rhs.getValue());
    
    if (((SimpleType)rhs)._typeID == ST_INT && Integer.parseInt(rhs.getValue()) == 0)
      throw new UnsupportedOperationException("Division by zero");
    
    dlhs = dlhs / drhs;
    
    if (_typeID == ST_INT)
      setValue(String.valueOf((int)dlhs));
    else
      setValue(String.valueOf(dlhs));
    
    _modified = true;    
  }
  
  /**
   * Modulos the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */ 
  public void modulo(Type rhs) throws MismatchedTypeException
  {
    if (!isNumeric(this))
      throw new UnsupportedOperationException();
    
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");
    
    // modulo only valid on ints.
    int dlhs, drhs;
    try
    {
      dlhs = Integer.parseInt(getValue());
      drhs = Integer.parseInt(rhs.getValue());
    }
    catch(NumberFormatException nfe)
    {
      throw new MismatchedTypeException("Operation supported on integers only");
    }
    
    //TODO div by zero?
    dlhs = dlhs % drhs;
    setValue(String.valueOf(dlhs));
    
    _modified = true;    
  }
  
  /**
   * Subtracts the rhs from the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void subtract(Type rhs) throws MismatchedTypeException
  {
    if (!isNumeric(this))
      throw new UnsupportedOperationException();
    
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");
    
    //TODO is loss of precision ok when double mixed with integer?
    
    double dlhs = Double.parseDouble(getValue());
    double drhs = Double.parseDouble(rhs.getValue());
    
    dlhs = dlhs - drhs;
    
    if (_typeID == ST_INT)
      setValue(String.valueOf((int)dlhs));
    else
      setValue(String.valueOf(dlhs));
    
    _modified = true;    
  }
  
  /**
   * Adds the rhs to the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void add(Type rhs) throws MismatchedTypeException
  {
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");

    if (_typeID == ST_STR)
    {
      setValue(getValue() + rhs.getValue());
      return;
    }

    if (!isNumeric(this))
      throw new UnsupportedOperationException();
    
    //TODO is loss of precision ok when double mixed with integer?
    
    double dlhs = Double.parseDouble(getValue());
    double drhs = Double.parseDouble(rhs.getValue());
    
    dlhs = dlhs + drhs;
    
    if (_typeID == ST_INT)
      setValue(String.valueOf((int)dlhs));
    else
      setValue(String.valueOf(dlhs));
  }
  
  /**
   * Multiplies the rhs with the lhs and assigns value to lhs.
   * @param rhs the rhs of a expresion to be evaluated against the lhs.
   * @throws MismatchedTypeException when lhs and rhs are not matched types.
   */  
  public void multiply(Type rhs) throws MismatchedTypeException
  {
    if (!isNumeric(this))
      throw new UnsupportedOperationException();
    
    //TODO shortcircuit evaluation ok in JAVA?
    if (!isTypeSimple(rhs) || !isTypeCompatible((SimpleType)rhs))
      throw new MismatchedTypeException("Type Mismatch");
       
    double dlhs = Double.parseDouble(getValue());
    double drhs = Double.parseDouble(rhs.getValue());
    
    //TODO div by zero?
    dlhs = dlhs * drhs;
    
    if (_typeID == ST_INT)
      setValue(String.valueOf((int)dlhs));
    else
      setValue(String.valueOf(dlhs));
    
    _modified = true;    
  }
  
  /**
   * Checks whether the specified Type is an instance of SimpleType.
   * @param type the Type to check.
   * @return a boolean from the resulting comparison.
   */  
  private boolean isTypeSimple(Type type)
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
    
    return true;
  }
  
  /**
   * Checks whether the specified Type is compatible with SimpleType.
   * @param type the Type to check.
   * @return a boolean from the resulting comparison.
   */  
  protected boolean isTypeCompatible(SimpleType type)
  {
    if (_typeID == type._typeID)
      return true;
    
    if (_typeID == ST_REAL && type._typeID == ST_INT)
      return true;
    
    if (_typeID == ST_STR && type._typeID == ST_CHAR)
      return true;
    
    return false;
  }
  
  /**
   * Checks whether the specified Type is numeric in nature.
   * @param type the Type to check.
   * @return a boolean from the resulting comparison.
   */  
  protected boolean isNumeric(SimpleType type)
  {
    if (type._typeID == ST_INT || type._typeID == ST_REAL)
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
    if (!isNumeric(this))
      throw new MismatchedTypeException("Negation not supported on this type.");
  
    if (_typeID == ST_INT)
    {
      int v = -Integer.parseInt(getValue());
      setValue(String.valueOf(v));
    }
    else
    {
      double v = -Double.parseDouble(getValue());
      setValue(String.valueOf(v));
    }
  }
  
}


