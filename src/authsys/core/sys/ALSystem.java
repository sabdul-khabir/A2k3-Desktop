package authsys.core.sys;

import authsys.gui.Canvas;
import authsys.core.sys.Memory;
import authsys.core.sys.LiteralFactory;
import authsys.core.handlers.TypeHandlers;
import java.awt.Dimension;

/**
 * Houses references to the objects which need to be shared.
 * @author Blake Stearman
 * @version 1.0
 */
public class ALSystem
{
  /**
   * Is
   */  
  private Memory _memory = null;
  /**
   * Is
   */  
  private Canvas _canvas = null;
  /**
   * Is
   */  
  private CanvasAllocator _canvasAllocator = null;
  /**
   * Is
   */  
  private LiteralFactory  _litFact = null;
  /**
   * Is
   */  
  private TypeHandlers    _typeHandlers = null;
  
  /** Creates new ALSystem
   * @param canvas is a
   * @param appletParam is a
   */
  public ALSystem(Canvas canvas, String appletParam)
  {
    _canvas = canvas;
    _memory = new Memory();  
    _litFact = new LiteralFactory(this);
    
    // TODO what width to use?
    _canvasAllocator = new CanvasAllocator(new Dimension(canvas.getVisibleWidth(), canvas.getHeight()));
    
    _typeHandlers = new TypeHandlers(this);
    _typeHandlers.loadTypeHandlers(appletParam);
    
    // Create global scope.
    try
    {
      _typeHandlers.beginScope(null, null);
    }
    catch(Exception e)
    {
    }
  }
  
  /**
   * Does
   * @return the canvas object
   */  
  public Canvas getCanvas()
  {
    return _canvas;
  }
  
  /**
   * Does
   * @return the memory object
   */  
  public Memory getMemory()
  {
    return _memory;
  }
  
  /**
   * Does
   * @return the CanvasAllocator object
   */  
  public CanvasAllocator getCanvasAllocator()
  {
    return _canvasAllocator;
  }
  
  /**
   * Does
   * @return the LiteralFactory object
   */  
  public LiteralFactory getLiteralFactory()
  {
    return _litFact;
  }
  
  /**
   * Does
   * @return the TypeHandlers object
   */  
  public TypeHandlers getTypeHandlers()
  {
    return _typeHandlers;
  }
  
}




