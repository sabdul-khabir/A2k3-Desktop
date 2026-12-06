package authsys.core.handlers;

import java.util.ArrayList;
import java.awt.Graphics2D;
import java.awt.Dimension;
import authsys.core.sys.ALSystem;
import authsys.core.types.Type;
import authsys.core.types.Pointer;

/**
 * A TypeHandler that handles Pointer Types.
 * @author Russell Louks
 * @version 1.0
 */
public class PointerHandler extends TypeHandler
{
  /** Creates new PointerHandler */
  public PointerHandler()
  {
  }
  
  /**
   * Draws a pointer object to the canvas
   * @throws Exception at attempt to get space from the CanvasAllocator.
   */  
  void draw(Graphics2D g) throws Exception
  {
    for (int i=0; i < _types.size(); i++)
    {
      java.awt.Rectangle r = new java.awt.Rectangle();
      r = _alSys.getCanvasAllocator().getRect(((Integer)_leasedCookies.get(i)).intValue());
      Pointer type = (Pointer)_types.get(i);
      type.bufferedDraw(g, r.x+10, r.y+10);
    }
  }
  
  /**
   * Queries the PointerHandler to see whether it supports the specific
   * type specified.
   * @param typeName the type name.
   * @return a returns -1 if Type not supported.
   */  
  int queryType(String typeName)
  {
    if (typeName.compareToIgnoreCase(Pointer._typeName) == 0)
      return 0;
    
    return -1;
  }
  
  /**
   * Creates a new instance of the Pointer type
   * @param typeID the Type
   * @param instanceName the name of the instance.
   * @param bExternal true for external, false otherwise.
   * @return a the Pointer Type.
   */  
  Type createInstance(int typeID, String instanceName, boolean bExternal)
  {
    Type t = null;
    
    if (typeID == 0)
    {
      t = new Pointer(_alSys, this, instanceName, "null", false);

      if (!bExternal)
      {
        _types.add(t);
        int i = _alSys.getCanvasAllocator().lease(new Dimension(t.getWidth()+20,t.getHeight()+20));
        _leasedCookies.add(Integer.valueOf(i));
      }
    }
    
    return t;
  }
  
  /** Tears down and deallocates all types used in handler  */
  public void destroy()
  {
    super.destroy();
  }
  
}