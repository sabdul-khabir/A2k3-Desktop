package authsys.core.types;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Dimension;
import java.awt.Composite;
import java.awt.AlphaComposite;
import java.awt.image.BufferedImage;
import java.awt.Point;
import authsys.gui.Canvas;
import authsys.core.sys.ALSystem;
import authsys.core.handlers.TypeHandler;

/**
 * The basic building block of the Authoring System.
 * A Cell can represent any type of data structure if
 * manipulated right.
 * @author Blake Stearman, Russell Louks
 * @version 1.0
 */
public abstract class Type
{
  /** The background color. */  
  protected Color         _bgColor = new Color(200,228,194);
  /** The foreground color. */  
  protected Color         _fgColor = new Color(124,197,112);
  /** The default width. */  
  protected int           _width = 50;
  /** The default height. */  
  protected int           _height = 40;
  /** The type name. */  
  protected String        _type;
  /** The instance name. */  
  protected String        _name;
  /** The value of the instance. */  
  private   String        _value;
  /** The memory address of the instance. */  
  protected int           _address;
  /** The reference to the ALSystem object. */  
  protected ALSystem      _alSys;
  /** Flag to determine if the instance is a temporary variable or not. */  
  protected boolean       _temporary;
  /** The reference to the parent TypeHandler. */  
  protected TypeHandler   _parent;
  /** Flag to determine whether the instance has been or is being modified. */  
  protected boolean       _modified;
  /** bound type for references */
  protected Type          _boundType = null;
  /** used to prevent unnecessary paints. */
  protected boolean       _needsRepaint;
  /** optimizes draw */
  protected static BufferedImage _bufImg = null;
  /** keeps last draw position */
  protected Point _lastPoint = null;
 
