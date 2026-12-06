package authsys.gui.webbrowser;

import java.awt.*;
import java.awt.event.*;
import java.net.*;

import javax.swing.*;
import javax.swing.event.*;

/**
 * Contains the foward button, back button, and address bar
 * used to navigate through web pages.
 */
public class WebToolBar extends JToolBar
  implements HyperlinkListener {

  private WebBrowserPane webBrowserPane;
  /**
   * When clicked it sends browser pane to previous page.
   */  
  private JButton backButton;
  /**
   * When clicked it sends browser pane to next page.
   */  
  private JButton forwardButton;
  /**
   * A text box that contains the name of the link.
   */  
  private JTextField urlTextField;
  
  /**
   * Constructs the web tool bar
   * @param browser the browser to interact with
   */  
  public WebToolBar( WebBrowserPane browser)
  {
    super( "Authoring Documentation Navigator" );
    
    webBrowserPane = browser;
    webBrowserPane.addHyperlinkListener( this );
    
    urlTextField = new JTextField( 25 );
    urlTextField.addActionListener(
      new ActionListener() {
        public void actionPerformed( ActionEvent event )
        {
          try 
          {
            URL url = new URL( urlTextField.getText() );
            webBrowserPane.goToURL( url );
          }
          
          catch( MalformedURLException urlException )
          {
            urlException.printStackTrace();
          }
        }
      }
    );
    
    backButton = new JButton( new ImageIcon(
      getClass().getResource( "back.gif" ) ) );
    
    backButton.addActionListener(
      new ActionListener() {
        
        public void actionPerformed( ActionEvent event )
        {
          URL url = webBrowserPane.back();
          
          urlTextField.setText( url.toString() );
        }
      }
     );
     
     forwardButton = new JButton( new ImageIcon( getClass().getResource( "forward.gif" ) ) );
     
     forwardButton.addActionListener(
      new ActionListener() {
        
        public void actionPerformed( ActionEvent event )
        {
          URL url = webBrowserPane.forward();
          
          urlTextField.setText( url.toString() );
        }
      }
     );
    
     add( backButton );
     add( forwardButton );
     add( urlTextField );
  }
  
  /**
   * Used to determine if the browser needs to be updated (webpage).
   * @param event Event used to update web browser
   */  
  public void hyperlinkUpdate( HyperlinkEvent event)
  {
    if( event.getEventType() == HyperlinkEvent.EventType.ACTIVATED) 
    {
      URL url = event.getURL();
      webBrowserPane.goToURL( url );
      urlTextField.setText( url.toString() );
    }
  }
  
  /**
   * Used to set the default page when the browser opens up.
   * @param hyperLink The link to default to.
   *
   */  
  public void setDefaultHyperlink( URL hyperLink ) {
    webBrowserPane.goToURL( hyperLink );
    urlTextField.setText( hyperLink.toString() );
  }
}
        
