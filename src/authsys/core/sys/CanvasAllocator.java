package authsys.core.sys;

import java.awt.Rectangle;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * The CanvasAllocator is used to allocate canvas space to anything that was
 * to write to the canvas.
 * @Author: Kyle Rotte
 * @Version: 1.0 Initial implementation of CanvasAllocator
 * @Version: 2.0 Changed the CanvasAllocator so that it uses a more compact
 * method of placing rectangles. Took out justification and replaced with
 * left to right best fit.
 */
public class CanvasAllocator
{
  
  /** List of lots being used. */
  private ArrayList lotsused;
  
  /** List of unused lots. */
  private Dimension canvsize;
  
  /** lot ID LUT */
  private HashMap _lookupTable = null;
  
  /** ID counter */
  private int _IDCounter = 0;
  
  /**
   * CanvasAllocator does a number of things to initialize the canvas. Sets
   * the canvas height and width, initializes the lotspaces, and determines the
   * number of rows/columns.
   * @param mycanvsize passes the height and width of the real canvas.
   */
  public CanvasAllocator(Dimension mycanvsize)
  {
    lotsused = new ArrayList();
    canvsize = new Dimension();
    _lookupTable = new HashMap();
    
    canvsize = mycanvsize;
  }
  
  /**
   * This function is the brains of the CanvasAllocator. It determines the
   * whether or not space is available and allocates it.
   * @param leasedspace is the dimensions of the space needed to lease.
   * @return A int that contains the location in the arraylist that holds
   *     the dimensions needed for the lot. If returning -1 you have an error.
   */
  public int lease(Dimension leasedspace)
  {
    Rectangle r = new Rectangle();
    
    r = place(leasedspace);
    
    // Stick ID into array.  This determines the sequence in which
    // each rectangle will be compared for intersection with the others.
    lotsused.add(""+_IDCounter);
    
    // Stick rect into lookup table.
    _lookupTable.put(""+_IDCounter, r);
    
    // Increment _IDCounter and return.
    return _IDCounter++;
  }
  
  /**
   * Gets the rectangle that is needed for space.
   * @param lot Takes the given dimension and creates a rectangle. After the
   *    rectangles is created, it allocates space for it on the canvas.
   * @return A Rectangle that contains the characteristics of the lot.
   */
  private Rectangle place(Dimension lot)
  {
    return place(lot, lotsused.size());
  }
  
  /**
   * Gets the rectangle that is needed for space.
   * @param lot Takes the given dimension and creates a rectangle. After the
   *    rectangles is created, it allocates space for it on the canvas.
   * @param stop sets where rectangle intersection tests will stop in the ordered sequence.
   * @return A Rectangle that contains the characteristics of the lot.
   */
  private Rectangle place(Dimension lot, int stop)
  {
    int yStep;
    
    int maxX;
    int m;
    int w = lot.width;
    int h = lot.height;
    
    int x = 0;
    int y = 0;
    
    yStep = h + 1;
    
    Rectangle r = new Rectangle();
    
    r.setBounds(0, 0, w, h);
    
    maxX = canvsize.width - lot.width;

    // Special case used when width of item exceeds with of screen.
    if (maxX <= 0)
    {
      y = 0;
      
      while (true)
      {
        if (!IntersectsCollection(r, stop))
          return yAdjust(r, stop);
        
        r.translate(0, yStep);
        y += yStep;
      }
    }
    
    
    while (true)
    {
      m = (maxX / 2);
      x = m;    
    
      while (true)
      {
        r.setLocation(x, y);
        
        if (!IntersectsCollection(r, stop))
        {
          if (m == 0)
            return yAdjust(r, stop);

          m = (m / 2);
          x -= m;
        }
        else
        {
          if (x >= maxX)
            break;

          x += m;
        }
      }
      
      y += yStep;
    }
  }
  
  
  
  private Rectangle yAdjust(Rectangle r, int stop)
  {
    while (r.y > 0 && !IntersectsCollection(r, stop))
      r.translate(0, -1);
    
    r.translate(0, 1);
    return r;
  }
  
  /**
   * Frees up the used lot so it can be used again in the future.
   * @return a boolean to tell the caller whether or not it was successful.
   * @param stop is ....
   * @param chk is the rectangle to be checked against the canvas for a conflict
   *    in space utilization.
   */
  private boolean IntersectsCollection(Rectangle chk, int stop)
  {
    for( int i = 0; i < stop; i++ )
    {
      int id = Integer.parseInt((String)lotsused.get(i));
      Rectangle r = (Rectangle)_lookupTable.get("" + id);
      
      if(r.intersects(chk))
      {
        return true;
      }
    }
    
    return false;
  }
  
  /**
   * Frees up the used lot so it can be used again in the future.
   * @param leasedspace is the lot number to be freed.
   * @return a boolean to tell the caller whether or not it was successful.
   */
  public boolean free(int leasedspace)
  {
    if (!_lookupTable.containsKey("" + leasedspace))
      return false;
    
    // Remove the rect from the hash map.
    _lookupTable.remove("" + leasedspace);
    
    // Find the matching item in the array and remove it.
    int count = lotsused.size();
    
    int i;
    for (i=0; i < count; i++)
    {
      if (leasedspace == Integer.parseInt((String)lotsused.get(i)))
      {
        lotsused.remove(i);
        break;
      }
    }
    
    // Re-position all rectangles after the removed rect to fill in
    // the hole.
    if (i < lotsused.size()-1)
    {
      int id = Integer.parseInt((String)lotsused.get(i));
      Rectangle r = (Rectangle)_lookupTable.get(""+id);
      
      // Adjust all items after the deletion.
      try
      {
        change(id, new Dimension(r.width,r.height));
      }
      catch(Exception e)
      {
      }
    }
    
    return true;
  }
  
  /**
   * Gets the rectangle that is needed for space.
   * @param leasedspace is the location in the array that contains the lot
   *   characteristics.
   * @return A Rectangle that contains the characteristics of the lot used.
   * @throws Exception if index is out of range.
   */
  public Rectangle getRect(int leasedspace) throws Exception
  {
    if (!_lookupTable.containsKey(""+leasedspace))
      throw new Exception( "Bad call to getRect(). LotID not found." );
    
    return (Rectangle)_lookupTable.get(""+leasedspace);
  }
  
  /**
   * Allows the caller to change the dimensions of a given rectangle. Once a
   * rectangle is changed, space is reallocated to all the other rectangles.
   * @param lotnum is the lotid of the space to be changed.
   * @param newsize is the new dimension for the indicated lotid.
   * @throws Exception if index is out of range.
   */
  public void change( int lotnum, Dimension newsize ) throws Exception
  {
    if(!_lookupTable.containsKey(""+lotnum))
      throw new Exception( "Bad call to getRect(). Improper lotID." );
    
    Rectangle r = (Rectangle)_lookupTable.get("" + lotnum);
    r.setBounds(r.x, r.y, newsize.width, newsize.height);
    _lookupTable.put(""+lotnum, r);
    
    Dimension tdem = new Dimension();
    for( int i = lotnum; i < lotsused.size(); i++)
    {
      int id = Integer.parseInt((String)lotsused.get(i));
      
      r = (Rectangle)_lookupTable.get("" + id);
      
      tdem.setSize(r.width, r.height);
      
      _lookupTable.put(""+id, place(tdem, i));
    }
    
  }
  
}