  /**
   * Creates new Type.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param value the instance value.
   * @param temporary true for temporary variable, false otherwise.
   */
  public Type(ALSystem sys,
              TypeHandler parent,
              String type,
              String name,
              String value,
              boolean temporary)
  {
    _parent = parent;
    _temporary = temporary;
    _alSys = sys;
    _name = name;
    _type = type;
    _value = value;
    _modified = false;
    _boundType = null;
    _needsRepaint = true;
    _lastPoint = new Point(-1, -1);
    
    if (_bufImg == null)
    {
      _bufImg = new BufferedImage(_width+1, _height+1, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = (Graphics2D)_bufImg.getGraphics();
      g.setColor(_alSys.getCanvas().getBackground());
      g.fillRect(0, 0, _width+1, _height+1);     
    }
    
    if (!temporary)
      _address = _alSys.getMemory().alloc(this);
    else
      _address = -1;
  }
 
  public void invalidate(boolean invalid)
  {
    _needsRepaint = invalid;
  }
  
  public void bindType(Type boundType)
  {
    _value = boundType.getValue();
    if (!boundType.isTemporary())
      _boundType = boundType;
  }
  
  public boolean isTemporary()
  {
    return _temporary;
  }
  
  /**
   * Gets the parent TypeHandler of the Type.
   * @return a the reference to the parent TypeHandler.
   */  
  public TypeHandler getHandler()
  {
    return _parent;
  }
  
  /**
   * Gets the memory address of this Type.
   * @return a a Pointer to this Type's memory location.
   */  
  public Type getAddress()
  {
    Type p = new Pointer(_alSys, _parent, "temp", String.valueOf(_address), true);
    return p;
  }
  
  /**
   * Create a temporary copy of the Type.
   * @return a the copy of the Type.
   */
  public abstract Type createTempCopy();
  
   /**
   * Draws the cell to the Canvas.
   * @param x the x position to start drawing at.
   * @param y the y position to start drawing at.
   */
  public void draw(Graphics2D g, int x, int y)
  {
    // Render image to buffer.
    g.setColor(_bgColor);
    g.fillRoundRect(x, y, _width, _height, 20, 20);
    Shape oldClip = g.getClip();
    g.setClip(x, y, _width, _height/2);
    if (_modified)
      g.setColor(Color.red);
    else
      g.setColor(_fgColor);    
    g.fillRoundRect(x, y, _width, _height, 20, 20);
    g.setClip(oldClip);
    g.setColor(Color.black);
    g.drawRoundRect(x, y, _width, _height, 20, 20);
    g.drawLine(x, (_height/2),  x + _width, (_height/2));
    char v[] = _name.toCharArray();
    g.setClip(x, y, _width-8, _height);
    g.drawChars(v, 0, v.length, x + 8, y + 15);
    v = _value.toCharArray();
    g.drawChars(v, 0, v.length, x + 8, y + 35);
    g.setClip(oldClip);
  }
  
  public void bufferedDraw(Graphics2D g, int x, int y)
  {
    if (!_needsRepaint && !_modified)
      return;
    
    // Latch invalidation to minimize re-paints.
    _needsRepaint = _modified;
    
    // Erase background.
    erase(g, x, y);
 
    Graphics2D bufG = (Graphics2D)_bufImg.getGraphics();
    draw(bufG, 0, 0);
    
    // Copy image to canvas using current compositing.
    g.drawImage(_bufImg, null, x, y);
    
    _lastPoint.setLocation(x, y);
    
    _modified = false;
  }
  
  /** Erases space containing type and redraws the background. */
  protected void erase(Graphics2D g, int x, int y)
  {
    Composite curComp = g.getComposite();
    g.setComposite(AlphaComposite.SrcOver);
    g.setColor(_alSys.getCanvas().getBackground());
    g.fillRect(x, y, _width, _height);     
    g.setComposite(curComp);
  }
 
   /**
    * Sets the Type value.
    * @param v the value.
    */
  public void setValue(String v)
  {
    _modified = true;
    _value = new String(v);
    
    // I'm a reference to another type.
    if (_boundType != null)
      _boundType.setValue(v);
  }
  
  /**
   * Sets the dimension of the Type object.
   * @param w the width.
   * @param h the height.
   */
  public void setDimension(int w, int h)
  {
    _width = w;
    _height = h;
  }
  
  /**
   * Gets the type of the Type object.
   * @return a the type of the Type object.
   */
  public String getType()
  {
    return _type;
  }

  /**
   * Gets the instance's Name object.
   * @return a the name String.
   */
  public String getName()
  {
    return _name;
  } 
 
  /**
   * Gets the Type value.
   * @return a the Type value.
   */
  public String getValue()
  {
    return _value;
  }
    
  /**
   * Gets the dimensions of the Type.
   * @return a the java.awt.Dimension object.
   */
  public Dimension getDimension()
  {
    return new Dimension(_width, _height);
  }
  
  /**
   * Gets the width of the Type.
   * @return int the width.
   */
  public int getWidth()
  {
    return _width;
  }
  
  /**
   * Gets the height of the Type.
   * @return int the height.
   */
  public int getHeight()
  {
    return _height;
  }
  
  /** Destroys the Type and frees the memory it resides in. */  
  public void destroy()
  {
    _alSys.getMemory().free(_address);
    _boundType = null;
  }
  
  /** returns the point at which this type was last drawn. */
  public Point getLastPoint()
  {
    try
    {
      return (Point)_lastPoint.clone();
    }
    catch(Exception e)
    {
    }
    
    return null;
  }
  
  /** returns the bound type (used with parameter passing in functions). */
  public Type getBoundType()
  {
    return _boundType;
  }
  
  /**
   * Produces a C++, Java, etc class sourcecode which represents this type (if complex).
   * This method should not be implemented for simple types.
   * @return a String containing the sourcecode.
   */  
  public String getSourceCode()
  {
    return "No source code available.";
  }

  /** default message handler */
  public Object getMessage(String fromType,String toType,String iname,int msg,int value,Object other)
  {
   return null;
  }
  
  
}