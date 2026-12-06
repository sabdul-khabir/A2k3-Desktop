package authsys.core.sys;
/**
 * A Class containing static methods which return prewritten algorithms for use
 * in the Authoring System 2002.
 * @author Tommy Gigler, dos equis team 2k3
 * @version 1
 */
public class Algorithms
{
  /** Creates new Algorithms. */
  public Algorithms()
  {
  }
  
  /**
   * Returns a string that contains code for SelectionSort.
   * @return a string contianing code for SelectionSort.
   */
  public static String getSelectionSort()
  {
    return "// SELECTION SORT\n\nstart\ninteger size = 10\n  integer a[size]\n  integer next = 0\n  integer from = 0\n  integer minPos\n  a.randomize()\n\n  while(next < size - 1)\n    minPos = next\n    from = next\n    while(from < size)\n      if(a[minPos] > a[from])\n        minPos = from\n      endif\n      from = from + 1\n    endwhile\n    if(minPos != next)\n      a.swap(minPos, next)\n    endif\n    next = next + 1\n  endwhile\nend";
  }
  
  /**
   * Returns a string that contains code for InsertionSort.
   * @return a string containing code for InsertionSort.
   */
  public static String getInsertionSort()
  {
    return "// INSERTION SORT\n\nstart\n   integer size = 10\n   integer a[size]\n   integer i = 0\n   integer j\n\n   a.randomize()\n\n   while( i < size - 1)\n     j = i + 1\n     while(j < size)\n       if(a[j] < a[i])\n          a.swap(i, j)\n       endif\n       j = j + 1\n     endwhile\n     i = i + 1\n   endwhile\nend";
  }
  
  /**
   * Returns a string that contains code for bubblesort.
   * @return a string contianing code for bubbleSort.
   */
  public static String getBubbleSort()
  {
    return "// BUBBLE SORT\n\nstart\n\n   integer size = 10\n   integer A[size]\n   integer fence = size - 1\n   integer i\n\n   A.randomize()\n\n   while(fence > 0)\n     i = 0\n     while(i < fence)\n       if(A[i] > A[i + 1])\n          A.swap(i, i + 1)\n       endif\n       i = i + 1\n     endwhile\n     fence = fence - 1\n   endwhile\n\nend\n\n";
  }
  
  /**
   * Returns a string that contains code for linear search.
   * @return a string contianing code for linear search.
   */
  public static String getLinearSearch()
  {
    return "// LINEAR SEARCH\n\nstart\n\n   integer A[10]\n   integer n\n   integer searchValue\n\n   A.randomize(1,15)\n   n = 0\n   searchValue = 12\n\n   while(n < 10)\n      if(A[n] == searchValue)\n          end\n      endif\n      n = n + 1\n   endwhile\n   n = 0-1\nend\n\n";
  }
  
  /**
   *Ruturns a string that contains code for factorial
   *@return a stirng containing code for factorial
   */
  public static String getFactorial()
  {
    return "// Factorial\n\nbeginfunction\nfact(x,&y)\n  integer t\n  if(x == 0)\n    if(y <= 1)\n      y = 1\n    endif\n    return\n  else\n    t = x\n    x = x - 1\n    fact(x,y)\n    y = t * y\n  endif\nendfunction\nstart\n  integer ans = 0\n  integer num = 7\n  fact(num,ans)\nend";
  }
  
