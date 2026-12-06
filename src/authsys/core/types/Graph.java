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
import authsys.core.handlers.GraphHandler;
import authsys.core.sys.AnimationUtil;
import authsys.core.types.GraphNode;
import java.util.ArrayList;
import java.util.LinkedList;
import java.awt.Graphics2D;

/**
 * A Type which is graph-like.
 * @author Sulaiman Abdul-Khabir
 * @version 1.0
 */
public class Graph extends Type implements iProperty
{
  /** The elements in the Graph. */
  private ArrayList _elements = null;

  /** The type's name */
  public static final String _typeName = "Graph";

  /** Variables for BFS animation */
  protected int _lastHead;
  protected int _startNode;
  protected int _lastNeighbor;
  protected int _goalValue;
  protected LinkedList _links;
  ArrayList _predecessor = null;

  /**
   * Creates new Graph.
   * @param sys the reference to the ALSystem object.
   * @param parent the parent TypeHandler.
   * @param type the Type name.
   * @param name the instance name.
   * @param temporary true for temporary variable, false otherwise.
   */
  public Graph(ALSystem sys, TypeHandler parent, String type, String name, boolean temporary)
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
        g.drawLine(gn.x+x+offW,gn.y+y+offH,g2.x+x+offW,g2.y+y+offH);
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
	
