/**
*   Please feel free to use any fragment of the code in this file that you need
*   in your own work. As far as I am concerned, it's in the public domain. No
*   permission is necessary or required. Credit is always appreciated if you
*   use a large chunk or base a significant product on one of my examples,
*   but that's not required either.
*
*   This code is distributed in the hope that it will be useful,
*   but WITHOUT ANY WARRANTY; without even the implied warranty of
*   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
*
*      --- Joseph A. Huwaldt
**/
package jahuwaldt.swing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
*  A dialog that serves as a generic application "About..." dialog.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: October 28, 2001
*  @version January 24, 2004
**/
public class AboutBox extends JFrame implements ActionListener {
    protected JButton okButton;
    protected JLabel aboutText;
	
	/**
	*  Construct a basic AboutBox that displays the application name, version,
	*  modification date, and author's name.
	*
	*  @param  appName    The name of the application.
	*  @param  appVersion The version string for this application.
	*  @param  modDate    The modification date.
	*  @param  cwYear     The copywrite year.
	*  @param  author     The author of this application
	**/
    public AboutBox(String appName, String appVersion, String modDate, String cwYear, String author) {
		super("About " + appName);
		initialize(appName, appVersion, modDate, cwYear, author, null);
	}
	
	/**
	*  Construct a basic AboutBox that displays the application name, version,
	*  modification date, and author's name.
	*
	*  @param  appName    The name of the application.
	*  @param  appVersion The version string for this application.
	*  @param  modDate    The modification date.
	*  @param  cwYear     The copywrite year.
	*  @param  author     The author of this application
	*  @param  other      Any other text to add to the dialog (pass null to ignore this option).  HTML formatting
	*                     in this text is honored.
	**/
    public AboutBox(String appName, String appVersion, String modDate, String cwYear, String author, String other) {
		super("About " + appName);
		initialize(appName, appVersion, modDate, cwYear, author, other);
    }
	
	private void initialize(String appName, String appVersion, String modDate, String cwYear, String author, String other) {
	
        this.getContentPane().setLayout(new BorderLayout(15, 15));
        this.setFont(new Font ("SansSerif", Font.BOLD, 14));

		String message = "<HTML><BODY><H1 ALIGN=CENTER>" + appName + "</H1>"
							+ "<H2 ALIGN=CENTER>Version " + appVersion + "</H2><H3 ALIGN=CENTER>" + modDate + "</H2>"
							+ "<H3 ALIGN=CENTER>by</H3><H3 ALIGN=CENTER>" + author + "</H3>"
							+ "<P ALIGN=CENTER>&copy;" + cwYear + " by " + author + "<BR>All Rights Reserved</P>";
		if (other != null)  message += other;
		message += "<P>&nbsp;</P></BODY></HTML>";
							
        aboutText = new JLabel ( message );
        JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        textPanel.add(aboutText);
        this.getContentPane().add (textPanel, BorderLayout.NORTH);
		
        okButton = new JButton("OK");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.add (okButton);
        okButton.addActionListener(this);
		this.getRootPane().setDefaultButton(okButton);
        this.getContentPane().add(buttonPanel, BorderLayout.SOUTH);
        this.pack();
		
	}
	
    public void actionPerformed(ActionEvent newEvent) {
        setVisible(false);
    }	
	
}
