package authsys.core.handlers;

import authsys.core.sys.ALSystem;
import authsys.core.types.Array;
import authsys.exceptions.MismatchedTypeException;
import authsys.core.types.Type;
import authsys.core.interfaces.iOperator;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Point;
import java.awt.Dimension;
import java.awt.Image;
import java.util.ArrayList;
import java.awt.Color;

/**
 * A handler for Array types.
 * @author Russell Louks
 * @version 1.0
 */
public class ArrayHandler extends TypeHandler
{
  /** The Type handled by this ArrayHandler */  
  protected String _arrayType;
  
  /** Creates new ArrayHandler */
  public ArrayHandler()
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
   * Queries the ArrayHandler to see whether it supports the specific
   * type specified.
   * @param typeName the type name.
   * @return a returns -1 if Type not supported.
   */  
  int queryType(String typeName)
  {
    int length = typeName.length();
    
    if (length < 3)
      return -1;
       
    if (typeName.substring(length-2).equalsIgnoreCase("[]"))
    {
      _arrayType = typeName.substring(0, length-2);
      return 0;
    }
    
    return -1;
  }
  
  /**
   * Creates a new instance of ArrayType
   * @param typeID the Type
   * @param instanceName the name of the instance.
   * @param bExternal true for external, false otherwise.
   * @return a the Type
   */ 
  Type createInstance(int typeID, String instanceName, boolean bExternal)
  {
    if (typeID == 0)
    {
      Array t = new Array(_alSys, this, _arrayType, instanceName, false);
    
      if (!bExternal)
      {
        _types.add(t);
        int i = _alSys.getCanvasAllocator().lease(new Dimension(10,10));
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
      g.drawRoundRect(r.x+5, r.y+5, r.width-10, r.height-10, 20, 20);
      
      Array type = (Array)_types.get(i);
      type.draw(g, r.x + 10, r.y + 10);
    }      
  }
  
  // Type events.
  /**
   * Handles resizing the Array.
   * @param ary the Array to resize.
   * @param newSize the new size for the Array.
   */  
  public void onResizeArray(Array ary, int newSize)
  {
    Array type = null;
    
    // Scan for matching Array instance.
    int i;
    for (i=0; i < _types.size(); i++)
    {
      type = (Array)_types.get(i);
      if (((Object)type).equals(ary))
          break;
    }      
    
    int index[] = {0};
    Type containedElement = type.getElement(index);
    
    try
    {
      int lot = ((Integer)_leasedCookies.get(i)).intValue();
      // Resize to item width * number of items in the array.
      _alSys.getCanvasAllocator().change(lot, new Dimension(containedElement.getWidth() * newSize + 20, type.getHeight() + 20));
    }
    catch(Exception e)
    {
    }
  }
  
  /**
   * Handles swapping two indicies in the Array.
   * @param ary1 the first index.
   * @param ary2 the second index.
   */  
  public void onSwap(Array ary, int idx1, int idx2)  
  {
    int dim[] = {idx1};  
    Type t1 = ary.getElement(dim);
    dim[0] = idx2;
    Type t2 = ary.getElement(dim);
    
    int elementWidth = t1.getWidth();
    int elementHeight = t1.getHeight();
    
    int cookie = ((Integer)_leasedCookies.get(leaseIDFromInstance(ary))).intValue();
    
    Rectangle arrayRect = null;
    try
    {
      arrayRect = _alSys.getCanvasAllocator().getRect(cookie);
    }
    catch (Exception e){}
    
    Rectangle r1 = new Rectangle(arrayRect.x + elementWidth * idx1, arrayRect.y, elementWidth, elementHeight);
    Rectangle r2 = new Rectangle(arrayRect.x + elementWidth * idx2, arrayRect.y, elementWidth, elementHeight);
    Point[] path = new Point[4];
    path[0] = new Point(r1.x, r1.y);
    path[1] = new Point(r1.x, r1.y + t1.getHeight());
    path[2] = new Point(r2.x, r2.y + t1.getHeight());
    path[3] = new Point(r2.x, r2.y);
    
    _animUtil.animateSwap(t1, t2, path);
  }
  
  /** Tears down and deallocates all types used in handler  */
  public void destroy()
  {
    super.destroy();
  }
  
  protected int leaseIDFromInstance(Array ary)
  {
    // Scan for matching Array instance.
    int x = -1;
    
    for (int i=0; i < _types.size(); i++)
    {
      Type type = (Array)_types.get(i);
      if (type.equals(ary))
      {
        x = i;
        break;
      }
    }      
    
    return x;
  }
  
}