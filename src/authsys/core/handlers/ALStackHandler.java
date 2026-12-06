package authsys.core.handlers;

import authsys.core.sys.ALSystem;
import authsys.core.types.Array;
import authsys.exceptions.MismatchedTypeException;
import authsys.core.types.Type;
import authsys.core.types.ALStack;
import authsys.core.interfaces.iOperator;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Point;
import java.awt.Dimension;
import java.awt.Image;
import java.util.ArrayList;
import java.awt.Color;

/**
 * A handler for the ALStack.
 * @author Sulaiman Abdul-Khabir
 * @version 1.0
 */
public class ALStackHandler extends TypeHandler
{
  
  /** Creates new ArrayHandler */
  public ALStackHandler()
  {
  }
  
  /** 
   * Initializes the ArrayHandler.
   * @param sys the reference to the ALSystem object.
   */
  public void construct(ALSystem sys)
  {
    super.construct(sys);
  }
  
  /**
   * Queries the ALQueueHandler to see whether it supports the specific
   * type specified.
   * @param typeName the type name.
   * @return a returns -1 if Type not supported.
   */  
  int queryType(String typeName)
  {
    if (typeName.compareToIgnoreCase(ALStack._typeName) == 0)
      return 0;

    return -1;
  }
  
  /**
   * Creates a new instance of ALStack Type
   * @param typeID the Type
   * @param instanceName the name of the instance.
   * @param bExternal true for external, false otherwise.
   * @return a the Type
   */
  Type createInstance(int typeID, String instanceName, boolean bExternal)
  {
    if (typeID == 0)
    {
      ALStack t = new ALStack(_alSys, this,ALStack._typeName, instanceName, false);
    
      if (!bExternal)
      {
        _types.add(t);
        int i = _alSys.getCanvasAllocator().lease(new Dimension(400,55));
        _leasedCookies.add(Integer.valueOf(i));        
      }
      
      return t;
    }
    
    return null;
  }
  
  /**
   * Does the drawing for an Array object.
   * @throws Exception at attempt to get space from CanvasAllocator.
   */  
  void draw(Graphics2D g) throws Exception
  {

    for (int i=0; i < _types.size(); i++)
    {
      java.awt.Rectangle r = new java.awt.Rectangle();
      r = _alSys.getCanvasAllocator().getRect(((Integer)_leasedCookies.get(i)).intValue());
      
      g.setColor(Color.white);
      g.drawRoundRect(r.x+5, r.y+5, r.width-5, r.height-5, 20, 20);
      ALStack type = (ALStack)_types.get(i);
      type.draw(g, r.x + 10, r.y + 10);
    }      
  }
  
  // Type events.
  /**
   * Handles resizing the Stack
   * @param ary the Stack to resize.
   * @param newSize the new size for the Stack.
   */  
  public void onResizeStack(ALStack ary, int newSize)
  {
    ALStack type = null;
    
    // Scan for matching Array instance.
    int i;
    for (i=0; i < _types.size(); i++)
    {
      type = (ALStack)_types.get(i);
      if (((Object)type).equals(ary))
          break;
    }

    int index = 0;
    Type containedElement = null;
	// Be sure to check if the stack is empty
    if(type.getSize() > 0)
      containedElement = type.getElement(index);
	
	
   }
}
