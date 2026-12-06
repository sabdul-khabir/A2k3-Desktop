package authsys.exceptions;

/**
 * Thrown when an unhandled type is encountered.
 * @author Blake Stearman
 * @version 1.0
 */
public class UnhandledTypeException extends Exception
{
  
  /**
   * Creates new <code>UnhandledTypeException</code> without detail message.
   * @param e is the execption message
   */
  public UnhandledTypeException(Exception e)
  {
    super(e.getMessage());
  }
  
  /**
   * Constructs an <code>UnhandledTypeException</code> with the specified detail message.
   * @param msg the detail message.
   */
  public UnhandledTypeException(String msg)
  {
    super(msg);
  }
  
}



