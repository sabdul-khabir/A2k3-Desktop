/*
 * Frame.java
 *
 * Created on March 14, 2002, 7:17 PM
 */

package authsys.core.handlers;

import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.ArrayList;
import java.lang.String;
import java.util.StringTokenizer;
import authsys.core.types.Type;
import authsys.core.handlers.TypeHandlers;
import authsys.core.sys.ALSystem;
import authsys.core.interfaces.iArray;

/**
 *
 * @author  rlouks
 * @version 1 
 * Class representing a stack frame.
 * @modified Algo2k3 by SAbdul-Khabir getTypeHandler()
 */
public class Frame
{
    private ArrayList _handlers = null;
    private HashMap   _symbolTable = null;
    private ALSystem  _system = null;
    
    /** Creates new Frame */
    private Frame(ALSystem alSys)
    {
      _system = alSys;
      _handlers = new ArrayList();
      _symbolTable = new HashMap();
    }
    
   /**
   * Queries the frame for a symbol name.
   * @param sym the symbol name.
   * @return the type bound to that symbol if found, null if not found.
   */  
    public Type lookupSymbol(String sym)
    {
      return (Type)_symbolTable.get(sym);
    }

    /**
    * Static factory method used to create frame instances.
    * @param alSys a reference to the system object.
    * @param appletParam a semicolon delimited list of ClassHandler derived classes.
    * @return an instance of a frame.
    */  
    public static Frame createFrame(ALSystem alSys, String appletParam)
    {
      Frame newFrame = new Frame(alSys);

      newFrame.createFrame(appletParam);
      
      return newFrame;
    }

    /**
    * Interal method used to create frame instances called via static createFrame.
    * @param appletParam a semicolon delimited list of ClassHandler derived classes.
    */  
    private void createFrame(String appletParam)
    {
      int count = 0;

      TypeHandler th = null;

      StringTokenizer st = new StringTokenizer(appletParam, ";");
      while(st.hasMoreTokens())
      {
        Class c = null;
        try
        {
          c = Class.forName(st.nextToken());
          th = (TypeHandler)c.getDeclaredConstructor().newInstance();
          th.construct(_system);
          _handlers.add(th);
          count++;
        }
        catch(Exception e)
        {
          // TODO:
        }
      }
    }

    /**
    * Destroys the frame and all memory associated with any types allocated within it.
    */  
    public void destroyFrame()
    {
      int count = _handlers.size();

      for (int i=0; i < count; i++)
      {
        TypeHandler th = (TypeHandler)_handlers.get(i);
        th.destroy();
      }

      _handlers.clear();
    }
    /**
      Returns the TypeHandler of the specified name
      @param the type the handler handles
    */
    public TypeHandler getTypeHandler(String typeName)
    {
      for (int i=0; i < _handlers.size(); i++)
      {
        TypeHandler typHnd = (TypeHandler)_handlers.get(i);
        int typeID = typHnd.queryType(typeName);

        if (typeID >= 0)
        {
           return typHnd;
	}
      }
       return null;
    }
    
    /**
    * Creates an instance of a type if such is supported by any TypeHandler within the frame.
    * @param typeName the name of the type.
    * @param instanceName the name of the variable.
    * @param dimensions an array of integers specifying the dimension sizes if an array.
    * @param bExternal indicates that the caller wants to manage this type (surrogate TypeHandler).
    */  
    public Type createInstance(String typeName, String instanceName, int[] dimensions, boolean bExternal)
    {
      int i;
      Type t = null;

      // Check if an instance of a varible in this scope already has the name specified.
      Type exists = lookupSymbol(instanceName);
      if (exists != null)
        return null;

      for (i=0; i < _handlers.size(); i++)
      {
        TypeHandler typHnd = (TypeHandler)_handlers.get(i);
        int typeID = typHnd.queryType(typeName);

        if (typeID >= 0)
        {
          t = typHnd.createInstance(typeID, instanceName, bExternal);

          // External (managed sub-components of other types are only accessible through
          // properties on their containing type.
          if (!bExternal)
          {
            // Store in LUT for fast retrieval via GetInstance.
            _symbolTable.put(instanceName, t);

            // Special initialization for arrays.
            if (dimensions != null && dimensions.length > 0)
            {
              try
              {
                iArray p = (iArray)t;
                p.setSize(dimensions);
              }
              catch(Exception e)
              {
                //TODO Not an array throw exception!
              }
            }
          }
          break;
        }
      }
      
      return t;
    }

    /**
    * Retrieves an instance of a type within this frame.
    * @param instanceName the name of the variable.
    * @param dimensions an array of integers specifying the dimension position if an array.
    */      
    public Type getInstance(String instanceName, int[] arrayIndexes) throws Exception
    {
      Type t = (Type)_symbolTable.get(instanceName);

      if (t != null)
      {
        if (arrayIndexes.length > 0)
        {
          try
          {
            iArray p = (iArray)t;
            t = p.getElement(arrayIndexes);
          }
          catch(ClassCastException e)
          {
            throw new Exception("Value not an array");
          }
        }
      }
      
      return t;
    }

    /**
    * Calls draw on all instances of TypeHandler contained in this frame.
    * @param graphics a Graphics2D reference to draw with.
    */      
    public void draw(Graphics2D graphics) throws Exception
    {
      for (int i=0; i < _handlers.size(); i++)
      {
        TypeHandler typHnd = (TypeHandler)_handlers.get(i);
        // Draw all type instances within this handler.
        typHnd.draw(graphics);
      }
    }
    
    /**
    * Invalidates all types contained in this frame so that
    * they will be re-drawn when the next draw occurs.
    */      
    public void invalidate()
    {
      int thCount = _handlers.size();
      for (int j=0; j < thCount; j++)
      {
        ((TypeHandler)_handlers.get(j)).invalidateTypes();
      }
    }
}