  /**
   *Returns a string that contans code for bruteForce
   *@return a string containing code for brute_force
   */
  public static String getBruteForce()
  {
    return "// Brute Force Pattern Matching\ninteger sizeA = 15\ninteger sizeB = 9\nchar a[sizeA]\nchar b[sizeB]\n\nbeginfunction\nbruteForce(&test)\n  integer ai\n  integer bj\n  integer count\n\n  while(ai <= sizeA - sizeB)\n    bj = 0\n    while(bj < sizeB)\n      if(a[ai] == b[bj])\n        bj = bj + 1\n        count = count + 1\n        ai = ai + 1\n      else\n        if(count != bj)\n          count = 0\n        endif\n        ai = ai + 1\n        break\n      endif\n    endwhile\n    if(count == sizeB - 1)\n      test = true\n      break\n    endif\n  endwhile\nendfunction\n\nstart\n  boolean found = false\n\n  a = \"GCATCGCAGAGAGT\"\n  b = \"GCAGAGAG\"\n  bruteForce(found)\nend";
  }
  /**
   *Returns a string that contans code for MergeSort
   *@return a string containing code for MergeSort
   */
  public static String getMergeSort()
  {
    return "//MERGE SORT\n\ninteger size = 10\ninteger A[size]\nbeginfunction\nMergeSort(Low, High)\n  integer Mid\n  if (Low < High)\n    Mid = (Low + High)/2\n    MergeSort(Low, Mid)\n    Mid = Mid + 1\n    MergeSort(Mid, High)\n  Merge(Low,Mid,High)\n  endif\nendfunction\n\nbeginfunction\n Merge(Low, Mid, High)\n  integer Temp[size]\n  integer First1 = Low\n  integer Last1 = Mid - 1\n  integer First2 = Mid\n  integer Last2 = High\n  integer Index = First1\n\n  while((First1 <= Last1) && (First2 <= Last2))\n    if (A[First1] < A[First2])\n      Temp[Index] = A[First1]\n      First1 = First1 + 1\n    else\n      Temp[Index] = A[First2]\n      First2 = First2 + 1\n    endif\n    Index = Index + 1\n  endwhile\n\n  while(First1 <= Last1)\n    Temp[Index] = A[First1]\n    First1 = First1 + 1\n    Index = Index + 1\n  endwhile\n\n  while(First2 <= Last2)\n    Temp[Index] = A[First2]\n    First2 = First2 + 1\n    Index = Index + 1\n  endwhile\n\n  Index = Low \n  while(Index<=High)\n    A[Index] = Temp[Index]\n    Index = Index + 1\n  endwhile\nendfunction\n\nstart\n  integer Low\n  integer High = size - 1\n  A.randomize()\n  MergeSort(Low, High)\nend";
  }
  /**
   *Returns a string that contans code for QuickSort
   *@return a string containing code for QuickSort
   */
  public static String getQuickSort()
  {
    return "//QUICK SORT\ninteger size = 10\ninteger A[size]\n\nbeginfunction\nquicksort(low, high)\n  integer pivot\n  integer left\n  integer right\n  left = low\n  right = high\n  pivot = A[(low + high)/2]\n\n  while (right >= left)\n    while (A[right] > pivot)\n      right = right - 1\n    endwhile\n    while (A[left] < pivot)\n      left = left + 1\n    endwhile\n    if (left <= right)\n      A.swap(left, right)\n      left = left + 1\n      right = right - 1\n    endif\n  endwhile\n  if(low < right)\n    quicksort(low, right)\n  endif\n  if(left < high)\n    quicksort(left, high)\n  endif\nendfunction\n\nstart\n  integer low\n  integer high = size - 1\n  A.randomize()\n  quicksort(low, high)\nend";
  }
  /**
   *Returns a string that contans code for a recursive QuickSort
   *@return a string containing code for a recursive QuickSort
   */
  public static String getRecQuickSort()
  {
    return "//Recursive Quick Sort\ninteger size = 10\ninteger A[size]\ninteger temp\n\nbeginfunction\nQuicksort(low, high)\n  integer q\n  if(low < high)\n  Partition(low, high)\n    q = temp\n    Quicksort(low, q-1)\n    Quicksort(q+1, high)\n  endif\nendfunction\n\nbeginfunction\nPartition(low, high)\n  integer pivot\n  integer pos\n  integer i = low+1\n  pos = low\n  pivot = a[pos]\n  while (i<=high)\n    if(a[i] < pivot)\n      pos = pos + 1\n      a.swap(pos,i)\n    endif\n    i = i + 1\n  endwhile\n  a.swap(low,pos)\n  temp = pos\nendfunction\n\nstart\n  integer low\n  integer high = size - 1\n  A.randomize()\n  Quicksort(low, high)\nend";
  }
  
  
  
