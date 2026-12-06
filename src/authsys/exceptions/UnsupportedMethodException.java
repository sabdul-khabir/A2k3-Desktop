package authsys.exceptions;

/* UnsupportedMethodException.java
 * Created on February 11, 2002, 12:18 PM
 */

/**
 * Thrown when an unsupported method is encountered.
 * @author Blake Stearman
 * @version 1.0
 */
public class UnsupportedMethodException extends java.lang.Exception {

    /**
     * Creates new <code>UnsupportedMethodException</code> without detail message.
     */
    public UnsupportedMethodException()
    {
    }

    /**
     * Constructs an <code>UnsupportedMethodException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public UnsupportedMethodException(String msg)
    {
        super(msg);
    }
    
}



