package authsys.core.types;

import java.awt.Color;
import java.awt.Point;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.LinkedList;
import authsys.core.sys.ALSystem;
import authsys.exceptions.NotAPointerException;
import authsys.exceptions.MismatchedTypeException;
import authsys.exceptions.UnsupportedOperatorException;
import authsys.core.interfaces.iProperty;
import authsys.core.types.SimpleType;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.TypeHandlers;
import authsys.core.handlers.PointerHandler;
import authsys.core.handlers.ALQueueHandler;
import authsys.core.sys.AnimationUtil;

/**
 * A Type to emulates a queue.
 * @author Sulaiman Abdul-Khabir
 * @version 1.0
 */
public class ALQueue extends Type implements iProperty
{
  /** The type name. */  
  public static final String _typeName = "ALQueue";

  /** The elements in the ALQueue. */
  private LinkedList _items = null;

  /**
   * Creates new ALQueue.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param temporary true for temporary variable, false otherwise.
   */
  public ALQueue(ALSystem sys, TypeHandler parent, String type, String name, boolean temporary)
  {
    super(sys, parent, type, name, "0", temporary);
    _items = new LinkedList();
  }
  /**
   * Draws the cell for the Array object
   * @param x is the x position to draw at.
   * @param y is the y position to draw at.
   */
  public void draw(Graphics2D g, int x, int y)
  {
    int count = _items.size();

    for (int i=0; i < count; i++)
    {
      Type t = (Type)_items.get(i);
      t._needsRepaint = true;
      t.bufferedDraw(g, x + i * t.getWidth(), y);
    }

  }
  /**
   * Get the Queue size
   * @return Returns the size of the queue.
   */
  public int getSize()
  {
	return _items.size();
  }
  /**
   * Get an element in the queue
   * @param x is the index of the element to retrieve.
   * @return Returns the type at that index.
   */
  public Type getElement(int x)
  {
  	return (Type)_items.get(x);
  }
  /**
   * Get the element at the front of the queue
   * @return Returns the element on the front.
   */
  public Type getFront()
  {
  	return (Type)_items.getFirst();
  }
  /**
   * Adds an element to the queue
   * @param t is the type to add to the queue.
   */
  public void setElement(Type t)
  {
    Type newtype = null;
    TypeHandlers ths = _alSys.getTypeHandlers();
    int size = _items.size();

    //newtype must have a different name because vars of the same name are not
    //allowed in the same scope*/
    newtype = ths.createInstance(t._type, ""+_name+t._name+size, null, true);
    _items.addLast(newtype);

    newtype.setValue(t.getValue());
    ths.sendMessage(_typeName,"Graph",null,0,Integer.parseInt(t.getValue()),null);
    ((ALQueueHandler)_parent).onResizeQueue(this,_items.size());
  }
  /**
   * Removes the first item in the queue
   */
  public void removeFront()
  {
    Type t = (Type)_items.removeFirst();
    t.destroy();
    ((ALQueueHandler)_parent).onResizeQueue(this,_items.size());
    TypeHandlers ths = _alSys.getTypeHandlers();
    ths.sendMessage(_typeName,"Graph",null,2,Integer.parseInt(t.getValue()),null);
  }
  /**
   * Removes any item from the queue
   * @param i is the index of the item to remove.
   */
  public void removeElement(int i)
  {
    Type t = (Type)_items.get(i);
    _items.remove(t);
    t.destroy();
    ((ALQueueHandler)_parent).onResizeQueue(this,_items.size());
  }
  /**
   * Creates a temp copy
   * @return Returns a temporary copy of this type.
   */
  public Type createTempCopy()
  {
    Type clone = new ALQueue(
    _alSys,
    _parent,
    new String((char[])_name.toCharArray().clone()),
    new String((char[])getValue().toCharArray().clone()),
    true);

    for(int x =0;x < _items.size();x++)
    	((ALQueue)clone).setElement(getElement(x));

    return clone;
  }
/*********************IMPLMENT iProperty**********************************************************/
  /**
   * Gets the ID specified by the property name.
   * @param propertyName the property name.
   * @return a the ID associated with the property name specified.
   */
  public int getID(String propertyName)
  {
    if (propertyName.equalsIgnoreCase("Push"))
      return 0;
    if (propertyName.equalsIgnoreCase("Front"))
      return 1;
    if (propertyName.equalsIgnoreCase("IsEmpty"))
      return 2;    
    if (propertyName.equalsIgnoreCase("Clear"))
      return 3;
    if (propertyName.equalsIgnoreCase("Pop"))
      return 4;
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
  //TODO: An error should occur if the wrong number of arguments is encountered
    if (propID < 0 || propID > 4)
      throw new UnsupportedOperatorException("No such property or method");

     TypeHandlers ths = _alSys.getTypeHandlers();

    //Push - takes one argument which is a type, return nothing
    if (propID == 0)//Push
    {
      if (arguments.length == 1)
      {
	setElement(arguments[0]);
      }
      return null;
    }
    //Front - takes no arguments , returns Type at the front of the queue
    if (propID == 1)//Front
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
        ths.sendMessage(_typeName,"Graph",null,3,(_items.isEmpty())?1:0,null);//ST_BOOL
        Type t = new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT), "temp",s,true);
	return t;
      }
      return null;
    }

    if (propID == 3)//Clear
    {
      if (arguments.length == 0)
      {
	_items.clear();
	((ALQueueHandler)_parent).onResizeQueue(this,_items.size());
      }
      return null;
    }
     if (propID == 4)//Dequeue or Pop first element
    {
      if (arguments.length == 0)
      {
	removeFront();
      }
      return null;
    }
    return null;
 }
/*********************IMPLEMENT iOperator**********************************************************/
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
