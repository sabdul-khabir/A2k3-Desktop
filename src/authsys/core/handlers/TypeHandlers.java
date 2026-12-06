package authsys.core.handlers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.StringTokenizer;
import java.util.Stack;
import java.awt.Graphics2D;
import java.awt.AlphaComposite;
import java.awt.Image;
import authsys.core.sys.ALSystem;
//import authsys.core.handlers.TypeHandlers;
import authsys.core.handlers.TypeHandler;
import authsys.core.interfaces.iArray;
import authsys.core.interfaces.iOperator;
import authsys.core.types.Type;
import authsys.core.types.Array;
import authsys.core.handlers.Frame;


/**
 * Contains all the Type Handlers.
 * @author Russell Louks, Blake Stearman
 * @version 1.0
 * @modified algo2k3 by Sulaiman (sendMessage)
 */
public class TypeHandlers
{
  protected ALSystem   _system        = null;
  protected int        _scopeDepth    = 0;
  protected Stack      _callStack     = null;
  protected String     _appletParam;
  protected Frame      _currentFrame  = null;
  protected Frame      _globalScope   = null;
  protected Graphics2D _graphics      = null;
  protected Image      _dblBuf        = null;
  
  // Do not allow more than 100 stack frames to exist.
  protected static final int _maxFrames = 100;
  
  /** Creates new TypeHandlers */
  public TypeHandlers(ALSystem sys)
  {
    _system = sys;
    _callStack = new Stack();
    _graphics = (Graphics2D)sys.getCanvas().getGraphics();
  }
  
  /**
   * Creates one instance of each TypeHandler derived class
   * currently registered with the system via the TypeHandlers
   * applet parameter.
   */
  public void loadTypeHandlers(String appletParam)
  {
    // Load actually
    _appletParam = appletParam;
  }
  /**
   Allows Types to communicate with each other (if they support it)
   @param fromType The name of the type sending this message
   @param toType The name of the data type which is to receive this message
   @param iname The name of the instance of the data type,a null iname will have the message
	send to all instances of that type
   @param msg user specified
   @param value user specified
   @other other user specified

  */
  public Object sendMessage(String fromType,String toType,String iname,int msg,int value,Object other)
  {
	TypeHandler th = _currentFrame.getTypeHandler(toType);

        if(null == th)
	{	
	  th = _globalScope.getTypeHandler(toType);
	  if(null == th)return null;
	}

	return th.sendMessage(fromType,toType,iname,msg,value,other);
  }
  
  /** Specifies the start of a function context, establishes a call stack. */
  public void beginScope(String[] varNames, Type[] parameters) throws Exception
  {
    // Check if stack has been overflown.
    if (_scopeDepth >= _maxFrames)
      throw new Exception("Maximum level of recursion reached.");
      
    _currentFrame = Frame.createFrame(_system, _appletParam);
    
    if (_scopeDepth == 0)
      _globalScope = _currentFrame;
    
    _scopeDepth++;
     
    // Create copies of parameters on the new call frame.
    if(varNames != null && varNames.length > 0)
    {
      for(int i=0; i<varNames.length; i++)
      {
        iArray isArray = null;
        try{isArray = (iArray)parameters[i];}catch(ClassCastException e){}

        Type t = null;
        
        // If an array, indicate it as so before passing to createInstance.
        if (isArray == null)
          t = createInstance(parameters[i].getType(), varNames[i]);
        else
        {
          t = createInstance(parameters[i].getType() + "[]", varNames[i]);
          ((iArray)t).setSize(isArray.getSize());
        }

        t.bindType(parameters[i]);
      }
    }    
    
    // Push this frame on the stack.
    _callStack.push(_currentFrame);
    
    clearCanvas();
    draw();
  }
  
  /** Clears the call stack and clears them from memory */
  public void resetCallStack()
  {
    TypeHandler t = null;
    Frame frame   = null;
   
    while(!_callStack.empty())
    {
      frame = (Frame)_callStack.pop();
      frame.destroyFrame();
    }
    
    _scopeDepth = 1; // Keep global scope.
  }
  
  /** Specifies the end of a function context, tears down the call stack. */
  public void endScope()
  {
    Frame frame = (Frame)_callStack.pop();
    
    frame.destroyFrame();
    
    _currentFrame = (Frame)_callStack.peek();
    
    _scopeDepth--;
    
    clearCanvas();
    draw();
  }
  
  /**
   * Creates an instance of a Type derived object given a type name and
   * instance varible name.
   */
  public Type createInstance(String typeName, String instanceName)
  {
    return createInstance(typeName, instanceName, null, false);
  }
  
  /**
   * Creates an instance of a Type derived object given a type name,
   * instance varible name, and array size.
   */
  public Type createInstance(String typeName, String instanceName, int[] sizes)
  {
    return createInstance(typeName, instanceName, sizes, false);
  }
  
  /**
   * Creates an instance of a Type derived object given a type name, instance
   * varible name, and array size.  If bExternal is true, the Type is being
   * parented by a foreign type handler and should not be draw or stored by
   * it's native type handler, or be made available through the LUT.
   */
  public Type createInstance(String typeName, String instanceName, int[] dimensions, boolean bExternal)
  {
    return _currentFrame.createInstance(typeName, instanceName, dimensions, bExternal);
  }
  
  /**
   * Retrieves an instance of a previously created Type derived object given an
   * instance varible name.
   */
  public Type getInstance(String instanceName) throws Exception
  {
    return getInstance(instanceName, null);
  }
  
  /**
   * Retrieves an instance of a previously created Type derived object given an
   * instance varible name and array index.
   */
  public Type getInstance(String instanceName, int[] arrayIndexes) throws Exception
  {
    Type t = (Type)_currentFrame.getInstance(instanceName, arrayIndexes);
    
    if (t == null)
      t = (Type)_globalScope.getInstance(instanceName, arrayIndexes);
    
    return t;
  }
  
  /**
   * Retrieves an instance of a previously created Type derived object given an
   * instance varible address and array index.
   */
  public Type getInstance(int address, int[] arrayIndexes) throws Exception
  {
    Type t = _system.getMemory().getTypeFromAddr(address);

    if (t != null)
    {
      if (arrayIndexes.length > 0)
      {
        try
        {
          iArray p = (iArray)t;
          t = p.getElement(arrayIndexes);
        }
        catch (Exception e)
        {
          throw new Exception("Value not an array");
        }
      }
    }
    
    return t;
  }
  
  
  /** Invokes Draw on each TypeHandler with active items. */
  public void draw()
  {
    try
    {
      for (int x=0; x < _callStack.size(); x++)
      {
        Frame frame = (Frame)_callStack.get(x);

        if (frame == _currentFrame)
          _graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 1.0f));  
        else
          _graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));  
          
        frame.draw(_graphics);
      }
    }
    catch (Exception e)
    {
    }

    _system.getCanvas().swapBuffers();
  }
  
  
  public void clearCanvas()
  {
    _system.getCanvas().clear();
    
    int count = _callStack.size();
    for (int i=0; i < count; i++)
    {
      Frame frame = (Frame)_callStack.get(i);

      frame.invalidate();
    }
  }
  
}