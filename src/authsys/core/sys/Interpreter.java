package authsys.core.sys;
import authsys.core.types.Type;
import authsys.core.interfaces.iOperator;
import authsys.core.interfaces.iProperty;
import authsys.core.types.SimpleType;
import authsys.core.types.Pointer;
/*
 * Interpreter.java
 *
 * Created on February 16, 2002, 8:15 PM
 */
/**
 *
 * @author Tom Gigler
 * @version 1
 */
public class Interpreter
{
  /**
   * Creates a new Interpreter creates new program control data structures
   * @param inTA is the JTextArea that the interpreter gets its input String from
   * @param alSys is used to get access to TypeHandlers and Memory
   * @param outTA is not used
   */
  public Interpreter(javax.swing.JTextArea inTA, authsys.core.sys.ALSystem alSys, javax.swing.JTextArea outTA, javax.swing.JCheckBox step)
  {
    _alSys = alSys;
    stepMode = step;
    executingIfs = new java.util.Stack();
    executingIfsStackStack = new java.util.Stack();
    functionMap = new java.util.Hashtable();
    returnStack = new java.util.Stack();
    whileReturnStack = new java.util.Stack();
    whileReturnStackStack = new java.util.Stack();
    endFound = false;
    inputTextArea = inTA;
    lexer = new Lexer();
  }


  /**
   * Does initializes lexer with next line of code.  If the line is blank or a comment calls itself.
   * @throws Exception at if the end of the code has been reached
   */
  private void nextLine() throws Exception
  {
    if(!(currentLine < lines.length))
      throw new Exception("Unexpected end of code");
    lexer.init(lines[++currentLine]);
    token = lexer.getToken();
    if(token.equals("") || token.equals("//") || token.equals("beginfunction"))
      nextLine();
  }

  /**
   * Does verifies that the next token is equal to m
   * @param m is token to match
   * @throws Exception at if token is not equal to m
   */
  private void match(String m) throws Exception
  {
    if(!token.equals(m))
      throw new Exception("Expecting \"" + m + "\" found \"" + token + "\"");
    token = lexer.getToken();
  }

  /**
   * Does called to begin execution of the algorithm
   * @param s is boolean indicating stepmode
   * @throws Exception at step call
   * @return true if the program has completed its execution else false
   */
  public boolean start() throws Exception
  {
    // next line to execute is line 0
    currentLine = -1;

    // lexer creates an array of Strings each one line of user code
    lines = lexer.getLines(inputTextArea.getText());

    // global variables
    declaration();

    // draw globals
    _alSys.getTypeHandlers().draw();

    // function definitions
    functionDefinition();

    // start
    match("start");
    match("");

    // begin "main" scope
    _alSys.getTypeHandlers().beginScope(new String[0], new Type[0]);

    // local variables in start
    declaration();

    // draw locals
    _alSys.getTypeHandlers().draw();

    // if in step mode, return control to the caller
    if(stepMode.isSelected()) return false;

    // else do step
    return step();
  }


  /**
   * Does executes the next line of user code
   * @param s is indicates step mode
   * @throws Exception throws at statement(), nextLine(), and step(boolean)
   * @return a true if algorithm has completed execution, false if step mode
   */
  public boolean step() throws Exception
  {

    // execute next statement
    statement();

    // find the next executable line of user code
    if(!endFound)
      nextLine();


    _alSys.getTypeHandlers().draw();

    // if execution is complete return true
    if(endFound) return true;

    // return false indicating that there is more to do
    if(stepMode.isSelected()) return false;

    // if not in step mode, not interrupted and not done, do another step
    return step();
  }

  /**
   * Does declares variables in the current scope
   * @throws Exception at if name typeName is not valid
   */
  private void declaration() throws Exception
  {
    nextLine();

    // if this line is not a declaration return
    if(!Token.isID(token) || !Token.isID(lexer.peek()))
      return;

    // if token used as type name is not a valid ID throw exception
    if(!Token.isID(token))
      throw new Exception(token + " is not a valid type name");

    // hold type name
    String typeName = token;

    // consume type name
    match(token);


    if(lexer.peek().equals("[")) declareArray(typeName);
    else declareType(typeName);
    match("");

    // look for more declarations
    declaration();
    return;
  }

