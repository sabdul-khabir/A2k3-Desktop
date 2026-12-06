package authsys.core.types;

import java.awt.Color;
import java.awt.Point;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Stack;
import authsys.core.sys.ALSystem;
import authsys.exceptions.NotAPointerException;
import authsys.exceptions.MismatchedTypeException;
import authsys.exceptions.UnsupportedOperatorException;
import authsys.core.interfaces.iProperty;
import authsys.core.types.SimpleType;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.TypeHandlers;
import authsys.core.handlers.PointerHandler;
import authsys.core.handlers.ALStackHandler;
import authsys.core.sys.AnimationUtil;

/**
 * A type to emulate a stack.
 * @author Natalie Wiser
 * @version 1.0
 */

public class ALStack extends Type implements iProperty
{
  /** The type name. */
  public static final String _typeName = "ALStack";

  /** The elements in the ALStack */
  private Stack _items = null;
 
  /**
   * Creates a new ALStack.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param temporary true for temporary variable, false otherwise.
   */
  public ALStack(ALSystem sys, TypeHandler parent, String type, String name, boolean temporary)
  {
    super(sys, parent, type, name, "0", temporary);
    _items = new Stack();
  }


  /**
   * Draws the cell for the Stack object
   * @param x is the x position to draw at
   * @param y is the y position to draw at
   */
  public void draw(Graphics2D g, int x, int y)
  {
    int count = _items.size();

    for (int i = 0; i < count; i++)
    {
      Type t = (Type)_items.get(i);
      t._needsRepaint = true;
      t.bufferedDraw(g, x + i * t.getWidth(), y);
    }
  }
 
  

/**
 * Adds and element to the Stack
 * @param t is the type to add to the stack.
 */
 public void setElement(Type t)
  {
    Type newtype = null;
    TypeHandlers ths = _alSys.getTypeHandlers();
    int size = _items.size();

    //newtype must have a different name because vars of the same name are not
    //allowed in the same scope*/
    newtype = ths.createInstance(t._type, ""+_name+t._name+size, null, true);
    _items.push(newtype);

    newtype.setValue(t.getValue());
    ths.sendMessage(_typeName,"Graph",null,0,Integer.parseInt(t.getValue()),null);
    ((ALStackHandler)_parent).onResizeStack(this,_items.size());
  }


 
 /**
   * Get an element in the stack
   * @param x is the index of the element to retrieve.
   * @return Returns the type at that index.
   */
  public Type getElement(int x)
  {
  	return (Type)_items.get(x);
  }

 
  
  
  /**
   * Removes the top item in the stack
   */
  public void removeFront()
  {
    Type t = (Type)_items.pop();
    t.destroy();
    ((ALStackHandler)_parent).onResizeStack(this,_items.size());
    //TypeHandlers ths = _alSys.getTypeHandlers();
    //ths.sendMessage(_typeName,"Graph",null,2,Integer.parseInt(t.getValue()),null);
  }

/**
 * Get the Stack Size
 * @return Returns the size of the stack
 */
  public int getSize()
  {
    return _items.size();
  }

  /**
   * Get the element at the top of the stack.
   * @return Returns the element at the top
   */
  public Type getFront()
  {
    return (Type)_items.pop();
  }

  /**
   * Creates a temp copy
   * @return Returns a temporary copy of this type.
   */
  public Type createTempCopy()
  {
    Type clone = new ALStack(
    _alSys,
    _parent,
    new String((char[])_name.toCharArray().clone()),
    new String((char[])getValue().toCharArray().clone()),
    true);

    for (int x = 0;x < _items.size(); x++)
	    ((ALStack)clone).setElement(getElement(x));
    System.out.println("CLONE");
    return clone;
  }

  /****************************IMPLEMENT iProperty****************************
  /**
   * Gets the ID specified by the property name.
   * @param propertyName the property name.
   * @return the ID associated with the property name specified.
   */
  public int getID(String propertyName)
  {
    if (propertyName.equalsIgnoreCase("Push"))
      return 0;
    if (propertyName.equalsIgnoreCase("Pop"))
      return 1;
    if (propertyName.equalsIgnoreCase("IsEmpty"))
      return 2;
    return -1;
  }


  /**
   * Gets the property specified by the property ID
   * and an array of Type arguments.
   * @param propID the property ID.
   * @param arguments the array of Type arguments.
   * @throws UnsupportedOperatorException when the property is unsupported.
   * @return a the type returned by the property.
   */
  public Type getProperty(int propID, Type[] arguments) throws UnsupportedOperatorException
  {
    //An error should occur if the wrong propID is encountered
    if (propID < 0 || propID > 2)
      throw new UnsupportedOperatorException("No such property or method");

    TypeHandlers ths = _alSys.getTypeHandlers();


    //Push operation.  This will push an element onto the stack.
    if (propID == 0)
     {
       if (arguments.length == 1)
      {
	setElement(arguments[0]);
      }
      return null;
    }
  
    //Pop - takes no arguments , returns Type at the top of the stack
    if (propID == 1)//Pop
    {
      if (arguments.length == 0)
      {
        String s = ((Type)getFront()).getValue();
        ths.sendMessage(_typeName,"Graph",null,1,Integer.parseInt(s),null);
        Type t=new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT),"temp",s,true);
        return t;
      }
      return null;
    }
    //IsEmpty has no arguements , returns a  SimpleType(boolean)
    if (propID == 2)//IsEmpty
    {
      if (arguments.length == 0)
      {
        String s = Integer.toString((_items.isEmpty())?1:0);
        //ths.sendMessage(_typeName,"Graph",null,3,(_items.isEmpty())?1:0,null);//ST_BOOL
	  ths.sendMessage(_typeName,"Graph",null,2,(_items.isEmpty())?1:0,null);
        Type t = new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT), "temp",s,true);
	return t;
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
    for (int i=0; i < _items.size(); i++)
    {
      ((Type)_items.get(i)).invalidate(invalid);
    }
  }

  /** override of getLastPoint. */
  public Point getLastPoint()
  {
    if(false == _items.isEmpty())
     return ((Type)_items.get(0)).getLastPoint();

    return new Point(0,0);
  }
}//end class
