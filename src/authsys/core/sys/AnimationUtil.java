/*
 * AnimationUtil.java
 *
 * Created on March 9, 2002, 12:35 PM
 */

package authsys.core.sys;

import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Font;
import authsys.core.types.Type;
import authsys.core.sys.ALSystem;
import authsys.gui.Canvas;

/**
 *
 * @author  russelll
 * @version
 * Simple Graphic utility library used
 * to perform type animation.
 */
public class AnimationUtil
{
  private ALSystem      _alSys;
  
  /**
  *
  * @author  russelll
  * @version
  * Inner class used to handle thread durint animation.
  */
  class AnimThread extends Thread
  {
    private Type _type;
    private Point[] _path;
    
    AnimThread(Type t, Point[] path)
    {
      _type = t;
      _path = path;
    }
    
    public void run()
    {
      for (int i = 0; i < _path.length-1; i++)
        animateSegment(_type, _path[i].x, _path[i].y, _path[i+1].x, _path[i+1].y);
    }
  }
  
  /** Creates new AnimationUtil */
  public AnimationUtil(ALSystem sys)
  {
    _alSys = sys;
  }

  /** Draws an animated arrow from one point to another (in a straight line) */
  public void animateArrow(Point frmPt, Point toPt)
  {
    Canvas canvas = _alSys.getCanvas();
    Graphics2D vc = (Graphics2D)canvas.getSurfaceGraphics();
    BufferedImage backBuf = canvas.getBackBuffer();
    
    int dx = toPt.x - frmPt.x;
    int dy = toPt.y - frmPt.y;
    
    if (dx == 0 && dy == 0)
      return;
    
    Stroke oldS = vc.getStroke();
    Composite oldC = vc.getComposite();
    
    vc.setColor(Color.blue);
    vc.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
    
    int xStep = dx/10;
    int yStep = dy/10;
    int x = frmPt.x;
    int y = frmPt.y;
    int w = 20;
    
    int lastX = x;
    int lastY = y;
    for (int i=0; i < 10; i++)
    {
      x = x + xStep;
      y = y + yStep;

      BasicStroke bs = new BasicStroke(w);
      vc.setStroke(bs);
      vc.drawLine(lastX, lastY, x, y);
      try{Thread.currentThread().sleep(25);}catch(Exception e){}
      
      lastX = x;
      lastY = y;
      w -= 2;
    }
    
    vc.setStroke(oldS);
    vc.setComposite(oldC);

    // Wait a bit.
    try{Thread.currentThread().sleep(200);}catch(Exception e){}
  }
  
  public void animateComparison(Type t1, Type t2)
  {
    Canvas canvas = _alSys.getCanvas();
    Graphics2D vc = (Graphics2D)canvas.getSurfaceGraphics();

    Stroke oldS = vc.getStroke();
    Composite oldC = vc.getComposite();
    
    vc.setColor(Color.blue);
    vc.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
    
    Font f = new Font("SansSerif", Font.BOLD, 72);
    Font oldFont = vc.getFont();
    vc.setFont(f);
    
    Point pt1 = t1.getLastPoint();
    Point pt2 = t2.getLastPoint();
       
    pt1.translate(t1.getWidth()/2, t1.getHeight()/2);
    pt2.translate(t2.getWidth()/2, t2.getHeight()/2);
    
    if (!t1.isTemporary())
      vc.drawString("?", pt1.x-25, pt1.y+25);
    if (!t2.isTemporary())
      vc.drawString("?", pt2.x-25, pt2.y+25);

    // Wait a bit.
    try{Thread.currentThread().sleep(200);}catch(Exception e){}
    
    vc.setStroke(oldS);
    vc.setComposite(oldC);
    vc.setFont(oldFont);
  }
  
  /** Moves a type along the path specified by path. */
  public void animatePath(Type t, Point[] path)
  {
    AnimThread at = new AnimThread(t, path);
    
    try
    {
      at.start();
      at.join();
    }
    catch(Exception e)
    {}
  }
    
  /** Moves two types in opposing directions along path specified by path. */
  public void animateSwap(Type t1, Type t2, Point[] path)
  {
    // Reverse path for path from t2 to t1.
    Point[] revPath = new Point[path.length];
    int s = 0;
    for (int i = path.length-1; i >= 0; i--)
    {
      revPath[i] = (Point)path[s].clone();
      s++;
    }
    
    // Spawn to indepedent threads to perform animation.
    AnimThread at1 = new AnimThread(t1, path);
    AnimThread at2 = new AnimThread(t2, revPath);
  
    // Start threads.
    try
    {
      at1.start();
      at2.start();
      at1.join();
      at2.join();
    }catch(Exception e){}
  }
  
  /** Internal function which animates a type along a simple line segment. */
  protected void animateSegment(Type t, int srcX, int srcY, int destX, int destY)
  {
    Canvas canvas = _alSys.getCanvas();
    Graphics2D visibleCanvas = (Graphics2D)canvas.getSurfaceGraphics();
    BufferedImage backBuf = canvas.getBackBuffer();
    Rectangle bounds = new Rectangle(0, 0, backBuf.getWidth(), backBuf.getHeight());
    
    int srcWidth = t.getWidth()+1;
    int srcHeight = t.getHeight()+1;
    
    // Step by 5 or -5
    int xStep = 5 * ((srcX < destX) ? 1 : -1);
    int yStep = 5 * ((srcY < destY) ? 1 : -1);
    
    int x = srcX;
    int y = srcY;
    
    // Create a block large enough to hold the source type image.
    BufferedImage block = new BufferedImage(srcWidth, srcHeight, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = (Graphics2D)block.getGraphics();
    
    // Fill background with alpha 0, to achieve transparency.
    Color bgColor = new Color(0,0,0,0);
    g.setColor(bgColor);
    g.fillRect(0, 0, srcWidth, srcHeight);
    
    // Draw the type (unbuffered) into the image block.
    t.invalidate(true);
    t.draw(g, 0, 0);
    
    boolean xExceeded = (srcX == destX);
    boolean yExceeded = (srcY == destY);
    
    BufferedImage back = null;
    
    while (!(xExceeded && yExceeded))
    {
      if (!xExceeded)
        x += xStep;
      
      if (!yExceeded)
        y += yStep;
      
      // Are we there yet?
      xExceeded = (xStep >= 0) ? (x >= destX) : (x <= destX);
      yExceeded = (yStep >= 0) ? (y >= destY) : (y <= destY);
      
      // Avoid exceptions, don't try to draw off the screen.
      if (!bounds.contains(x, y, srcWidth, srcHeight))
        continue;
      
      // Put-back what you take (pull just the invalid area).
      back = backBuf.getSubimage(x, y, srcWidth, srcHeight);
      
      // Draw the image block.
      visibleCanvas.drawImage(block, null, x, y);
      
      // Wait a bit.
      try{Thread.currentThread().sleep(10);}catch(Exception e){}
      
      // Restore the background.
      visibleCanvas.drawImage(back, null, x, y);
    }
  }
}