  /**
   * Does finds fucntion definitions
   * @throws Exception at if function name is not a valid identifier
   */
  private void functionDefinition() throws Exception
  {
    if(token.equals("start"))
      return;
    if(!Token.isID(token))
      throw new Exception(token + " is not a valid function name");

    // hold function name
    String name = token;
    match(token);

    // identiry parameters
    match("(");
    java.util.Vector v = parameterList();
    match(")");

    // identify the first line of execution as the current line and add as last parameter
    v.add(Integer.valueOf(currentLine));
    match("");

    // add this function to functionMap
    Object o = functionMap.put(name, v);
    // if this function is already in function map, throw exception
    if(o != null)
      throw new Exception(name + " has already been defined as a function");

    // find endfunction
    while(!token.equals("endfunction")) nextLine();
    nextLine();

    // find more function definitions
    functionDefinition();
  }

  /**
   * Does finds parameters and inserts them into a vector
   * @throws Exception at if parameter is not a valid ID
   * @return a the vector
   */
  private java.util.Vector parameterList() throws Exception
  {
    java.util.Vector parameterVector = new java.util.Vector();

    // if token is ")" there are no parameters
    if(token.equals(")"))
      return parameterVector;

    // addressOf will hold "&" if next parameter is by ref other wise it will be empty
    String addressOf = "";

    // find parameters while they are followed by ","
    do
    {
      // if token is "&" set addressOf to "&" else set addressOf to ""
      if(token.equals("&"))
      {
        addressOf = "&";
        match("&");
      }
      else
        addressOf = "";

      // if parameter name is not a valid ID throw new exception
      if(!Token.isID(token))
        throw new Exception("Expecting ID found " + token);

      // appent addressOf operator to beginning of parameter name
      addressOf += token;

      // consume parameter name
      match(token);

      // add parameter name with addressOf to parameterVector
      parameterVector.add(addressOf);


      if(token.equals(","))
      {
        // hold ","
        addressOf = token;
        // consume ","
        match(token);
      }
      // do while "," is found
    }while(addressOf.equals(","));


    return parameterVector;
  }

  /**
   * Does gets the next token from the current line
   * @throws Exception at lexer.getToken()
   */
  private void nextToken() throws Exception
  {
    token = lexer.getToken();
  }

  /**
   * Does declares a type (any type other than an array)
   * @param typeName is the string typeName found by declaration()
   * @throws Exception at if name is not a valid ID or type can not be declared
   */
  private void declareType(String typeName) throws Exception
  {
    if(!Token.isID(token))
      throw new Exception(token + " is not a valid identifier");

    // create instance of a typeName called token
    Type t = _alSys.getTypeHandlers().createInstance(typeName, token);

    if(t == null)
      throw new Exception("unable to declare " + typeName + " " + token);

    // consume token
    match(token);

    // inline assignment
    if(token.equals("="))
    {
      match("=");
      Type rightHandSide = expression();
      match("");

      // see if t support iOperator, if so assign
      iOperator iOp = getIOp(t);
      iOp.assign(rightHandSide);
    }
  }

