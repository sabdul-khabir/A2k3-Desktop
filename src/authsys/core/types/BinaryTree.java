package authsys.core.types;

import java.awt.Color;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.Composite;
import java.awt.AlphaComposite;
import authsys.core.sys.ALSystem;
import authsys.exceptions.NotAPointerException;
import authsys.exceptions.MismatchedTypeException;
import authsys.exceptions.UnsupportedOperatorException;
import authsys.core.interfaces.iProperty;
import authsys.core.interfaces.iArray;
import authsys.core.types.SimpleType;
import authsys.core.handlers.TypeHandler;
import authsys.core.handlers.TypeHandlers;
import authsys.core.handlers.PointerHandler;
import authsys.core.handlers.BinaryTreeHandler;
import authsys.core.sys.AnimationUtil;
import authsys.core.types.GraphNode;
import java.util.ArrayList;
import java.util.LinkedList;
import java.awt.Graphics2D;
import java.lang.Math;
import java.lang.Double;

/**
 * A Type which is BinaryTree-like.
 * @author Sulaiman Abdul-Khabir
 * @version 1.0
 */
public class BinaryTree extends Type implements iProperty
{
  /** The elements in the BinaryTree. */
  private ArrayList _elements = null;

  /** The type's name */
  public static final String _typeName = "binarytree";

  /** Variables for BFS animation */
  protected int _lastHead;
  protected int _startNode;
  protected int _lastNeighbor;
  protected int _goalValue;
  protected LinkedList _links;
  ArrayList _predecessor = null;

  /**
   * Creates new BinaryTree.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param temporary true for temporary variable, false otherwise.
   */
  public BinaryTree(ALSystem sys, TypeHandler parent, String type, String name, boolean temporary)
  {
    super(sys, parent, type, name, "", temporary);
    _elements = new ArrayList();
    _links = new LinkedList();
    _lastHead = -1;
    _startNode = -1;
    _lastNeighbor = -1;
    _goalValue = -1;
    _predecessor = new ArrayList();
    for(int x = 0;x < 100;x++)
	_predecessor.add(x,Integer.valueOf(-1));
  }
  /**
   * Gets the box containing all the nodes
   * @return Returns the graph size.
   */
  public Point getBoundingRect()
  {
    int maxX = Integer.MIN_VALUE;
    int maxY = Integer.MIN_VALUE;

    int numNodes = _elements.size();

    int x;

    for(x = 0;x < numNodes;x++)
      {
        GraphNode gn = (GraphNode)_elements.get(x);

        if(gn.x > maxX)maxX = gn.x;
        if(gn.y > maxY)maxY = gn.y;
      }
    return new Point(maxX,maxY);
  }

