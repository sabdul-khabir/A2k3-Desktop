package authsys.exceptions;

/* UnsupportedOperatorException.java
 * Created on February 11, 2002, 12:20 PM
 */

/**
 * Thrown when an unsupported operator is encountered.
 * @author Blake Stearman
 * @version 1.0
 */
public class UnsupportedOperatorException extends java.lang.Exception {

    /**
     * Creates new <code>UnsupportedOperatorException</code> without detail message.
     */
    public UnsupportedOperatorException()
    {
    }

    /**
     * Constructs an <code>UnsupportedOperatorException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public UnsupportedOperatorException(String msg)
    {
        super(msg);
    }
    
}




