package authsys.gui;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.Color;

/**
 * The canvas that all animations are drawn to.
 * @author Blake Stearman
 * @version 1.0
 */
public class Canvas extends JPanel implements Scrollable
{

  /** The visible width of the Canvas. */
  private int _visibleWidth = 505;
  /** The visible height of the Canvas. */
  private int _visibleHeight = 380;
  /** Image buffer. */
  private BufferedImage _dblBuffer;
  /** The graphics of the buffered img. */
  private Graphics _bufGraphics = null;

  /** Creates new Canvas */
  public Canvas()
  {
    setPreferredSize(new Dimension(768,1024));
    //setSize(_visibleWidth, _visibleHeight);
    setBackground(new Color(153, 204, 255));
    setDoubleBuffered(false);
  }

  /**
   * Gets the visible width field.
   * @return a the visible width.
   */
  public int getVisibleWidth()
  {
    return _visibleWidth;
  }

  /**
   * Gets the visible height field.
   * @return a the visible height.
   */
  public int getVisibleHeight()
  {
    return _visibleHeight;
  }

  /** Clears the Canvas. */
  public void clear()
  {
    Graphics g = this.getGraphics();
    g.setColor(new Color(153, 204, 255));
    g.fillRect(0, 0, this.getWidth(), this.getHeight());
    this.removeAll();
  }

  /**
   * Gets the Graphics for the Canvas.
   * @return a the reference to the Graphics object.
   */
  public Graphics getGraphics()
  {
    if (_dblBuffer == null)
      _dblBuffer = new BufferedImage(1024, 2048, BufferedImage.TYPE_INT_ARGB);

    return _dblBuffer.getGraphics();
  }

  /**
   * Gets the surface graphics (non-buffered) of the canvas.
   * @return a the reference to the non-buffered Graphics object.
   */
  public Graphics getSurfaceGraphics()
  {
    return super.getGraphics();
  }

  /**
   * Gets the buffered image of the Canvas.
   * @return a the reference to the BufferedImage object.
   */
  public BufferedImage getBackBuffer()
  {
    return _dblBuffer;
  }

  /**
   * Repaints the last drawn frame. The applet only redrew when it regained
   * focus, so in a desktop window the drawing vanished whenever the window was
   * covered, minimized or restored.
   */
  protected void paintComponent(Graphics g)
  {
    super.paintComponent(g);
    if (_dblBuffer != null)
      g.drawImage(_dblBuffer, 0, 0, null);
  }

  /** Blits the backingstore to the visible surface. */
  public void swapBuffers()
  {
    Graphics g = getSurfaceGraphics();
    int w = getWidth();
    int h = getHeight();
    BufferedImage subImg = _dblBuffer.getSubimage(0, 0, w, h);
    g.drawImage(subImg, 0 ,0, w, h, null);
  }

  /** Track the Viewport width. */
  public boolean getScrollableTracksViewportWidth()
  {
    return false;
  }

  /** Track the Viewport height. */
  public boolean getScrollableTracksViewportHeight()
  {
    return false;
  }

  /**
   * Gets the preferred scrollable Viewport size.
   * @return a the Dimension of the preferred scrollable Veiwport size.
   */
  public Dimension getPreferredScrollableViewportSize()
  {
    return new Dimension(_visibleWidth, _visibleHeight);
  }

  /**
   * Gets the scrollable block increment.
   * @return a the size of the scrollable block increment.
   */
  public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction)
  {
    return 5;
  }

  /**
   * Gets the scrollable unit increment.
   * @return a the size of the scrollable unit increment.
   */
  public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction)
  {
    return 5;
  }

}