  /**
   * Does declares an arry
   * @param typeName is a name of type found by declaration
   * @throws Exception at bound is not integer or unable to declare array
   */
  private void declareArray(String typeName) throws Exception
  {
    // hold name of array
    String name = token;
    match(token);

    // create vector to hold array bounds
    java.util.Vector s = new java.util.Vector();
    while(token.equals("["))
    {
      match("[");
      Type t = expression();
      SimpleType simpt = getSimpleType(t);
      String bound = simpt.getValue();

      // make sure array bound evaluates to int
      try
      {
        s.add(Integer.valueOf(bound));
      }catch(NumberFormatException e)
      {throw new Exception("array bound must evaluate to int");}

      match("]");
    }

    // create int array to hold arary bounds
    int dimensions[] = new int[s.size()];

    // copy array bounds to int array
    for(int i = 0 ; i < s.size() ; ++i)
      dimensions[i] = ((Integer)s.get(i)).intValue();

    // create instance
    Type t = _alSys.getTypeHandlers().createInstance(typeName + "[]", name, dimensions);
    if(t == null)
      throw new Exception("unable to declare " + typeName + " array " + token);

    match("");
  }

  /**
   * Does executes a statement of user code
   * @throws Exception at if "&" is beginning of statement
   */
  private void statement() throws Exception
  {
    if(token.equals("&"))
      throw new Exception("Address of operator may only appear in the rhs of an expression");
    if(token.equals("while")) startWhile();
    else if(token.equals("endwhile")) endWhile();
    else if(token.equals("if")) startIf();
    else if(token.equals("endif")) endIf();
    else if(token.equals("else")) elseStatement();
    else if(token.equals("end")) end();
   // else if(token.equals("beginfunction")) beginfunction();
    else if(token.equals("return") || token.equals("endfunction")) returnStatement();
    else if(token.equals("pause")) pauseStatement();
    else if(token.equals("break")) breakStatement();
    else if(Token.isID(token) && lexer.peek().equals("(")) functionCall();
    else assign();
  }

  /**
   * Does executes end statement
   * @throws Exception at match(String)
   */
  private void end() throws Exception
  {
    match("end");
    endFound = true;
    match("");
  }


  /**
   * Does executes end statement
   * @throws Exception at match(String)
   */
 // private void beginfunction() throws Exception
  //{
	//match("beginfunction");
	//String name = token;
    //match(token);
    //match("");
 // }



  /**
   * Does executes pause statement, sets stepMode to true
   * @throws Exception at match(String)
   */
  private void pauseStatement() throws Exception
  {
    match("pause");
    stepMode.setSelected(true);
    match("");
  }


  /**
   * Does executes break statement
   * @throws Exception at if not currently inside a loop
   */
  private void breakStatement() throws Exception
  {
    match("break");
    if(whileReturnStack.empty())
      throw new Exception("break statement only allowed inside a while loop");

    // must find one endwhile before execution continues
    int endWhilesToFind = 1;

    while(endWhilesToFind > 0)
    {
      nextLine();

      // need to find one more endwhile for each while we pass
      if(token.equals("while"))
        ++endWhilesToFind;
      if(token.equals("endwhile"))
        --endWhilesToFind;
    }
    match("endwhile");
    match("");

    whileReturnStack.pop();
  }



  /**
   * Does executes a funciton call
   * @throws Exception at if function name is not found in function map
   */
  private void functionCall() throws Exception
  {
    // hold function name
    String name = token;
    match(token);

    // lookup function by name
    java.util.Vector functionVector = (java.util.Vector)functionMap.get(name);
    if(functionVector == null)
      throw new Exception(name + " has not been defined as a function");

    // push the current line to the return stack
    returnStack.push(Integer.valueOf(currentLine));

    // get the first line of the function from the last element of the function vector
    currentLine = ((Integer)functionVector.get(functionVector.size() - 1)).intValue();

    // create String array to hold parameter names
    String[] nameArray = new String[functionVector.size() - 1];
    for(int i = 0 ; i < functionVector.size() - 1 ; ++i)
      nameArray[i] = (String)functionVector.get(i);

    // find passed arguments evaluted to types
    match("(");
    java.util.Vector args = argumentList(nameArray);
    match(")");
    match("");

    // if parameter name begins with "&" remove "&"
    for(int i = 0 ; i < functionVector.size() - 1 ; ++i)
      if(nameArray[i].charAt(0) == '&')
        nameArray[i] = nameArray[i].substring(1);


    // create Type array to hold evalutate arguments
    Type[] argArray = new Type[args.size()];
    for(int i = 0 ; i < args.size() ; ++i)
      argArray[i] = (Type)args.get(i);

    // begin function scope and pass in parameter names and values
    _alSys.getTypeHandlers().beginScope(nameArray, argArray);  // local scope

    // save the old while return stack
    whileReturnStackStack.push(whileReturnStack);
    //create a new while return stack
    whileReturnStack = new java.util.Stack();
    // save the old executing ifs stack
    executingIfsStackStack.push(executingIfs);
    // create a new executing ifs stack
    executingIfs = new java.util.Stack();

    // do local declarations
    declaration();
    --currentLine;
  }

