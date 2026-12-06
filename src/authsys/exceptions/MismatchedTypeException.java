package authsys.exceptions;

/**
 * A <code>MismatchedTypeException</code> is thrown when two types do not
 * match in an operation.
 * @author Blake Stearman
 * @version 1.0
 */
public class MismatchedTypeException extends Exception
{
  
  /**
   * Creates new <code>MismatchedTypeException</code> without detail message.
   * @param e is the execption message
   */
  public MismatchedTypeException(Exception e)
  {
    super(e.getMessage());
  }
  
  /**
   * Constructs an <code>MismatchedTypeException</code> with the specified detail message.
   * @param msg the detail message.
   */
  public MismatchedTypeException(String msg)
  {
    super(msg);
  }
  
}


