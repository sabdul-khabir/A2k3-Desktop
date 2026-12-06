package authsys.core.handlers;

import java.awt.Graphics2D;
import java.awt.Dimension;
import authsys.core.sys.ALSystem;
import authsys.core.types.Type;
import authsys.core.types.SimpleType;
import java.util.ArrayList;

/**
 * The Simple Type Handler.
 * @author Russell Louks
 * @version 1.0
 */
public class SimpleTypeHandler extends TypeHandler
{
  /** Creates new SimpleTypeHandler */
  public SimpleTypeHandler()
  {
  }
  
  /**
   * Initializes the SimpleTypeHandler.
   * @param sys the reference to the ALSystem object.
   */
  public void construct(ALSystem sys)
  {
    super.construct(sys);
  }
  
  /**
   * Draws the SimpleTypes.
   * @throws Exception at attempt to get space from CanvasAllocator.
   */ 
  void draw(Graphics2D g) throws Exception
  {
    for (int i=0; i < _types.size(); i++)
    {
      java.awt.Rectangle r = new java.awt.Rectangle();
      r = _alSys.getCanvasAllocator().getRect(((Integer)_leasedCookies.get(i)).intValue());
      SimpleType type = (SimpleType)_types.get(i);
      type.bufferedDraw(g, r.x+10, r.y+10);
    }
  }
  
  /**
   * Creates a new instance of SimpleType
   * @param typeID the Type
   * @param instanceName the name of the instance.
   * @param bExternal true for external, false otherwise.
   * @return a the Type
   */   
  Type createInstance(int typeID, String instanceName, boolean bExternal)
  {
    // TODO validate typeID range.
      
    SimpleType t = new SimpleType(_alSys, this, SimpleType.getTypeName(typeID), instanceName, SimpleType.getDefaultValueForType(typeID), false);
    
    if (!bExternal)
    {
      _types.add(t);
      int i = _alSys.getCanvasAllocator().lease(new Dimension(t.getWidth()+20,t.getHeight()+20));
      _leasedCookies.add(Integer.valueOf(i));
    }
    
    return t;
  }
  
  /**
   * Queries the SimpleTypeHandler to see whether it supports the specific
   * type specified.
   * @param typeName the type name.
   * @return a returns -1 if Type not supported.
   */  
  int queryType(String typeName)
  {
    int count = SimpleType.getTypeNameCount();
    for (int i=0; i < count; i++)
    {
      if (typeName.equalsIgnoreCase(SimpleType.getTypeName(i)))
        return i;
    }
    
    // Type not found.
    return -1;
  }
  
  /** Tears down and deallocates all types used in handler  */
  public void destroy()
  {
    super.destroy();
  }
}