  /**
   * Does executes return from a function
   * @throws Exception at return stack empty
   */
  private void returnStatement() throws Exception
  {
    // hold name (called when return or endfunction is found)
    String name = token;
    match(token);
    if(returnStack.empty() || executingIfsStackStack.empty() || whileReturnStackStack.empty())
      throw new Exception(name + " found outside of function");

    // reset whilereturnstack and executingifsStack
    whileReturnStack = (java.util.Stack)whileReturnStackStack.pop();
    executingIfs = (java.util.Stack)executingIfsStackStack.pop();

    match("");
    // get return address from returnStack
    currentLine = ((Integer)returnStack.pop()).intValue();

    // pop scope
    _alSys.getTypeHandlers().endScope();
  }

  /**
   * Does evaluates arguments and puts them into a vector
   * @param String array of parameter names or null if method arguments
   * @throws Exception at match(String)
   * @return a vector of Types which are evaluated arguments
   */
  private java.util.Vector argumentList(String names[]) throws Exception
  {
    java.util.Vector s = new java.util.Vector();
    if(token.equals(")"))
      return s;

    // index into names[]
    int index = 0;

    // evaluate first expression
    Type t = expression();

    // check to see if this argument is passed by value
    if(names != null)
    {
      if(names.length <= index)
        throw new Exception("unable to match correct number of arguments");
      if(names[index].charAt(0) != '&')
        t = t.createTempCopy();
    }
    s.add(t);

    // evaluate the rest of the arguments
    while(token.equals(","))
    {
      ++index;
      match(",");
      t = expression();

      // check to see if this argument is passed by value
      if(names != null)
      {
        if(names.length <= index)
          throw new Exception("unable to match correct number of arguments");
        if(names[index].charAt(0) != '&')
          t = t.createTempCopy();
      }
      s.add(t);
    }


    // check to make sure we have found an expression for each parameter name
    if(names != null && index < names.length -1)
      throw new Exception("unable to match correct number of arguments");

    // return the vector of arguments
    return s;
  }

  /**
   * Does executes while expression
   * @throws Exception at unable to find matching endwhile
   */
  private void startWhile() throws Exception
  {
    match("while");
    match("(");
    Type t = expression();
    match(")");
    match("");

    // cast result of expression to SimpleType to evaluate to true or false
    SimpleType simt = getSimpleType(t);

    // if test is true, push return address
    if(simt.bool())
      whileReturnStack.push(Integer.valueOf(currentLine - 1));

    // else find matching endwhile
    else
    {
      int endWhilesToMatch = 1;
      while(endWhilesToMatch != 0)
      {
        if(token.equals("while"))
          ++endWhilesToMatch;
        else if(token.equals("endwhile"))
          --endWhilesToMatch;
        else if(token.equals("endfunction"))
          throw new Exception("Unable to find matching endwhile in function");
        if(endWhilesToMatch != 0) nextLine();
      }
      match("endwhile");
      match("");
    }

  }

  /**
   * Does executes endwhile
   * @throws Exception at if whileReturnStack is empty
   */
  private void endWhile() throws Exception
  {
    match("endwhile");
    match("");

    if(whileReturnStack.empty())
      throw new Exception("Found unexpected endwhile");

    currentLine = ((Integer)whileReturnStack.pop()).intValue();
  }

