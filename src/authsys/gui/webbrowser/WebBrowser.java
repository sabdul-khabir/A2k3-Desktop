package authsys.gui.webbrowser;

import java.awt.*;
import java.awt.event.*;
import java.net.*;

import javax.swing.*;
import javax.swing.event.*;

/**
 * The web browser can be used to display
 * web pages. For the authoring system it
 * is used to display documentation pages
 * @author Kyle Rotte
 */
public class WebBrowser extends JFrame {
  /**
   * contains foward, back, and address box
   */  
  private WebToolBar toolBar;
  /**
   * where the content of the web pages are displayed
   */  
  private WebBrowserPane browserPane;
  
  /**
   * Initializes all the paramters of the web browser
   * @param defaultPage The page that is viewed by default.
   */  
  public WebBrowser(URL defaultPage)
  {
    super( "Authoring Documentation Browser" );
    
    browserPane = new WebBrowserPane();
    toolBar = new WebToolBar( browserPane );

    toolBar.setDefaultHyperlink(defaultPage);
   
    Container contentPane = getContentPane();
    contentPane.add( toolBar, BorderLayout.NORTH );
    contentPane.add( new JScrollPane( browserPane ), BorderLayout.CENTER );
  }
  
  /**
   * A main to run the web browser seperately from the rest of the system.
   * @param args Arguments passed into the system
   */  
  public static void main( String args[] )
  {
    try
    {
      URL hyper = new URL("http://web.csusb.edu/public/csci/krotte/authoring/docs/au_links.html");
      WebBrowser browser = new WebBrowser(hyper);
      browser.setDefaultCloseOperation( EXIT_ON_CLOSE );
      browser.setSize( 800, 600 );
      browser.setVisible( true );
    }
    catch(MalformedURLException e)
    {
    }

  }
}