  /**
   * Draws the graph
   * @param g is the graphics ref.
   * @param x is the x position to draw at.
   * @param y is the y position to draw at.
   */
  public void draw(Graphics2D g, int x, int y)
  {
    int numNodes = _elements.size();	
    int j;

    //Draw links between nodes
    for(j = 0;j < numNodes;j++)
    {
      GraphNode gn = (GraphNode)_elements.get(j);
      int numEdges = gn.getNumLinks();
      int offW = gn._width/2;
      int offH = gn._height/2;
      

        //Set link color
      g.setColor(Color.blue);//yellow);
      for(int i = 0;i < numEdges;i++)
      {
        Integer ind = (Integer)gn.getLink(i);
        GraphNode g2 = (GraphNode)_elements.get(ind.intValue());

        int x1 = gn.x+x+offW;
        int y1 = gn.y+y+offH;
        int x2 = g2.x+x+offW;
        int y2 = g2.y+y+offH;

        //Double slope1 = new Double((y2-y1)/(x2-x1));
        //Double slope2 = new Double((y1-y1)/(x1-x1));

        //int radius = 5;
	
        //Double X1 = new Double (radius*(Math.cos(Math.atan(slope1))));
        //Double Y1 = new Double (radius*(Math.sin(Math.atan(slope1))));
        //Double X2 = new Double (radius*(Math.cos(Math.atan(slope2))));
        //Double Y2 = new Double (radius*(Math.sin(Math.atan(slope2))));
	
	//g.drawLine(Math.abs(X1.intValue()),Math.abs(Y1.intValue()),Math.abs(X2.intValue()),Math.abs(Y2.intValue()));
		
	g.drawLine(x1,y1+10,x2,y2-10);
	
      }
    }
    //Draw the visited link list
    g.setColor(Color.red);
    for(j = 0;j < _links.size();j++)
    {
       int ind1 = ((Point)_links.get(j)).x;
       int ind2 = ((Point)_links.get(j)).y;

        GraphNode g1 = (GraphNode)_elements.get(ind1);
        GraphNode g2 = (GraphNode)_elements.get(ind2);

	int offW = g1._width/2;
	int offH = g1._height/2;


        int x1 = g1.x+x+offW;
        int y1 = g1.y+y+offH;
        int x2 = g2.x+x+offW;
        int y2 = g2.y+y+offH;

        //double slope1 = (y2-y1)/(x2-x1);
        //double slope2 = (y1-y2)/(x1-x2);

        //int radius = 5;
	
        //Double X1 = new Double (radius*(Math.cos(Math.atan(slope1))));
        //Double Y1 = new Double (radius*(Math.sin(Math.atan(slope1))));
        //Double X2 = new Double (radius*(Math.cos(Math.atan(slope2))));
        //Double Y2 = new Double (radius*(Math.sin(Math.atan(slope2))));


	// g.drawLine(Math.abs(X1.intValue()),Math.abs(Y1.intValue()),Math.abs(X2.intValue()),Math.abs(Y2.intValue()));

	g.drawLine(x1,y1+10,x2,y2-10);
	
    }

    for(j = 0;j < numNodes;j++)
    {
	    ((GraphNode)_elements.get(j)).drawNode(g,x,y);
    }
    
    _lastPoint.setLocation(x, y);
    
    _modified = false;

  }
  /**
   * Gets a temporary copy of this type
   * @return Returns a copy of this type.
   */
  public Type createTempCopy()
  {
    Type clone = new BinaryTree(
    _alSys,
    _parent,
    new String((char[])_name.toCharArray().clone()),
    new String((char[])getValue().toCharArray().clone()),
    true);
    //TODO: copy node values
    return clone;
  }
  /**
   * Resize the graph
   */
  public void onGraphResize()
  {

    ((BinaryTreeHandler)_parent).onReSize(this);
  }
/*********************IMPLMENT iProperty**********************************************************/
  /**
   * Gets the ID specified by the property name.
   * @param propertyName the property name.
   * @return a the ID associated with the property name specified.
   */
  public int getID(String propertyName)
  {
    if (propertyName.equalsIgnoreCase("addNode"))
      return 0;
    if (propertyName.equalsIgnoreCase("addLink"))
      return 1;
    if (propertyName.equalsIgnoreCase("getNeighbor"))
      return 2;    
    if (propertyName.equalsIgnoreCase("getValue"))
      return 3;
    if (propertyName.equalsIgnoreCase("getVisited"))
      return 4;
    if (propertyName.equalsIgnoreCase("setVisited"))
      return 5;
    if (propertyName.equalsIgnoreCase("getNumLinks"))
      return 6;
    if (propertyName.equalsIgnoreCase("setGoal"))
      return 7;
    if (propertyName.equalsIgnoreCase("setValue"))
      return 8;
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
    if (propID < 0 || propID > 8)
      throw new UnsupportedOperatorException("No such property or method");

    if (propID == 0)//addNode
    {
      if (arguments.length == 3)//value,x,y
      {
        int idx1 = Integer.parseInt(arguments[1].getValue());
	int idx2 = Integer.parseInt(arguments[2].getValue());

	GraphNode gn = new GraphNode(arguments[0].getValue(),idx1,idx2);
	gn.setID(_elements.size());
       System.out.println("ID ="+gn.ID);
	_elements.add(gn);	//add node to this graph 
	Point p = getBoundingRect();

	/** Resize accordingly */
	 setDimension(p.x+85,p.y+75);
         onGraphResize();
         invalidate(true);

        TypeHandlers ths = _alSys.getTypeHandlers();
        ths.clearCanvas(); 

      }
      return null;
    }

    if (propID == 1)//addLink
    {
      if (arguments.length == 2)//index of node,index of neighbor node
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());
        int idx2 = Integer.parseInt(arguments[1].getValue());
        ((GraphNode)_elements.get(idx1)).addLink(idx2);
         invalidate(true);
         TypeHandlers ths = _alSys.getTypeHandlers();
         ths.clearCanvas();
      }
      return null;
    }

    if (propID == 2)//getNeighbor
    {

      if (arguments.length == 1)//1
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());

        GraphNode gn = (GraphNode)_elements.get(idx1);
        TypeHandlers ths = _alSys.getTypeHandlers();

        Array a = (Array)ths.createInstance("integer[]","Neighbors"+idx1, null, true);

        int count = gn.getNumLinks();
        int sizes[] = {count};
        ((iArray)a).setSize(sizes);

	for(int x = 0;x < gn.getNumLinks();x++)
	{
          sizes[0] = x;
          SimpleType t = (SimpleType)a.getElement(sizes);
          t.setValue(((Integer)gn.getLink(x)).toString());
	}	
	return a;
      }
      return null;
    }
	
    if (propID == 3)//getValue
    {
      if (arguments.length == 1)//1argument, the index of the node to get the value of
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());
System.out.println("getValue: "+idx1);
	if(_goalValue == Integer.parseInt(((GraphNode)_elements.get(idx1)).getValue()) )
          {
	    ((GraphNode)_elements.get(idx1)).setHighLight(true);
	    // now calculate the shortest path from the predecessor array:
            // Copyright Mark Watson, 1998.  Open Source and Open Content.
	    int [] ret = new int[_elements.size() + 100];
	    int count = 0;
	    ret[0] = idx1;//((GraphNode)_elements.get(idx1)).ID;
	    count++;
	    for (int i=0; i<_elements.size(); i++) 
              {
		      //System.out.println("Before get(ret["+(count-1)+"]);");
		      //System.out.println("value of ret[n]"+(ret[count-1]));
		      System.out.println("count:"+count+"i"+i);
		      System.out.println("ret["+(count-1)+"]="+ret[count-1]+";");
		Integer pint = (Integer)_predecessor.get(ret[count - 1]);
		System.out.println("pget= "+pint.intValue());
	        ret[count] = pint.intValue();
		System.out.println("ret[count]="+ret[count]);
		if(ret[count]==-1){System.out.println("ID IS MINUS");
			ret[count] =-ret[count];// _startNode;
		}
		//ret[count] = ((GraphNode)_elements.get(pint.intValue())).ID;
	        count++;
	        if (ret[count - 1] == _startNode)  break;  // back to starting node
	      }
            _links.clear();
            for(int i = 0;i < count-1;i+=1)
	    {
              Point p = new Point(ret[i],ret[i+1]);
              _links.add(p);
	    }
          }

	  String s = ((GraphNode)_elements.get(idx1)).getValue();
	  Type t=new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT),"temp",s,true);
	  return t;
      }
      return null;
    }
    if (propID == 4)//getVisited
    {
      if (arguments.length == 1)//1 arg the index of node to getVistied status
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());
	String s = Integer.toString((((GraphNode)_elements.get(idx1)).getVisited())?1:0);

        Type t = new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT), "temp",s,true);
	  return t;
      }
      return null;
    }
    if (propID == 5)//setVisited index of node, then boolean value
    {
      if (arguments.length == 2)//2
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());//index of node
	int idx2 = Integer.parseInt(arguments[1].getValue());//boolean value

	GraphNode gn = (GraphNode)_elements.get(idx1);
	gn.setVisited((idx2>0)?true:false);
      }
      return null;
    }
    if (propID == 6)//getNumLinks
    {
      if (arguments.length == 1)//1argument, the index of the node to get the number of neigbors
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());
	String s = Integer.toString(((GraphNode)_elements.get(idx1)).getNumLinks());
	Type t=new SimpleType(_alSys, null, SimpleType.getTypeName(SimpleType.ST_INT),"temp",s,true);
	return t;
      }
      return null;
    }
    if (propID == 7)//setGoal
    {
      if (arguments.length == 1)//1argument, the value of the goal
      {
        int idx1 = Integer.parseInt(arguments[0].getValue());
	_goalValue = idx1;
      }
      return null;
    }
    if(propID == 8)//Set value
     {
      if (arguments.length == 2)// 2 Arguments; 1st is index, 2nd is value
       {
        int idx1 = Integer.parseInt(arguments[0].getValue());
        int idx2 = Integer.parseInt(arguments[1].getValue());
	//((GraphNode)_elements.get(idx1)).setHighLight(true);
	
	((GraphNode)_elements.get(idx1)).value = arguments[1].getValue();
        //((GraphNode)_elements.get(idx1)).setHighLight(false);	
       }
       return null;   
     }