  /**
   * Does executes if statement
   * @throws Exception at match(String)
   */
  private void startIf() throws Exception
  {
    match("if");
    match("(");
    Type t = expression();
    match(")");
    match("");

    // cast result of test to SimpleType
    SimpleType simt = getSimpleType(t);

    // if test evaluates to true, push an "if" onto executing ifs stack
    if(simt.bool())
      executingIfs.push("if");
    else
      findEndIf();
  }

  /**
   * Does finds a matching endif for an if statement
   * @throws Exception at endfunction found
   */
  private void findEndIf() throws Exception
  {
    nextLine();

    // find matching endif
    int endIfsToFind = 1;
    while(endIfsToFind > 0)
    {
      if(token.equals("if"))
        ++endIfsToFind;
      if(token.equals("endif"))
        --endIfsToFind;

      // if else is found and it is the matching else to the if
      if(token.equals("else") && endIfsToFind == 1)
        --endIfsToFind;
      if(token.equals("endfunction"))
        throw new Exception("Unable to find matching endif in function");
      if(endIfsToFind > 0)
        nextLine();
    }

    // if else was found push an else to executing ifs stack
    if(token.equals("else"))
    {
      executingIfs.push("else");
      match("else");
    }

    else
      match("endif");
    match("");
  }

  /**
   * Does executes and else statement
   * @throws Exception at incorrectly matched if or else
   */
  private void elseStatement() throws Exception
  {
    match("else");
    match("");

    if(executingIfs.empty())
      throw new Exception("Found unexpected else statement");
    if(((String)executingIfs.pop()).equals("else"))
      throw new Exception("Incorrectly matched if else statement");

    // find matching endif
    while(!token.equals("endif"))
    {
      if(token.equals("if"))
        while(!token.equals("endif"))
          nextLine();
      nextLine();
    }

    match("endif");
    match("");
  }

  /**
   * Does executes endif statement
   * @throws Exception at executingifs stack empty
   */
  private void endIf() throws Exception
  {
    match("endif");
    match("");

    if(executingIfs.empty())
      throw new Exception("Found unexpected endif statement");
    executingIfs.pop();
  }

  /**
   * Does executes generic statement (assignment, method)
   * @throws Exception at match(String)
   */
  private void assign() throws Exception
  {
    // must begin with a variable
    Type t = factor();

    // might not include an assignment
    if(!token.equals("="))
    {
      match("");
      return;
    }

    if(t.isTemporary())
      throw new Exception("left hand side of assignment is not does not evaluate to a variable");

    // do assignment
    match("=");
    Type rightHandSide = expression();
    match("");

    iOperator iOp = getIOp(t);
    iOp.assign(rightHandSide);
  }


  /**
   * Does identifies and returns value of literal
   * @throws Exception at match(String)
   */
  private Type literal(boolean notOp, boolean unaryMinus) throws Exception
  {

    Type t = _alSys.getLiteralFactory().getType(token);
    match(token);

    // do unary minus
    if(unaryMinus)
    {
      t = t.createTempCopy();
      iOperator iOp = getIOp(t);
      iOp.negate();
      t = (Type)iOp;
    }

    // do not operator
    if(notOp)
    {
      // cast both operands to simpleType
      SimpleType simt = getSimpleType(t);

      // do AND operation
      boolean result = simt.bool();
      String r;
      if(!result) r = "true";
      else r = "false";

      // create a Type with the value of result
      t = _alSys.getLiteralFactory().getType(r);
    }

    return t;
  }



