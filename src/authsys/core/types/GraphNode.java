package authsys.core.types;


import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Dimension;
import java.awt.Composite;
import java.awt.AlphaComposite;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Point;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Ellipse2D;
import authsys.core.sys.ALSystem;
import authsys.exceptions.NotAPointerException;
import authsys.exceptions.MismatchedTypeException;
import authsys.core.interfaces.iOperator;
import authsys.core.types.SimpleType;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.PointerHandler;
import authsys.core.handlers.GraphHandler;
import authsys.core.sys.AnimationUtil;
import java.util.ArrayList;

/**
 * A graph node.
 * @author Sulaiman Abdul-Khabir
 * @version 1.0
 */
public class GraphNode
{
/** ID is the index of this node */
	int ID;
/** x is the x-coordinate of the node */
	int x;
/** y is the y-coordinate of the node */
	int y;
/** visited is a flag indicated the visited status */
	boolean visited;
/** highlighted is a flag indicating the focus status */
	boolean highlighted;
/** value holds the value of this node */
	String value;
	/** Holds integer type objects */
	ArrayList neighbors = null;
/** Size of a node */
static  int _width = 40;
static  int _height = 40;

  /**
   * Draws the cell for the Array object
   * @param inval is the value to set the node 
   * @param inx is the x position to draw at.
   * @param iny is the y position to draw at.
   */
	public GraphNode(String inval,int inx,int iny)
	{
	neighbors = new ArrayList();
	value = inval;
	x = inx;
	y = iny;
	visited = false;
	highlighted = false;

	}
  /**
   * Gets visited status
   * @return Returns boolean status.
   */
	public boolean getVisited()
	{
		return visited;
	}
  /**
   * Gets the node's value
   * @return String containing node's value.
   */
	public String getValue()
	{
		return value;
	}
  /**
   * Sets the visited flag
   * @param inState is the value to set the flag.
   */
	public void setVisited(boolean inState)
	{
		visited = inState;
	}
  /**
   * Sets the highlighted flag
   * @param inState is the value to set the flag.
   */
	public void setHighLight(boolean inState)
	{
		highlighted = inState;
	}
  /**
   * Adds a neighbor to the node
   * @param x is the neighbor's index.
   */
  	public void addLink(int x)
	{
		neighbors.add(Integer.valueOf(x));
	}
  /**
   * Gets the number of neighbor the node has
   * @return Returns the number of neighbors.
   */
	public int getNumLinks()
	{
		return neighbors.size();
	}
  /**
   * Gets the nth neighbor of the node
   * @param index is the nth neighbor.
   * @return Returns nth neighbor.
   */
	public Object getLink(int index)
	{
		return neighbors.get(index);
	}
  /**
   * Sets the node's ID
   * @param inID is the ID to set.
   */
	public void setID(int inID)
	{
		ID = inID;
	}

  /**
  * Draws a filled  circle
  * @param g the graphics context.
  * @param cX left coordinate of box to place the circle in
  * @param cY top coordinate of box to place the circle in
  * @param cW box width
  * @param cH box height
  * @param start starting color of the gradient
  * @param end ending color of the gradient
  */
  public void drawCircle2(Graphics2D g,int cX,int cY,int cW,int cH,Color start,Color end)
  {
    g.setPaint(new GradientPaint (cX,cY,Color.red,cX + (cW/2),cY + (cH/2),end,false));
    g.fill(new Ellipse2D.Float(cX,cY,cW,cH)); 
  }


  /**
  *
  */
  public void drawNodeValue(Graphics2D g,int cX,int cY)
  {
   int centerX = cX + (_width)/2;
   int centerY = cY + (_height)/2;
   FontMetrics fm = g.getFontMetrics();
   int txtWidth = fm.stringWidth(value);
   Rectangle2D txtRect = fm.getStringBounds(value,g);

    double txtCenteredX = centerX - (txtWidth)/2;
    double txtCenteredY = centerY + (txtRect.getHeight())/2;
    g.setColor(Color.black);
    g.drawString(value,(float)txtCenteredX,(float)txtCenteredY);
   
  }
  /**
  *
  **/
  public void drawNewNodeShape(Graphics2D g,int in_X,int in_Y)
  {
   Color startColor;
   Color endColor;
   int arbBrighter = 5;
    Shape oldClip = g.getClip();
    g.setClip(in_X, in_Y, _width, _height);
  //Draw outer disk
    if (highlighted)
      startColor = Color.red;
    else if (visited)
      startColor = Color.yellow; 
    else
      startColor = Color.green;  

   endColor = startColor;

    for(int i = 0;i < arbBrighter;i++)
	endColor = endColor.brighter();

   drawCircle2(g,in_X,in_Y,_width,_height,startColor,endColor);

  //Draw inner disk and value
  startColor = Color.cyan;
  endColor = startColor;
    for(int i = 0;i < arbBrighter;i++)
	endColor = endColor.brighter();

   drawCircle2(g,in_X+((_width/2)-(_width/4)),in_Y+((_height/2) - (_height/4)),_width/2,_height/2,startColor,endColor);
  drawNodeValue(g,in_X,in_Y);
    g.setClip(oldClip);
  }
  /**
   * Draws the node
   */
	public void drawNodeShape(Graphics2D g,int inX,int inY)
	{
//System.out.println("drawNodeShape: "+inX+" "+inY);
    g.setColor(Color.blue);
    g.fillRoundRect(inX, inY, _width, _height, 20, 20);
    Shape oldClip = g.getClip();
    g.setClip(inX, inY, _width, _height/2);

    if (highlighted)
      g.setColor(Color.red);
    else if (visited)
      g.setColor(Color.yellow); 
    else
      g.setColor(Color.green);

    g.fillRoundRect(inX, inY, _width, _height, 20, 20);
    g.setClip(oldClip);
    g.setColor(Color.black);
    g.drawRoundRect(inX, inY, _width, _height, 20, 20);
    g.drawLine(inX,inY+ (_height/2),  inX + _width,inY+ (_height/2));
    char v[] = (new String(""+ID)).toCharArray();
    g.setClip(inX, inY, _width-8, _height);
    g.drawChars(v, 0, v.length, inX + 8, inY + 15);
    v = value.toCharArray();
    g.drawChars(v, 0, v.length, inX + 8, inY + 35);
    g.setClip(oldClip);
	}
  /**
   * Draws the node
   */
 public void drawNode(Graphics2D g,int offsetX,int offsetY)
 {
	//drawNodeShape(g,x + offsetX,y + offsetY);
        drawNewNodeShape(g,x + offsetX,y + offsetY);
 }
  /**
   * Draws the node
   * @param g is the graphic ref.
   * @param bufImg is the buffer ref.
   */
  public void bufferedDraw(Graphics2D g,BufferedImage bufImg,ALSystem alSysRef,int offX,int offY)
  {
     // Erase background.
    erase(g,alSysRef, x+offX, y+offY);

Graphics2D bufG = (Graphics2D)bufImg.getGraphics();

drawNode(g,offX,offY);
    
    // Copy image to canvas using current compositing.
    g.drawImage(bufImg, null,offX,offY);

  }
  
  /** Erases space containing type and redraws the background. */
  protected void erase(Graphics2D g,ALSystem alSysRef, int inX, int inY)
  {
    Composite curComp = g.getComposite();
    g.setComposite(AlphaComposite.SrcOver);
    g.setColor(alSysRef.getCanvas().getBackground());
    g.fillRect(inX, inY, _width, _height);     
    g.setComposite(curComp);
  }
}