        g.drawLine(g1.x+x+offW,g1.y+y+offH,g2.x+x+offW,g2.y+y+offH);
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
    Type clone = new Graph(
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

    ((GraphHandler)_parent).onReSize(this);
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
    if (propID < 0 || propID > 7)
      throw new UnsupportedOperatorException("No such property or method");

    if (propID == 0)//addNode
    {
      if (arguments.length == 3)//value,x,y
      {
        int idx1 = Integer.parseInt(arguments[1].getValue());
	int idx2 = Integer.parseInt(arguments[2].getValue());

	GraphNode gn = new GraphNode(arguments[0].getValue(),idx1,idx2);
	gn.setID(_elements.size());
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

	if(_goalValue == Integer.parseInt(((GraphNode)_elements.get(idx1)).getValue()) )
          {
	    ((GraphNode)_elements.get(idx1)).setHighLight(true);
	    // now calculate the shortest path from the predecessor array:
            // Copyright Mark Watson, 1998.  Open Source and Open Content.
            // Shortest only for the BFS
	    int [] ret = new int[_elements.size() + 100];
	    int count = 0;
	    ret[0] = idx1;//((GraphNode)_elements.get(idx1)).ID;
	    count++;
	    for (int i=0; i<_elements.size(); i++) 
              {
		Integer pint = (Integer)_predecessor.get(ret[count - 1]);
	        ret[count] = pint.intValue();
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
return null;
}
  /**
   * Checks if a node is the neighbor of another node
   * @param nchild node to check links of
   * @param nparent potential neighbor of the node
   * @return true if the node is a link, false if no link
   */
  public boolean isLinkOf(int nchild,int nparent)
  {
      GraphNode gc = (GraphNode)_elements.get(nchild);
      GraphNode gp = (GraphNode)_elements.get(nparent);
    
      //loop through all links of nchild
     int x;
   for(x = 0;x < gc.getNumLinks();x++)
    {
      Integer l = (Integer)gc.getLink(x);
      if(l.intValue() == nparent)return true;
    }
  return false;
  }
  /**
   * Finds a common neighbor between two nodes
   * @param nchild node to check common link
   * @param nparent node to check common link
   * @return -1 if no common neighbors are found
   */
  public int findCommonLink(int nchild,int nparent)
  {
      GraphNode gc = (GraphNode)_elements.get(nchild);
      GraphNode gp = (GraphNode)_elements.get(nparent);
    
      //loop through all links of nchild
     int x;
   for(x = 0;x < gc.getNumLinks();x++)
    {      
      Integer l = (Integer)gc.getLink(x);
      int y;
      for(y = 0;y < gp.getNumLinks();y++)
       {
         Integer c = (Integer)gp.getLink(y);
         if(c.intValue() == l.intValue())return l.intValue();
       }
    }
  return -1;
  }

  /**
   * message handler (to implement BFS and DFS animations)
   * @param see Type.java
   * @return Object or null
   */
  public Object getMessage(String fromType,String toType,String iname,int msg,int value,Object other)
  {
    //Check for messages from the queue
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
          _predecessor.set(value,Integer.valueOf(_lastHead));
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
      default:break;
      }
    }
  //Check for messages from the stack  
  if(fromType.compareToIgnoreCase("ALStack")==0)
  {
    switch(msg){
	    case 0://push
		    if(_lastHead!=-1)
		    {
			    _predecessor.set(value,Integer.valueOf(_lastHead));  
		    }
		    break;
	    case 1://pop
		    if(-1 == _lastHead)
		    {
			    _lastHead = value;
			    if(-1 == _startNode)_startNode = value;
		    }
		    else
		    {
			  if(true == isLinkOf(value,_lastHead)){
			    Point p1 = null;
			    p1 = new Point(_lastHead,value);
			    _links.add(p1);

			    _lastHead = value;
                           }
                           else
                           {
                             int cl = findCommonLink(value,_lastHead);
			     //System.out.println("NON SIMPLE LINK: cl"+cl);
			     
                             if(-1 != cl){
			       //System.out.println("BACKTRACKING ONE LEVEL");
                               Point p1 = null;
			       p1 = new Point(cl,_lastHead);
			       _links.add(p1); 
			       p1 = null;
			       p1 = new Point(value,cl);
			       _links.add(p1);
                               _lastHead = value;
			     }
			     else //yuck, more than one level deep(forget about current stuff)
		             {
			       //System.out.println("NEED TO BACKTRACK MORE THAN ONE LEVEL: fromt:"+value);
			       _lastHead = -1;_lastNeighbor = -1;
			       //start from value
			       GraphNode gg = (GraphNode)_elements.get(value);
			       //find the nearest unvisited link of the current value node
			       LinkedList _nodes = new LinkedList();	     
			       _nodes.addLast(Integer.valueOf(value));
			       value = -1;
			       while((false == _nodes.isEmpty())&&(-1 == _lastHead))
			       {
			         Integer i = (Integer)_nodes.getFirst();
			         int nval = i.intValue();
			         //System.out.println("--NODE GOTFIRST: "+nval);
			         GraphNode ggg = (GraphNode)_elements.get(nval);
			         
			         for(int count = 0;(count < ggg.getNumLinks()) &&(-1 == _lastHead);count++)//Loop through all neighbors
			         {
			           Integer clink = (Integer)ggg.getLink(count);
			           GraphNode gcc = (GraphNode)_elements.get(clink.intValue());
			           if(false == gcc.getVisited())//GOOD WE FOUND SOMETHING WATSON
			           {
			             value = clink.intValue();
				     for(int loop = 0;loop < gcc.getNumLinks();loop++)
				     {
				       int yal = ((Integer)gcc.getLink(loop)).intValue();
				       GraphNode gpp = (GraphNode)_elements.get(yal);
				       if(true == gpp.getVisited()){
				         _lastHead = yal;
				         //System.out.println("------FOUND YOU: value: "+value+" _lastHead: "+_lastHead+"YAL: "+yal);	 
				       }
				     }
				  }
				  else
				  {
				    _nodes.addLast(Integer.valueOf(clink.intValue()));
				   //System.out.println("----ADDING QUEUE: "+clink.intValue());
				  }//end if
			        }//end for count
				 _nodes.removeFirst();
			     }//end while
			     //System.out.println("@@@@Adding very complex link: "+value+" from "+_lastHead);
			     Point pointy = null;
			     pointy = new Point(value,_lastHead);
			     _links.add(pointy);
			     _lastHead = value;
			     _nodes.clear();//BYE BYE WORLD!!!
		           }//end else -1 =cl(LAST CHANCE OK)
		         }//end else 
		       }//end if -1 ==_lastHead (else)
		     break;
	    default:
		    break;
    }//end switch
  }//end if (ALStack)
  
  return null;
  }
}//end class