  /**
   * Does evaluates a variable and gets its instance as a Type
   * @throws Exception at variable name is not valid ID
   * @return a type this variable evaluated to after any methods were called
   */
  private Type factor() throws Exception
  {
    Type t = null;
    String name = "";

    // check for not operator
    boolean notOp = false;
    if(token.equals("!"))
    {
      match("!");
      notOp = true;
    }

    // check for unary minus
    boolean unaryMinus = false;
    if(token.equals("-"))
    {
      match("-");
      unaryMinus = true;
    }




    // if token is a literal create new Type from literalFactory
    if(Token.isString(token) || Token.isFloat(token) || Token.isInt(token) || Token.isBool(token))
      return literal(notOp, unaryMinus);


    boolean addressOf = false;
    int dereferences = 0;

    if(token.equals("&"))
    {
      match("&");
      addressOf = true;
    }

    // count number of times this variable is dereferenced
    else
    {
      while(token.equals("*"))
      {
        match("*");
        ++dereferences;
      }
    }
    if(token.equals("("))
    {
      match("(");
      t = expression();
      match(")");
    }
    else
    {
      // make sure token is a valid ID
      if(!Token.isID(token))
        throw new Exception("\"" + token + "\"" + " is not a valid identifier");

      // hold variable name
      name = token;
      match(token);

    }
    // make vector to hold indexes
    java.util.Vector s = new java.util.Vector();
    int dimensions[] = new int[0];
    if(token.equals("["))
    {
      while(token.equals("["))
      {
        match("[");
        Type index = expression();
        match("]");
        s.add(Integer.valueOf(index.getValue()));
      }

      // convert vector to int array
      dimensions = new int[s.size()];
      for(int i = 0 ; i < s.size() ; ++i)
        dimensions[i] = ((Integer)s.get(i)).intValue();
    }

    // get instance of name
    if(t == null)
      t = _alSys.getTypeHandlers().getInstance(name, dimensions);

    else if(!t.isTemporary())
    {

      // if we fail, try to look up by address
      int address = Integer.parseInt(t.getAddress().getValue());
      t = _alSys.getTypeHandlers().getInstance(address, dimensions);
    }

    if(t == null)
      throw new Exception(name + " has not been declared");

    // dereference t
    while(dereferences > 0)
    {
      Pointer p = (Pointer)t;
      t = p.valueOf();
      --dereferences;
    }

    // get property called on t
    if(token.equals("."))
      t = getProperty(t);

    // if addressOf operator was used get address of t
    if(addressOf)
      t = t.getAddress();


    // do unary minus
    if(unaryMinus)
    {
      t = t.createTempCopy();
      iOperator iOp = getIOp(t);
      iOp.negate();
      t = (Type)iOp;
    }

    // do not operator
    if(notOp)
    {
      // cast both operands to simpleType
      SimpleType simt = getSimpleType(t);

      // do AND operation
      boolean result = simt.bool();
      String r;
      if(!result) r = "true";
      else r = "false";

      // create a Type with the value of result
      t = _alSys.getLiteralFactory().getType(r);
    }

    return t;
  }

  /**
   * Does gets the property called on variable
   * @throws Exception at property is not a valid ID
   * @return a result value as a type
   */
  private Type getProperty(Type t) throws Exception
  {
    match(".");
    if(!Token.isID(token))
      throw new Exception("Expecting ID found \"" + token + "\"");

    // hold member name
    String member = token;
    match(token);

    // Vector to hold arguments
    java.util.Vector args = new java.util.Vector();
    if(token.equals("("))
    {
      match("(");
      if(!token.equals(")"))
        args = argumentList(null);
      match(")");
    }

    // convert argument Vector to Type array
    Type[] listArgs = new Type[args.size()];
    for(int i = 0 ; i < args.size() ; ++i)
      listArgs[i] = (Type)args.get(i);

    // call property on t
    iProperty iProp = getIProperty(t);
    t = iProp.getProperty(iProp.getID(member), listArgs);

    return t;
  }

  /**
   * Does casts t to an iOperator
   * @param t is a Type
   * @throws Exception at t does not support operators
   * @return a iOperator cast of t
   */
  private iOperator getIOp(Type t) throws Exception
  {
    iOperator iOp;
    try
    {
      iOp = (iOperator)t;
    }
    catch (ClassCastException e)
    {
      throw new Exception(t.getType() + " does not support operators");
    }
    return iOp;
  }

