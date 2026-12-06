package authsys.exceptions;

/* UnknownTypeException.java
 * Created on February 11, 2002, 12:14 PM
 */

/**
 * Thrown when an unknown <code>Type</code> is encountered.
 * @author Blake Stearman
 * @version 1.0
 */
public class UnknownTypeException extends java.lang.Exception {

    /**
     * Creates new <code>UnknownTypeException</code> without detail message.
     */
    public UnknownTypeException()
    {
    }

    /**
     * Constructs an <code>UnknownTypeException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public UnknownTypeException(String msg)
    {
        super(msg);
    }
    
}



