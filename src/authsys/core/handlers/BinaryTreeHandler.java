package authsys.core.handlers;

import authsys.core.sys.ALSystem;
import authsys.core.types.Array;
import authsys.core.types.BinaryTree;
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
import java.awt.Composite;
import java.awt.AlphaComposite;

/**
 * A handler for BinaryTree types.
 * @author Sulaiman Abdul-Khabir
 * @version 1.0
 */
public class BinaryTreeHandler extends TypeHandler
{

  /** Creates new BinaryTreeHandler */
  public BinaryTreeHandler()
  {
  }

  /** 
  * Initializes the BinaryTreeHandler.
  * @param sys the reference to the ALSystem object.
  */
  public void construct(ALSystem sys)
  {
    		super.construct(sys);//Initializes the animation utility
  }

  /**
   * Queries the BinaryTreeHandler to see whether it supports the specific
   * type specified.
   * @param typeName the type name.
   * @return a returns -1 if Type not supported.
   */  
  int queryType(String typeName)
  {
    if (typeName.compareToIgnoreCase(BinaryTree._typeName) == 0)
      return 0;
    
    return -1;
  }

  /**
   * Creates a new instance of the BinaryTree type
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
      t = new BinaryTree(_alSys, this,BinaryTree._typeName, instanceName,false);

      if (!bExternal)
      {
        _types.add(t);
        int i = _alSys.getCanvasAllocator().lease(new Dimension(t.getWidth()+350,t.getHeight()+350));
        _leasedCookies.add(Integer.valueOf(i));
      }
    }
    
    return t;
  }

  /**
   * Resize the graph dimensions
   * @param t is graph to resize.
   */
  public void onReSize(BinaryTree t)
  {
	BinaryTree type = null;
    // Scan for matching BinaryTree instance.
    int i;
    for (i=0; i < _types.size(); i++)
    {
      type = (BinaryTree)_types.get(i);
      if (((Object)type).equals(t))
          break;
    }   

    try
    {
      int lot = ((Integer)_leasedCookies.get(i)).intValue();
      // Resize to item width * number of items in the array.
      _alSys.getCanvasAllocator().change(lot, new Dimension(t.getWidth()+1,t.getHeight()+1));
    }
    catch(Exception e)
    {
    }
  }
  /**
   * Draws a graph object to the canvas
   * @throws Exception at attempt to get space from the CanvasAllocator.
   */  
  void draw(Graphics2D g) throws Exception
  {

    for (int i=0; i < _types.size(); i++)
    {
      java.awt.Rectangle r = new java.awt.Rectangle();
      r = _alSys.getCanvasAllocator().getRect(((Integer)_leasedCookies.get(i)).intValue());

      g.setColor(Color.white);
      g.drawRoundRect(r.x+3, r.y+3, r.width-3, r.height-3, 20, 20);
      
      BinaryTree type = (BinaryTree)_types.get(i);
      type.draw(g, r.x+10, r.y+10);
    }
  }

  /** Tears down and deallocates all types used in handler  */
  public void destroy()
  {
    super.destroy();
  }

}