  /**
   * Does casts t to an iProperty
   * @param t is a Type
   * @throws Exception at t does not support properties
   * @return a iProperty cast of t
   */
  private iProperty getIProperty(Type t) throws Exception
  {
    iProperty iProp;
    try
    {
      iProp = (iProperty)t;
    }
    catch (ClassCastException e)
    {
      throw new Exception(t.getType() + " does not support properties");
    }
    return iProp;
  }



  /**
   * Does casts t to a simple type
   * @param t is a Type
   * @throws Exception at t does not support simpleType
   * @return a SimpleType cast of t
   */
  private SimpleType getSimpleType(Type t) throws Exception
  {
    SimpleType simType;
    try
    {
      simType = (SimpleType)t;
    }
    catch (ClassCastException e)
    {
      throw new Exception(t.getType() + " may not be used in an expression");
    }
    return simType;
  }

  /**
   * Does evalutes an expression
   * @throws Exception at match(String)
   * @return a Type as the result of expression
   */
  private Type expression() throws Exception
  {
    // first evaluate and expression
    Type t = andExpression();

    // if "||" is found find the value of the rightHand side
    if((token.equals("||")))
    {
      match("||");
      Type t2 = expression();

      // cast both operands to simpletypes
      SimpleType simt = getSimpleType(t);
      SimpleType simt2 = getSimpleType(t2);

      // compute OR operation
      boolean result = simt.bool() || simt2.bool();

      // make a new String out of result
      String r;
      if(result) r = "true";
      else r = "false";

      // create a Type with the value of result
      t = _alSys.getLiteralFactory().getType(r);
    }
    return t;
  }

  /**
   * Does evaluates an and expression
   * @throws Exception at match(String)
   * @return a value of and expression as a Type
   */
  private Type andExpression() throws Exception
  {
    // evaluate comparison expression
    Type t = comparisonExpression();

    // if token is "&&" evaluate righthand side
    if((token.equals("&&")))
    {
      match("&&");

      Type t2 = andExpression();

      // cast both operands to simpleType
      SimpleType simt = getSimpleType(t);
      SimpleType simt2 = getSimpleType(t2);

      // do AND operation
      boolean result = simt.bool() && simt2.bool();
      String r;
      if(result) r = "true";
      else r = "false";

      // create a Type with the value of result
      t = _alSys.getLiteralFactory().getType(r);
    }
    return t;
  }

  /**
   * Does evaluates a comparison expression
   * @throws Exception at match(String)
   * @return a Type with the value of result
   */
  private Type comparisonExpression() throws Exception
  {
    // evaluate arithmeticExpression
    Type t = arithmeticExpression();

    // if token is a relational operator evaluate right hand side
    if(Token.isRelationalOperator(token))
    {
      iOperator iOp = getIOp(t);

      // hold the operator
      String op = token;
      match(token);

      // evaluate righthand side
      Type t2 = arithmeticExpression();

      // calculate the result
      boolean result;
      if(op.equals("<"))
        result = iOp.lessThan(t2);
      else if(op.equals("<="))
        result = iOp.lessThanEqualTo(t2);
      else if(op.equals(">"))
        result = iOp.greaterThan(t2);
      else if(op.equals(">="))
        result = iOp.greaterThanEqualTo(t2);
      else
        result = iOp.equals(t2);
      if(op.equals("!="))
        result = !result;

      String r;
      if(result) r = "true";
      else r = "false";

      // create new Type with the value of result
      t = _alSys.getLiteralFactory().getType(r);
    }
    return t;
  }

  /**
   * Does evaluates an arithmetic expression
   * @throws Exception at term()
   * @return a Type with the value of result
   */
  private Type arithmeticExpression() throws Exception
  {
    Type t = term();
    return restArithmeticExpression(t);
  }

