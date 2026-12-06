package authsys.gui.webbrowser;

import java.util.*;
import java.net.*;
import java.io.*;

import javax.swing.*;

/**
 * Contructs the pane that is going to display the content of the webpages.
 */
public class WebBrowserPane extends JEditorPane {
    
  /**
   * Holds a history of all the sites that have been visited.
   */  
    private List history = new ArrayList();
    /**
     * A counter that keeps track of the number of items in history.
     */    
    private int historyIndex;
    
    /**
     *WebBrowserPane constructor
     */
    public WebBrowserPane()
    {
        setEditable( false );
    }
    
    /**
     * Display given URL and add it to history
     * @param url the url to be displayed
     */
    public void goToURL( URL url )
    {
        displayPage( url );
        history.add( url );
        historyIndex = history.size() - 1;
    }
    /**
     * Display next history URL in editorPane
     * @return the next URL in the history
     */
    public URL forward()
    {
        historyIndex++;
        
        if ( historyIndex >= history.size() )
            historyIndex = history.size() - 1;
        
        URL url = ( URL ) history.get( historyIndex );
        displayPage( url );
        
        return url;
    }
    
    /**
     * Display previous history URL in editorPane
     * @return the previous url in the history
     */
    public URL back()
    {
        historyIndex--;
        
        if ( historyIndex < 0 )
            historyIndex = 0;
        
        URL url = ( URL ) history.get( historyIndex );
        displayPage( url );
        
        return url;
    }
    
    /**
     * Display given URL in JEditorPane
     * @param pageURL The URL to be displayed
     */
    private void displayPage( URL pageURL )
    {
        try {
            setPage( pageURL );
        }
        
        catch( IOException ioException ) {
            ioException.printStackTrace();
        }
    }
}