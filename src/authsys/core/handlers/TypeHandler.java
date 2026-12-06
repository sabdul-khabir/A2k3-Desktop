package authsys.core.handlers;

import javax.swing.JPanel;
import java.util.ArrayList;
import java.awt.Graphics2D;
import authsys.core.sys.ALSystem;
import authsys.core.types.Type;
import authsys.core.sys.CanvasAllocator;
import authsys.core.sys.AnimationUtil;


/**
 * The base class for all Type Handlers.
 * @author Russell Louks
 * @version 1.0
 */
public abstract class TypeHandler
{
  /** Holds all Types. */  
  protected ArrayList   _types = null;
  /** The reference to the ALSystem object. */  
  protected ALSystem    _alSys = null;
  /** Holds all the leased cookies. */  
  protected ArrayList   _leasedCookies = null;
  /** Animation utility class used by all instances for drawing animations.*/
  protected static AnimationUtil _animUtil = null;
  
  /** Creates new TypeHandler. */
  public TypeHandler()
  {
    _types         = new ArrayList();
    _leasedCookies = new ArrayList();
  }
  
  /**
   * Initializes the Type Handler.
   * @param sys the reference to the ALSystem object.
   */
  public void construct(ALSystem sys)
  {
    _alSys = sys;
   
    if (_animUtil == null)
     _animUtil = new AnimationUtil(_alSys);
  }
  
  /** Tears down and deallocates all types used in handler */
  public void destroy()
  {
    int count = _types.size();
    
    for (int i=0; i < count; i++)
    {
      Type t = (Type)_types.get(i);
      t.destroy();
    }
    
    CanvasAllocator ca = _alSys.getCanvasAllocator();

    count = _leasedCookies.size();

    // Free all allocated canvas space.
    for (int i = count-1; i >= 0; --i)
    {
      ca.free(((Integer)_leasedCookies.get(i)).intValue());
    }
    
    _types.clear();
  }
    
  /**
   * Queries the TypeHandler to see whether it supports the specific
   * type specified.
   * @param typeName the type name.
   * @return a returns -1 if Type not supported.
   */  
  abstract int queryType(String typeName);
  
  /**
   * Creates a new instance with the specified Type, instance name, whether it
   * is a pointer.
   * @param typeID the Type
   * @param instanceName the name of the instance.
   * @param bExternal true for external, false otherwise.
   * @return a the Type
   */  
  abstract Type createInstance(int typeID, String instanceName, boolean bExternal);
  
  /**
   * Counts the number of Type instances handled by this TypeHandler.
   * @return a the number of instances.
   */  
  int getInstanceCount()
  {
    return _types.size();
  }
  
  /**
   * Gets the instance of Type specified.
   * @param index the index to retrieve the instance at.
   * @return a the Type instance.
   */  
  Type getInstance(int index)
  {
    return (Type)_types.get(index);
  }
  
  /**
   * Draws the Types.
   * @throws Exception at attempt to get space from CanvasAllocator.
   */  
  abstract void draw(Graphics2D g) throws Exception;
  
  public void invalidateTypes()
  {
    int count = _types.size();
    Type t = null;
    for (int i=0; i < count; i++)
    {
      t = (Type)_types.get(i);
      t.invalidate(true);
    }
  }
  /** Message handler for typehandler */
  public Object sendMessage(String fromType,String toType,String iname,int msg,int value,Object other)
  {
    Type type = null;
    int i;
    for (i=0; i < _types.size(); i++)
    {
      type = (Type)_types.get(i);
      if (null == iname)
	return type.getMessage(fromType,toType,iname,msg,value,other);
      else
	if(iname.compareToIgnoreCase(type.getName())==0)
	   return type.getMessage(fromType,toType,iname,msg,value,other);
    }   
    return null;
  }
}