  /**
   * Returns a string that contains the code for DepthFirstSearch
   * @return a string containing code for a DepthFirstSearch
   * this was added on 3/6/03 by the DFS team
   */
  public static String getDepthFirstSearch()
  {
    return "//Depth First Search\n\n"+
   "start\n\n" +
   "ALStack s\n" +
   "Graph gh\n" +
   "integer startNode\n" +
   "integer goalVal\n" +
   "integer head\n" +
   "integer i\n" +
   "integer connected[5]\n\n" +
  
   "startNode = 1\n" +
   "goalVal = 9\n\n" +
   "gh.addNode(\"5\",80,50)\n" +
   "gh.addNode(\"8\",190,50)\n" +
   "gh.addNode(\"2\",25,150)\n" +
   "gh.addNode(\"6\",135,150)\n" +
   "gh.addNode(\"3\",245,150)\n" +
   "gh.addNode(\"4\",80,250)\n" +
   "gh.addNode(\"9\",190,250)\n" +
   "gh.addNode(\"7\",25,350)\n" +
   "gh.addNode(\"10\",100,350)\n" +
   "gh.addNode(\"11\",175,350)\n" +
   "gh.addNode(\"15\",245,350)\n" +
   "gh.addLink(0,2)\n" +
   "gh.addLink(0,3)\n" +
   "gh.addLink(1,3)\n" +
   "gh.addLink(1,4)\n" +
   "gh.addLink(2,0)\n" +
   "gh.addLink(2,5)\n" +
   "gh.addLink(3,0)\n" +
   "gh.addLink(3,1)\n" +
   "gh.addLink(3,5)\n" +
   "gh.addLink(3,6)\n" +
   "gh.addLink(4,1)\n" +
   "gh.addLink(4,6)\n" +
   "gh.addLink(5,2)\n" +
   "gh.addLink(5,3)\n" +
   "gh.addLink(5,7)\n" +
   "gh.addLink(5,8)\n" +
   "gh.addLink(6,3)\n" +
   "gh.addLink(6,4)\n" +
   "gh.addLink(6,9)\n" +
   "gh.addLink(6,10)\n" +
   "gh.addLink(7,5)\n" +
   "gh.addLink(8,5)\n" +
   "gh.addLink(9,6)\n" +
   "gh.addLink(10,6)\n" +
   "gh.setGoal(goalVal)\n" +
   "if (goalVal==gh.getValue(startNode))\n" +
   " end\n" +
   "endif\n\n" +
   "s.Push(startNode)\n\n" +
   "while(0==s.IsEmpty())\n" +
   " head = s.pop()\n" +
   " gh.setVisited(head,true)\n" +
   " if(gh.getNumLinks(head)>0)\n" +
   "  connected=gh.getNeighbor(head)\n" +
   "  i = 0\n" +
   "  while(i<gh.getNumLinks(head))\n" +
   "   if(0==gh.getVisited(connected[i]))\n" +
   "    s.Push(connected[i])\n" +
   "    if(gh.getValue(connected[i])==goalVal)\n" +
   "     end\n" +
   "    endif\n" +
   "   endif\n" +
   "   i = i + 1\n" +
   "  endwhile\n" +
   "endwhile\n" +
   "end\n" ;
  }
  
  
  /**
   *Returns a string that contains code for BreadthFirstSearch
   *@return a string containing code for a BreadthFirstSearch
   */
  public static String getBreadthFirstSearch()
  {
    return "//Breadth First Search\n"+
    "\n"+
    "start\n"+
    "Graph gh\n"+
    "ALQueue q\n"+
    "integer startNode\n"+
    "integer goalVal\n"+
    "integer head\n"+
    "integer connected[5]\n"+
    "integer i\n"+
    "\n"+
    "  startNode = 1\n"+
    "  goalVal   = 9\n"+
    "\n"+
    "\n"+
    "  gh.addNode(\"5\",80,50)\n"+
    "  gh.addNode(\"8\",190,50)\n"+
    "  gh.addNode(\"2\",25,150)\n"+
    "  gh.addNode(\"6\",135,150)\n"+
    "  gh.addNode(\"3\",245,150)\n"+
    "  gh.addNode(\"4\",80,250)\n"+
    "  gh.addNode(\"9\",190,250)\n"+
    "  gh.addLink(0,2)\n"+
    "  gh.addLink(0,3)\n"+
    "  gh.addLink(1,3)\n"+
    "  gh.addLink(1,4)\n"+
    "  gh.addLink(2,0)\n"+
    "  gh.addLink(2,5)\n"+
    "  gh.addLink(3,0)\n"+
    "  gh.addLink(3,1)\n"+
    "  gh.addLink(3,5)\n"+
    "  gh.addLink(3,6)\n"+
    "  gh.addLink(4,1)\n"+
    "  gh.addLink(4,6)\n"+
    "  gh.addLink(5,2)\n"+
    "  gh.addLink(5,3)\n"+
    "  gh.addLink(6,3)\n"+
    "  gh.addLink(6,4)\n"+
    "  gh.setGoal(goalVal)\n"+
    "\n"+
    "  if(goalVal == gh.getValue(startNode))\n"+
    "    end\n"+
    "  endif\n"+
    "\n"+
    "  q.Push(startNode)\n"+
    "\n"+
    "  while(0 == q.IsEmpty())\n"+
    "    head = q.Front()\n"+
    "    gh.setVisited(head,true)\n"+
    "    if(gh.getNumLinks(head) > 0)\n"+
    "      connected = gh.getNeighbor(head)\n"+
    "      i = 0\n"+
    "      while(i < gh.getNumLinks(head))\n"+
    "        if(0 == gh.getVisited(connected[i]))\n"+
    "          q.Push(connected[i])\n"+
    "          if(gh.getValue(connected[i])==goalVal)\n"+
    "            end\n"+
    "          endif\n"+
    "        endif\n"+
    "        i = i + 1\n"+
    "      endwhile\n"+
    "    endif\n"+
    "    q.Pop()\n"+
    "  endwhile\n"+
    "\n"+
    "end";
  }
  
