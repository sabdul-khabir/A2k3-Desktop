package authsys.exceptions;

/**
 * Thrown when a pointer is expected but is not received.
 * @author Blake Stearman
 * @version 1.0
 */
public class NotAPointerException extends Exception
{
  
  /**
   * Creates new <code>NotAPointerException</code> without detail message.
   * @param e is the execption message
   */
  public NotAPointerException(Exception e)
  {
    super(e.getMessage());
  }
  
  /**
   * Constructs an <code>NotAPointerException</code> with the specified detail message.
   * @param msg the detail message.
   */
  public NotAPointerException(String msg)
  {
    super(msg);
  }
  
}