return null;
}
/*********************IMPLEMENT iOperator**********************************************************/
  /** message handler (to implement BFS animation)*/
  public Object getMessage(String fromType,String toType,String iname,int msg,int value,Object other)
  {
    if(fromType.compareToIgnoreCase("ALQueue")==0)
    {
      switch(msg){
      case 0://enqueue
        //if head is not set then set it 
        //other wise this is a neborbor(hightlight it)
        if(_lastHead!=-1)
        {
          _lastNeighbor = value;//parent has to be set first
          Point p1 = null;
          p1 = new Point(_lastHead,_lastNeighbor);
          _links.add(p1);//add to list of visted links
	  System.out.println("_predecessor.add("+value+","+_lastHead+");");
	  //index , element to insert
          _predecessor.set(value,Integer.valueOf(_lastHead));
	  Integer iiii = (Integer)_predecessor.get(value);
	  System.out.println("iiii"+iiii.intValue());
        }
      break;
      case 1://front or head
        if(-1 == _lastHead)
        {
          _lastHead = value;
          if(-1 == _startNode)_startNode = value;
        }
      break;
      case 2://remove front or dequeue
        _lastHead = -1;
      break;
      case 3://is empty
      //if(1==value);//Object holds an integer object -1 = no found else index of node found
      break;
      default:break;
      }
    }
   return null;
  }
}//end class