 /**
  *Returns a string that contans code for a Fibonacci
  *@return a string containing code for a Fibonacci
  *Changes made, addition of array to hold sequence of result by authoring 2k3 team
  */
  public static String getFibonacci()
  {
    return "//Fibonacci Algorithm\ninteger i=7\ninteger res[i]\nbeginfunction\nfib(n, &r)\n  integer ir\n  integer ir2\n  if(n < 2)\n    r = 1\n    return\n  endif\n\n  fib(n - 1, ir)\n res[n-2]=ir\nfib(n -2, ir2)\n r = ir + ir2\n res[i-1]=r\nendfunction\n\nstart\n  integer result\n  fib(i, result)\nend\n";
  }
  /**
   *Returns a string that contans code for Towers of Hanoi
   *@return a string containing code for a Towers of Hanoi
   */
  public static String getTowersOfHanoi()
  {
    return "// Towers of Hanoi\n\ninteger size\nchar pos[3]\ninteger pole1[5]\ninteger pole2[5]\ninteger pole3[5]\nstring from\nstring to\n\nbeginfunction\nTower(disks,a,b,c,&moves)\n  if(disks==1)\n        from = pos[a]\n    to = pos[c]\n    showswap(from, to)\n    moves = moves +1\n  else\n    Tower(disks-1,a,c,b,moves)\n    Tower(1,a,b,c,moves)\n    Tower(disks-1,b,a,c,moves)\n  endif\nendfunction\n\nbeginfunction\nshowswap(from, to)\n  integer i=size-1\n  integer fmove\n  integer tmove\n  if(from==\"l\"&&to==\"c\")\n    while(pole1[i]==0)\n      i=i-1\n    endwhile\n    fmove=i\n    i=0\n    while(pole2[i]!=0)\n      i=i+1\n    endwhile\n    tmove=i\n   pole2[tmove]=pole1[fmove]\n    pole1[fmove]=0\n  return\n  endif\n  if(from==\"l\"&&to==\"r\")\n    while(pole1[i]==0)\n      i=i-1\n    endwhile\n    fmove=i\n    i=0\n    while(pole3[i]!=0)\n      i=i+1\n    endwhile\n    tmove=i\n    pole3[tmove]=pole1[fmove]\n    pole1[fmove]=0\n  return\n  endif\n  if(from==\"c\"&&to==\"l\")\n    while(pole2[i]==0)\n      i=i-1\n    endwhile\n    fmove=i\n    i=0\n    while(pole1[i]!=0)\n      i=i+1\n    endwhile\n    tmove=i\n    pole1[tmove]=pole2[fmove]\n    pole2[fmove]=0\n  return\n  endif\n  if(from==\"c\"&&to==\"r\")\n    while(pole2[i]==0)\n      i=i-1\n    endwhile\n    fmove=i\n    i=0\n    while(pole3[i]!=0)\n      i=i+1\n    endwhile\n    tmove=i\n    pole3[tmove]=pole2[fmove]\n    pole2[fmove]=0\n  return\n  endif\n  if(from==\"r\"&&to==\"l\")\n    while(pole3[i]==0)\n      i=i-1\n    endwhile\n    fmove=i\n    i=0\n    while(pole1[i]!=0)\n      i=i+1\n    endwhile\n    tmove=i\n    pole1[tmove]=pole3[fmove]\n    pole3[fmove]=0\n  return\n  endif\n  if(from==\"r\"&&to==\"c\")\n    while(pole3[i]==0)\n      i=i-1\n    endwhile\n    fmove=i\n    i=0\n     while(pole2[i]!=0)\n      i=i+1\n    endwhile\n    tmove=i\n    pole2[tmove]=pole3[fmove]\n    pole3[fmove]=0\n  endif\nendfunction\n\nstart\n  integer disks =4\n  integer moves\n  string from\n  string to\n  integer a = 0\n  integer b = 1\n  integer c = 2\n  pos[0] = \"l\"\n  pos[1] = \"c\"\n  pos[2] = \"r\"\n  pole1[0]=4\n  pole1[1]=3\n  pole1[2]=2\n  pole1[3]=1\n  size =disks\n  Tower(disks,a,b,c,moves)\nend\n";
  }
  
 
  /**
   * Returns a string that contains code for binary search.
   * @return a string contianing code for binary search.
   */
  public static String getBinarySearch()
  {
    return "// BINARY SEARCH\n\nstart\n   integer A[10]\n   integer hi\n   integer mid\n   integer lo\n   integer searchValue\n   integer i\n   boolean found\n\n   // Fill A with 1 to 10: binary search needs a sorted array\n   i = 0\n   while(i < 10)\n      A[i] = i + 1\n      i = i + 1\n   endwhile\n   lo = 0\n   hi = 9\n   found = false\n   searchValue = 7\n\n   while(found == false)\n      mid = (hi + lo) / 2\n      if(A[mid] == searchValue)\n         found = true         \n      else \n         if(A[mid] < searchValue)\n            lo = mid + 1\n         else\n            hi = mid - 1\n         endif\n      endif\n      if(hi < lo)\n         end\n      endif\n   endwhile\nend\n\n";
  }
  public static String getTomsSortAndSearch()
  {
    return "// MERGE SORT\n\nbeginfunction\nmergesort(a, low, high) \n  integer i = 0\n  integer pivot = (low + high) / 2\n  integer length = high - low + 1\n  integer m1 = 0\n  integer working[length]\n  integer m2 = pivot \n  if(low == high)  \n            return\n  endif \n\n  mergesort(a, low, pivot)\n  mergesort(a, pivot + 1, high)\n  while(i < length)  \n    working[i] = (*a)[low + i]\n    i = i + 1\n  endwhile\n  i = 0\n  while(i < length) \n    if(m2 <= high-low)  \n      if(m1 <= pivot-low)  \n        if(working[m1] > working[m2])  \n          (*a)[i+low] = working[m2]\n          m2 = m2 + 1\n        else  \n          (*a)[i+low] = working[m1]\n          m1 = m1 + 1\n        endif\n      else  \n        (*a)[i+low] = working[m2]\n        m2 = m2 + 1 \n      endif\n    else  \n      (*a)[i+low] = working[m1]\n      m1 = m1 + 1\n    endif\n    i = i + 1\n  endwhile\nendfunction \n\n\nstart\ninteger size = 10\ninteger a[size]\na.randomize()\n\n  mergesort(&a, 0, size - 1)\n\nend";
  }
/***
 * This is the implementation for the insert function in the Binary Search Tree algorithm.
 * @author Don Pham, Jose Sanchez, Leon Harper
 * **/
 public static String gettreeInsert()
  {
   return "//BINARY TREE INSERT\nbinarytree tree\ninteger parent\ninteger left\ninteger right\ninteger value\nstring msg \n\n\n\n\n// Draw Tree\ntreeinit()\n parent = 10\n left = 1\n msg = \"Drawing\"\n\n // Draw Nodes\n while(parent < 300)\n  right = 0\n  while(right<left)\n   tree.addnode(0,(450/(left+1))*(right+1),parent)\n   right = right + 1\n  endwhile\n  parent = parent + 90\n  left = left * 2\n endwhile\n\n // Draw Links\n parent = 100\n left = 1\n\n while(parent < 300)\n  right = 0\n  while(right < left)\n   tree.addlink(right, ((right)*2)+1)\n   tree.addlink(right, ((right)*2)+2)\n   right = right + 1\n endwhile\n  parent = parent+90\n  left = (left*2)+1\n endwhile\n  parent = 0\n  left = 0\n  right = 0\n\n  msg = \"\"\n\nendfunction\n\n\n\n\n//goleft and goright functions\n\ngoleft()\n tree.setvisited(parent, false)\n parent = (parent *2)+1\n right = (left *2)+2\n left = (left *2)+1\nendfunction\n\ngoright()\n tree.setvisited(parent, false)\n parent = (parent *2)+2\n left = (right *2) +1\n right = (right *2) +2\nendfunction\n\n\n// Insert Function\ninsert(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n   if (tree.getvalue(parent) == 0)\n    tree.setvalue(parent,value)\n    left = 15\n    msg = \"Inserted\"\n   else\n\n    if (value == tree.getvalue(parent))\n     left = 15\n     msg = \"Duplicate\"\n    else\n\n     if (value < tree.getvalue(parent))\n      goleft()\n     else\n\n     goright()\n\n    endif\n  endif\n  tree.setvisited(parent, false)\n endwhile\n\nendfunction\n\n\n// Delete Function\ndelete(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n  if (tree.getvalue(parent) == 0)\n   left = 15\n   msg = \"NotFound\"\n  else\n\n\n  if (value == tree.getvalue(parent))\n   tree.setvalue(parent,0)\n    while((left < 15) && ((tree.getvalue(left)!=0)||(tree.getvalue(right) !=0)))\n     if (tree.getvalue(left) !=0)\n      tree.setvalue(parent, tree.getvalue(left))\n      tree.setvalue(left,0)\n      goleft()\n     else\n      tree.setvalue(parent, tree.getvalue(right))\n      tree.setvalue(right, 0)\n      goright()\n     endif\n    tree.setvisited(parent, false)\n    endwhile\n    left = 15\n  else\n\n\n  if (value < tree.getvalue(parent))\n   goleft()\n  else\n\n  if (value > tree.getvalue(parent))\n   goright()\n endif\n endif\n endif\n endif\n\n endwhile\n\nendfunction\n\n\n\n// Search Function\nsearch(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n   if (tree.getvalue(parent) == 0)\n    left = 15\n    msg = \"NotFound\"\n   else\n\n    if (value == tree.getvalue(parent))\n     left = 15\n     msg = \"Found\"\n    else\n\n     if (value < tree.getvalue(parent))\n      goleft()\n     else\n\n     goright()\n\n    endif\n  endif\n  tree.setvisited(parent, false)\n endwhile\n\nendfunction\n\n\n\n// Main Program\nstart\n treeinit()\n\n// You may place\n// insertions here\n\n insert(3)\n insert(5)\n insert(4)\n insert(6)\n insert(2)\n insert(1)\nend\n";     
  }
/***
 * This is the implementation for the deletion function in the Binary Search Tree algorithm.
 * @author Don Pham, Jose Sanchez, Leon Harper
 * **/
  public static String gettreeDelete()
  {
       return "//BINARY TREE DELETE\nbinarytree tree\ninteger parent\ninteger left\ninteger right\ninteger value\nstring msg \n\n\n\n\n// Draw Tree\ntreeinit()\n parent = 10\n left = 1\n msg = \"Drawing\"\n\n // Draw Nodes\n while(parent < 300)\n  right = 0\n  while(right<left)\n   tree.addnode(0,(450/(left+1))*(right+1),parent)\n   right = right + 1\n  endwhile\n  parent = parent + 90\n  left = left * 2\n endwhile\n\n // Draw Links\n parent = 100\n left = 1\n\n while(parent < 300)\n  right = 0\n  while(right < left)\n   tree.addlink(right, ((right)*2)+1)\n   tree.addlink(right, ((right)*2)+2)\n   right = right + 1\n endwhile\n  parent = parent+90\n  left = (left*2)+1\n endwhile\n  parent = 0\n  left = 0\n  right = 0\n\n  msg = \"\"\n\n//Preliminary Tree Insertion\n tree.setvalue(0,3)\n tree.setvalue(1,2)\n tree.setvalue(2,5)\n tree.setvalue(3,1)\n tree.setvalue(5,4)\n tree.setvalue(6,6)\nendfunction\n\n\n\n\n//goleft and goright functions\n\ngoleft()\n tree.setvisited(parent, false)\n parent = (parent *2)+1\n right = (left *2)+2\n left = (left *2)+1\nendfunction\n\ngoright()\n tree.setvisited(parent, false)\n parent = (parent *2)+2\n left = (right *2) +1\n right = (right *2) +2\nendfunction\n\n\n// Insert Function\ninsert(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n   if (tree.getvalue(parent) == 0)\n    tree.setvalue(parent,value)\n    left = 15\n    msg = \"Inserted\"\n   else\n\n    if (value == tree.getvalue(parent))\n     left = 15\n     msg = \"Duplicate\"\n    else\n\n     if (value < tree.getvalue(parent))\n      goleft()\n     else\n\n     goright()\n\n    endif\n  endif\n  tree.setvisited(parent, false)\n endwhile\n\nendfunction\n\n\n// Delete Function\ndelete(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n  if (tree.getvalue(parent) == 0)\n   left = 15\n   msg = \"NotFound\"\n  else\n\n\n  if (value == tree.getvalue(parent))\n   tree.setvalue(parent,0)\n    while((left < 15) && ((tree.getvalue(left)!=0)||(tree.getvalue(right) !=0)))\n     if (tree.getvalue(left) !=0)\n      tree.setvalue(parent, tree.getvalue(left))\n      tree.setvalue(left,0)\n      goleft()\n     else\n      tree.setvalue(parent, tree.getvalue(right))\n      tree.setvalue(right, 0)\n      goright()\n     endif\n    tree.setvisited(parent, false)\n    endwhile\n    left = 15\n  else\n\n\n  if (value < tree.getvalue(parent))\n   goleft()\n  else\n\n  if (value > tree.getvalue(parent))\n   goright()\n endif\n endif\n endif\n endif\n\n endwhile\n\nendfunction\n\n\n\n// Search Function\nsearch(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n   if (tree.getvalue(parent) == 0)\n    left = 15\n    msg = \"NotFound\"\n   else\n\n    if (value == tree.getvalue(parent))\n     left = 15\n     msg = \"Found\"\n    else\n\n     if (value < tree.getvalue(parent))\n      goleft()\n     else\n\n     goright()\n\n    endif\n  endif\n  tree.setvisited(parent, false)\n endwhile\n\nendfunction\n\n\n\n// Main Program\nstart\n treeinit()\n\n // You may place\n // deletions here\n delete(5)\n delete(2)\nend\n";
  }
/***
 * This is the implementation for the search function in the Binary Search Tree algorithm.
 * @author Don Pham, Jose Sanchez, Leon Harper
 * **/
public static String getTreeSearch()
{
     return "//BINARY TREE SEARCH\nbinarytree tree\ninteger parent\ninteger left\ninteger right\ninteger value\nstring msg \n\n\n\n\n// Draw Tree\ntreeinit()\n parent = 10\n left = 1\n msg = \"Drawing\"\n\n // Draw Nodes\n while(parent < 300)\n  right = 0\n  while(right<left)\n   tree.addnode(0,(450/(left+1))*(right+1),parent)\n   right = right + 1\n  endwhile\n  parent = parent + 90\n  left = left * 2\n endwhile\n\n // Draw Links\n parent = 100\n left = 1\n\n while(parent < 300)\n  right = 0\n  while(right < left)\n   tree.addlink(right, ((right)*2)+1)\n   tree.addlink(right, ((right)*2)+2)\n   right = right + 1\n endwhile\n  parent = parent+90\n  left = (left*2)+1\n endwhile\n  parent = 0\n  left = 0\n  right = 0\n\n  msg = \"\"\n\n//Preliminary Tree Insertion\n tree.setvalue(0,3)\n tree.setvalue(1,2)\n tree.setvalue(2,5)\n tree.setvalue(3,1)\n tree.setvalue(5,4)\n tree.setvalue(6,6)\nendfunction\n\n\n\n\n//goleft and goright functions\n\ngoleft()\n tree.setvisited(parent, false)\n parent = (parent *2)+1\n right = (left *2)+2\n left = (left *2)+1\nendfunction\n\ngoright()\n tree.setvisited(parent, false)\n parent = (parent *2)+2\n left = (right *2) +1\n right = (right *2) +2\nendfunction\n\n\n// Insert Function\ninsert(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n   if (tree.getvalue(parent) == 0)\n    tree.setvalue(parent,value)\n    left = 15\n    msg = \"Inserted\"\n   else\n\n    if (value == tree.getvalue(parent))\n     left = 15\n     msg = \"Duplicate\"\n    else\n\n     if (value < tree.getvalue(parent))\n      goleft()\n     else\n\n     goright()\n\n    endif\n  endif\n  tree.setvisited(parent, false)\n endwhile\n\nendfunction\n\n\n// Delete Function\ndelete(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n  if (tree.getvalue(parent) == 0)\n   left = 15\n   msg = \"NotFound\"\n  else\n\n\n  if (value == tree.getvalue(parent))\n   tree.setvalue(parent,0)\n    while((left < 15) && ((tree.getvalue(left)!=0)||(tree.getvalue(right) !=0)))\n     if (tree.getvalue(left) !=0)\n      tree.setvalue(parent, tree.getvalue(left))\n      tree.setvalue(left,0)\n      goleft()\n     else\n      tree.setvalue(parent, tree.getvalue(right))\n      tree.setvalue(right, 0)\n      goright()\n     endif\n    tree.setvisited(parent, false)\n    endwhile\n    left = 15\n  else\n\n\n  if (value < tree.getvalue(parent))\n   goleft()\n  else\n\n  if (value > tree.getvalue(parent))\n   goright()\n endif\n endif\n endif\n endif\n\n endwhile\n\nendfunction\n\n\n\n// Search Function\nsearch(value)\n\n parent = 0\n left = 1\n right = 2\n\n while((left < 15) && (right < 15))\n  tree.setvisited(parent, true)\n  if (value == 0)\n   left = 15\n   msg = \"Invalid\"\n  else\n\n   if (tree.getvalue(parent) == 0)\n    left = 15\n    msg = \"NotFound\"\n   else\n\n    if (value == tree.getvalue(parent))\n     left = 15\n     msg = \"Found\"\n    else\n\n     if (value < tree.getvalue(parent))\n      goleft()\n     else\n\n     goright()\n\n    endif\n  endif\n  tree.setvisited(parent, false)\n endwhile\n\nendfunction\n\n\n\n// Main Program\nstart\n treeinit()\n\n // You may place\n // searches here\n search(6)\n search(1)\nend\n";
}
}
