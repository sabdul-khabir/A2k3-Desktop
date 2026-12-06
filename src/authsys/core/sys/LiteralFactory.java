/*
 * LiteralFactory.java
 *
 * Created on February 23, 2002, 10:51 PM
 */

package authsys.core.sys;
import authsys.core.types.Type;
import authsys.core.types.SimpleType;

/**
 * Does
 * @author rlouks
 * @version 1
 */
public class LiteralFactory
{
  /**
   * Is
   */  
  protected ALSystem   _alSys;
  
  /**
   * Creates new LiteralFactory
   * @param sys is a
   */
  public LiteralFactory(ALSystem sys)
  {
    _alSys = sys;
  }
  
  /**
   * Does
   * @param literal is a
   * @return a
   */  
  public Type getType(String literal)
  {
    StringBuffer lit = new StringBuffer(literal);
    
    // If first char is quote, assume string.
    if (literal.substring(0, 1).compareTo("\"") == 0)
    {
      String trimed = lit.substring(1, lit.length()-1);
      return new SimpleType(_alSys, null, SimpleType.getTypeName((trimed.length() == 1) ? SimpleType.ST_CHAR : SimpleType.ST_STR), "temp", trimed.toString(), true);
    }

    if (literal.compareToIgnoreCase("TRUE") == 0)
    {
      return new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_BOOL), "temp", "1", true);
    }
    
    if (literal.compareToIgnoreCase("FALSE") == 0)
    {
      return new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_BOOL), "temp", "0", true);
    }
        
    // Numeric
    try
    {
      Integer i = Integer.valueOf(literal);
      // Integer
      return new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT), "temp", lit.toString(), true);
    }
    catch(NumberFormatException eNotInt)
    {
      try
      {
        Double d = Double.valueOf(literal);

        // Real
        return new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_REAL), "temp", lit.toString(), true);
      }
      catch(NumberFormatException eNotDouble)
      {
      }
    }
    
    return null;
  }
  
}