  /**
   * Does evaluates the rest of an arithmetic expression
   * @param t is a Type value of lefthand side
   * @throws Exception at match(String)
   * @return a Type as value of result
   */
  private Type restArithmeticExpression(Type t) throws Exception
  {
    // if tokne is an arithmetic operator evaluate righthand side
    if(Token.isArithmeticOperator(token))
    {
      t = t.createTempCopy();
      iOperator iOp = getIOp(t);

      String op = token;
      match(token);

      // evaluate righthand side
      Type t2 = term();

      // perform operation
      if(op.equals("+"))
        iOp.add(t2);
      else
        iOp.subtract(t2);
      return restArithmeticExpression((Type)iOp);
    }
    return t;
  }

  /**
   * Does evaluates a term
   * @throws Exception at factor()
   * @return a Type with the value of result
   */
  private Type term() throws Exception
  {
    Type t = factor();
    return restTerm(t);
  }


  /**
   * Does evaluates the right hand side of a term
   * @param t is a Type value of left hand side
   * @throws Exception at match(String)
   * @return a Type value of result
   */
  private Type restTerm(Type t) throws Exception
  {
    // if token is a multiplication operator compute righthand side
    if(Token.isMultiplicationOperator(token))
    {
      t = t.createTempCopy();
      iOperator iOp = getIOp(t);

      // hold operator
      String op = token;
      match(token);

      // evaluate righthand side
      Type t2 = factor();
      if(op.equals("*"))
        iOp.multiply(t2);
      else if(op.equals("/"))
        iOp.divide(t2);
      else
        iOp.modulo(t2);
      return restTerm((Type)iOp);

    }
    return t;
  }

  /**
   * Does evaluates a factor
   * @throws Exception at match(String)
   * @return a Type with value of factor
   *
   * private Type factor() throws Exception {
   * Type t = null;
   *
   * // if token is "(" evaluate expression in parenthesis
   * else if(token.equals("(")) {
   * match("(");
   * t = expression();
   * match(")");
   * }
   *
   * // evaluate variable
   * else
   * t = variable();
   * return t;
   * }*/

  /**
   * Does returns currentLine
   * @return the currentLine
   */
  public int getCurrentLine()
  {
    return currentLine;
  }

  /**
   * does gets the number of lines
   * @return the length of lines
   */
  public int getNumberOfLines()
  {
    return lines.length;
  }


  /**
   * Is the main ALSystem object
   */
  private authsys.core.sys.ALSystem _alSys;
  /**
   * Is a stack used to hold the address to return to when an endwhile is found
   */
  private java.util.Stack whileReturnStack;
  /**
   * Is a stack used to determine if an endif or else is curently being executed
   */
  private java.util.Stack executingIfs;
  /**
   * Is a stack used to hold the state of the whileReturnStack in the event of a function call
   */
  private java.util.Stack whileReturnStackStack;
  /**
   * Is a stack used to hold the state of the executingifsStack in the event of a function call
   */
  private java.util.Stack executingIfsStackStack;
  /**
   * Is a function map used to lookup function starting addresses and parameter names
   * holds vectors of parameter names the last element in the vector is the address
   */
  private java.util.Hashtable functionMap;
  /**
   * Is a stack of line numbers to return to when return or endfunction is executed
   */
  private java.util.Stack returnStack;
  /**
   * Is a boolean indicating whether the algorithm has completed exection or not
   */
  private boolean endFound;
  /**
   * Is a JTextArea used to get the input String from
   */
  private javax.swing.JTextArea inputTextArea;
  /**
   * Is holds the current line number being executed
   */
  private int currentLine;
  /**
   * Is indicates whether to execute one line at a time or not
   */
  private javax.swing.JCheckBox stepMode;
  /**
   * Is array of lines of the program
   */
  private String[] lines;
  /**
   * Is String to hold the next token to be executed
   */
  private String token;
  /**
   * Is this interpreter's Lexer
   */
  public Lexer lexer;
}


