/*
*  WingGeom  -- A Java Application that calculates wing geometry parameters.
*  Copyright (C) 1998-2009, Joseph A. Huwaldt
*
*  This program is free software; you can redistribute it and/or
*  modify it under the terms of the GNU General Public License
*  as published by the Free Software Foundation; either version 2
*  of the License, or (at your option) any later version.
*  
*  This program is distributed in the hope that it will be useful,
*  but WITHOUT ANY WARRANTY; without even the implied warranty of
*  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
*  GNU General Public License for more details.
*
*  You should have received a copy of the GNU General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/gpl.html
*/
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Container;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.io.IOException;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.ResourceBundle;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import javax.measure.unit.Unit;
import javax.measure.converter.ConversionException;
import javax.measure.unit.SI;
import javax.measure.unit.NonSI;
import javax.measure.quantity.*;

import com.Ostermiller.util.Browser;

import net.roydesign.mac.MRJAdapter;
import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.ui.StandardMacAboutFrame;

import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MacOSUtilities;
import jahuwaldt.swing.SplashScreen;
import jahuwaldt.util.BrowserHelp;
import jahuwaldt.tools.ParamTools.*;
import jahuwaldt.pmethods.winggeom.*;


/**
*  Application to calculate the parameters related to
*  trapizoidal wing geometry.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt   Date: January 10, 1998
*  @version  April 24, 2009
**/
public class WingGeom extends MDIApplication {
	private static final short	WIN_WIDTH = 640;					//	Application frame width & height.
	private static final short	WIN_HEIGHT = 650;
	
	//  A count of how many windows have been opened.
	private static int _windowCount = 0;
	
	/**
	*  The resource bundle for this application.
	*  The ResourceBundle below contains all of the strings used in this
	*  application.  ResourceBundles are useful for localizing applications.
	*  New localities can be added by adding additional properties files.
	**/
	private static final ResourceBundle _resBundle = ResourceBundle.getBundle("appStrings", java.util.Locale.getDefault());
	

	//-----------------------------------------------------------------------------------
	/**
	*  This is the "main" routine that is called when an application first
	*  starts up.
	**/
	public static void main (String args[]) {
				
		try {
			// Set the system look and feel to hide that hideous Java LAF.
			AppUtilities.setSystemLAF();
			
			//	Display splash screen at applications startup.
			URL resource = WingGeom.class.getResource(_resBundle.getString("splashScreenImg"));
			SplashScreen splash = new SplashScreen(resource, null, SplashScreen.ONE_SECOND*4);

			// Create an instance of our application.
			WingGeom application = new WingGeom(_resBundle.getString("appName"));
			
		} catch (ParamException e) {
		    e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
			System.exit(0);
		    
	    } catch (MalformedURLException e) {
		    e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramDispErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
			System.exit(0);
			
	    } catch (Throwable e) {
			e.printStackTrace();
			AppUtilities.showException(null, _resBundle.getString("unexpectedTitle"),
							_resBundle.getString("unexpectedMsg"), e);
			System.exit(0);
		}
		
	}

	/**
	*  Constructor for our standard atmosphere application.
	*
	*  @param aName The name for the application.
	**/
	public WingGeom(String aName) throws Exception {
	    super(aName);
		
		//  Create the menu bar.
		JMenuBar menuBar = createMenuBar(false);
	    
		// Add the menu bar to this application.
		//  Cause the application to stay open when the last window is closed under MacOS.
		//  When the last window is closed, a menu bar will remain for the application with no
		//  window open.  This is standard MacOS behavior and will do nothing on other platforms.
		super.setFramelessJMenuBar( menuBar );
		
		//  Create a main window frame for this application.
		AppWindow window = new AppWindow(aName);
		this.addWindow(window);
		window.setVisible(true);
		
	}
	

	/**
	*  Handle the user choosing the "New..." from the File
	*  menu.  Creates a new document window and returns a reference to it.
	**/
	public Frame handleNew( ActionEvent event ) {
		Frame window = null;
		try {
		
			// Create an empty instance of this application's window.
			window = new AppWindow(_resBundle.getString("appName"));
			this.addWindow(window);
			window.setVisible(true);

		} catch (ParamException e) {
			e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
		    
	    } catch (MalformedURLException e) {
		    e.printStackTrace();
		    JOptionPane.showMessageDialog( null, e.getMessage(), _resBundle.getString("paramDispErrorTitle"),
													JOptionPane.ERROR_MESSAGE );
			
	    } catch (Exception e) {
			e.printStackTrace();
			AppUtilities.showException(null, _resBundle.getString("unexpectedTitle"),
							_resBundle.getString("unexpectedMsg"), e);
	    }
		
		return window;
	}


	//-----------------------------------------------------------------------------------
	/**
	*  Initializes and displays the menus associated with this application.
	**/
	private JMenuBar createMenuBar(boolean windowsMenu) throws NoSuchMethodException {

		//  Create a menu bar.
		JMenuBar menuBar = new JMenuBar();
	
		// Set up the file menu.
		int row=0;
		String[][] menuStrings = new String[6][3];
		menuStrings[row][0] = _resBundle.getString("newItemText");
		menuStrings[row][1] = _resBundle.getString("newItemKey");
		menuStrings[row][2] = "handleNew";
		++row;
		menuStrings[row][0] = _resBundle.getString("openItemText");
		menuStrings[row][1] = _resBundle.getString("openItemKey");
		menuStrings[row][2] = null;
		++row;
		++row;	//	Blank line
		menuStrings[row][0] = _resBundle.getString("closeItemText");
		menuStrings[row][1] = _resBundle.getString("closeItemKey");
		menuStrings[row][2] = "handleClose";
		++row;
		menuStrings[row][0] = _resBundle.getString("saveItemText");
		menuStrings[row][1] = _resBundle.getString("saveItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("saveAsItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;

		JMenu menu = AppUtilities.buildMenu( this, _resBundle.getString("fileMenuText"), menuStrings );
		menuBar.add( menu );
		
		//  Add a Quit menu item.
		QuitJMenuItem quit = this.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				handleQuit(e);
			}
		});
		if (!quit.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(quit);
		}
			
		// Set up the edit menu.
		row=0;
		menuStrings = new String[6][3];
		menuStrings[row][0] = _resBundle.getString("undoItemText");
		menuStrings[row][1] = _resBundle.getString("undoItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("redoItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;
		++row;
		++row;	//	Blank line.
		menuStrings[row][0] = _resBundle.getString("cutItemText");
		menuStrings[row][1] = _resBundle.getString("cutItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("copyItemText");
		menuStrings[row][1] = _resBundle.getString("copyItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = _resBundle.getString("pasteItemText");
		menuStrings[row][1] = _resBundle.getString("pasteItemKey");
		menuStrings[row][2] = null;
		
		menu = AppUtilities.buildMenu( this, _resBundle.getString("editMenuText"), menuStrings );
		menuBar.add( menu );
		
		//  Create a Window's menu.
		if (windowsMenu) {
			menu = this.newWindowsMenu(_resBundle.getString("windowsMenuText"));
			menuBar.add(menu);
		}
		
		//	Create an about menu item.
		AboutJMenuItem about = createAboutMenuItem();

		//	Create a "Help" menu for non-MacOS platforms.
		if (!about.isAutomaticallyPresent()) {
			//	Create Help menu.
			menu = new JMenu(_resBundle.getString("helpMenuText"));
			menuBar.add(menu);
			
			//	Add the "About" item to the Help menu.
			menu.add(about);
		}
		
		return menuBar;
	}

	/**
	*  Create an about menu item for use in this application.
	**/
	public AboutJMenuItem createAboutMenuItem() {
	
		AboutJMenuItem about = this.getAboutJMenuItem();
		about.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				//  Load in the application's icon image.
				Icon appIcon = null;
				
				try {
					URL imgURL = this.getClass().getResource( _resBundle.getString("applicationIconURL") );
					appIcon = new ImageIcon(imgURL);
				} catch (Exception ex) {ex.printStackTrace();}
				
				if (appIcon == null)
					//  Use a generic icon since this app can't read it's custom icon.
					appIcon = UIManager.getIcon("OptionPane.informationIcon");
				
				//  Read in the about box text information.
				String credits = readAboutText(_resBundle.getString("aboutTextURLStr"));
				
				String aName = _resBundle.getString("appName");
				String aVersion = _resBundle.getString("appVersion");
				String aModDate = _resBundle.getString("appModDate");
				String copyright = _resBundle.getString("copyright");
				StandardMacAboutFrame f = new StandardMacAboutFrame(aName, aVersion + " - " + aModDate);
				f.setApplicationIcon(appIcon);
				f.setCopyright(copyright);
				f.setCredits(credits, "text/html");
				f.setHyperlinkListener(new HyperlinkListener() {
					public void hyperlinkUpdate(HyperlinkEvent e) {
						if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
							try {
								//  Display the selected URL in the default browser for this platform.
								Browser.displayURL(e.getURL().toString());
							} catch (Exception ex) {
								ex.printStackTrace();
								AppUtilities.showException(null, _resBundle.getString("unexpectedTitle"),
													_resBundle.getString("unexpectedMsg"), ex);
							}
						}
					}
				});
				f.setVisible(true);
			}
		});
		
		return about;
	}

	/**
	*  Method that handles reading in the contents of the text region of the about box from a text file.
	**/
	private String readAboutText(String urlStr) {
		String text = null;
		try {
		
			URL url = this.getClass().getResource( urlStr);
			
			InputStreamReader reader = new InputStreamReader( url.openStream() );
			StringWriter writer = new StringWriter();
			int character = reader.read();
			while (character != -1) {
				writer.write(character);
				character = reader.read();
			}
			text = writer.toString();
			
		} catch (IOException e) {
			e.printStackTrace();
			
			//  Create a standard set of credits if we didn't find the text file.
			text = "<html><body><b>Author:</b><br>Joseph A. Huwaldt<br>";
			text += "<a href=\"mailto:jbhuw@mac.com\">jbhuw@mac.com</a><br>";
			text += "<P ALIGN=CENTER><BR>" + getResourceBundle().getString("appName") + " comes with ABSOLUTELY NO WARRANTY;";
			text += "</body></html>";
		}
		
		return text;
	}


	//-----------------------------------------------------------------------------------
	/**
	*  The main window frame for this application.
	**/
	private class AppWindow extends JFrame {
	
		//  A database to hold our parameters.
		private ParamDatabase _pdb = new ParamDatabase();
		
		//  The object that generates the geometry view for this window.
		private TopViewPanel _geomView;
		
	
		/**
		*  Construct a new AtmosphereWindow instance.
		*
		*  @param aName  The name of this application.
		**/
		public AppWindow(String aName) throws Exception {
			super (aName + (++_windowCount>1?" " + String.valueOf(_windowCount):""));
		
			//  Have the window dispose of itself when it closes.
			this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
			this.setSize(WIN_WIDTH,WIN_HEIGHT);
			
			//  Create a menu bar for this window.
			JMenuBar menuBar = createMenuBar(true);
			setJMenuBar(menuBar);
		
			//	Initialize the parameters used in this program.
			initParams();

			//	Display input boxes for all the parameters in this window.
			int i = 0;
			String pLabels[] = new String[13];
			pLabels[i] = "bw";			++i;
			pLabels[i] = "ARw";			++i;
			pLabels[i] = "Sw";			++i;
			pLabels[i] = "Crw";			++i;
			pLabels[i] = "Ctw";			++i;
			pLabels[i] = "taperw";		++i;
			pLabels[i] = "SweepLEw";	++i;
			pLabels[i] = "Sweep1/4cw";	++i;
			pLabels[i] = "SweepTEw";	++i;
			pLabels[i] = "MACw";		++i;
			pLabels[i] = "EtaMACw";		++i;
			pLabels[i] = "yMACw";		++i;
			pLabels[i] = "xMACw";		++i;
			
			//	Layout the content of the frame.
			Container cp = this.getContentPane();
			cp.setLayout(new BorderLayout());
			
			// Create an info region at the top.
			cp.add(layoutInfoRgn(aName, _resBundle.getString("versionTxt") + " " + _resBundle.getString("appVersion"),
					_resBundle.getString("writtenByTxt") + "  " + _resBundle.getString("appAuthor"),
					_resBundle.getString("appModDate")), BorderLayout.NORTH);

			//	Add the input parameters to be displayed to the window.
			cp.add(layoutOrderedParams(_pdb, pLabels), BorderLayout.CENTER);

			//  Create and link the geometry generator to the appropriate parameters.
			_geomView = new TopViewPanel((AutoParam)_pdb.get("Crw"), (AutoParam)_pdb.get("Ctw"),
								(AutoParam)_pdb.get("bw"), (AutoParam)_pdb.get("SweepLEw"));
			_geomView.setPreferredSize(new Dimension(640,250));
			
			//  Add the geometry pane to the lower part of the window.
			cp.add(_geomView, BorderLayout.SOUTH);
			
			//  Size the window and then display it.
			AppUtilities.positionWindow( this, WIN_WIDTH, WIN_HEIGHT );
		}
		
		/**
		*  Sets the title for this frame to the specified string.  Also notifies the main
		*  application class so that the "Windows" menu gets updated too.
		*
		*  @param  title The title to be displayed in the frame's border.
		*                A null value is treated as an empty string, "".
		**/
		public void setTitle(String title) {
			super.setTitle(title);
			WingGeom.this.windowTitleChanged(this);
		}
		
		/**
		*  Creates and lays out a panel that contains the header information
		*  and "clear all" button.
		*
		*  @param  label1  The primary message to display in the info region.
		*  @param  label2  The secondary message to display in the info region.
		*  @return A panel containing the header information and clear all button.
		**/
		private JPanel layoutInfoRgn(String label1, String label2, String label3, String label4) {
			
			JPanel infoRgnPanel = new JPanel(new BorderLayout());
			
			// Place information labels.
			Box infoPanel1 = new Box(BoxLayout.Y_AXIS);
			JLabel infoLabel = new JLabel(label1);
			infoPanel1.add(infoLabel);
			infoPanel1.add(Box.createVerticalStrut(5));
			infoLabel = new JLabel(label2);
			infoPanel1.add(infoLabel);

			Box infoPanel2 = new Box(BoxLayout.Y_AXIS);
			infoLabel = new JLabel(label3);
			infoPanel2.add(infoLabel);
			infoPanel2.add(Box.createVerticalStrut(5));
			infoLabel = new JLabel(label4);
			infoPanel2.add(infoLabel);

			Box infoPanel3 = new Box(BoxLayout.X_AXIS);
			infoPanel3.add(infoPanel1);
			infoPanel3.add(Box.createHorizontalStrut(40));
			infoPanel3.add(infoPanel2);

			infoRgnPanel.add(infoPanel3, BorderLayout.WEST);
			
			//	Place Clear button.
			JButton clearAllButton = new JButton(_resBundle.getString("clearAllBtnStr"));
			clearAllButton.addActionListener(new ActionListener() {
					public void actionPerformed( ActionEvent evt ) {
						AutoParam.clearAllParams(_pdb);
					}
				});
			clearAllButton.setToolTipText(_resBundle.getString("clearAllToolTip"));
			infoRgnPanel.add(clearAllButton, BorderLayout.EAST);
			
			infoRgnPanel.setBorder(new EmptyBorder(10,20,10,20));
			
			return infoRgnPanel;
		}
		
		
		/**
		*  Lays out the selected parameters in the parameter database by
		*  adding them as components in a grid bag layout to a new panel
		*  and returning that panel.
		*
		*  @param  pdb      The parameter database being used by this
		*                   program.
		*  @param  pLabels  An list of string labels for the parameters that are
		*                   to be displayed.
		*  @return A panel containing all the parameter input boxes.
		**/
		private JPanel layoutOrderedParams(ParamDatabase pdb, String[] pLabels) throws MalformedURLException {
			int columns = 3;
			int xPos=0, yPos=0;
			
			//	Set up for grid layout.
			GridBagConstraints constraints = new GridBagConstraints();
			GridBagLayout gridbag = new GridBagLayout();
			JPanel panel = new JPanel(gridbag);
			
			//	Loop over elements in database, placing each one in this container.
			for (String label : pLabels) {
				AppUtilities.buildConstraints(constraints, xPos,yPos, 1,1, 100/columns, 10);
				constraints.fill = GridBagConstraints.BOTH;		//	How the component should fill cell.
				constraints.anchor = GridBagConstraints.CENTER;	//	Justification in cell
				
				//	Get the next element from database.
				AutoParam theParam = (AutoParam)pdb.get(label);
				
				if (theParam == null)
					throw new NullPointerException(_resBundle.getString("paramNotFoundMsg1") + " " + label
								+ " " + _resBundle.getString("paramNotFoundMsg2"));
					
				//	Create text field for inputing this parameter's value.
				AutoParamInput thePI = new AutoParamInput( theParam );
				gridbag.setConstraints(thePI, constraints);
				panel.add(thePI);
				
				++xPos;
				if (xPos >= columns) {
					xPos = 0;
					++yPos;
				}
			}
			
			return panel;
		}

		
		/**
		*  Initialize all the parameter objects used by this program.
		**/
		private void initParams() throws Exception {
			URL docBase = AppUtilities.getDocumentBase();
			Unit[] areaUnits = {	NonSI.SQUARE_FOOT,
									NonSI.SQUARE_INCH,
									SI.SQUARE_METRE,
									SI.CENTIMETER.times(SI.CENTIMETER).asType(Area.class) };
			Unit[] lengthUnits = {	NonSI.FOOT,
									NonSI.INCH,
									SI.METER,
									SI.CENTIMETER };
			Unit[] angularUnits = {	NonSI.DEGREE_ANGLE, SI.RADIAN};
			
			String aName = _resBundle.getString("appName");
			
		//	Get reference to the Help button image.
			URL helpIconURL = getResource("helpIconImg");
			
			
		//	bw parameter
			ParamMethod	method = new bfn_S_AR("Sw", "ARw");
			URL imgURL = getResource("bwLabelImg");
			AutoParam aParam = new AutoParam("bw", imgURL, NonSI.FOOT, method, _pdb );
			//	Add a verifier method for this parameter.
			aParam.setParamVerifier( new bVerifier() );
			//	Add help information for this parameter.
			File resource = MacOSUtilities.getResource("bw.html", "help", aName);
			BrowserHelp help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			//	Add additional calculation methods.
			method = new bfn_S_Cr_Ct("Sw", "Crw", "Ctw");
			aParam.addMethod( method );
			//	Add additional calculation methods.
			method = new bfn_AR_Cr_Ct("ARw", "Crw", "Ctw");
			aParam.addMethod( method );
			//	Add additional calculation methods.
			method = new bfn_yMAC_etaMAC("yMACw", "EtaMACw");
			aParam.addMethod( method );
			//	Add list of available units to the parameter.
			aParam.setAvailUnits(lengthUnits);
			
		//	ARw parameter
			method = new ARfn_b_S("bw", "Sw");
			imgURL = getResource("ARLabelImg");
			aParam = new AutoParam("ARw", imgURL, method, _pdb );
			resource = MacOSUtilities.getResource("ARw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new ARVerifier() );
			method = new ARfn_b_Cr_Ct("bw", "Crw", "Ctw");
			aParam.addMethod( method );
			method = new ARfn_sweepLE_sweep4_taper("SweepLEw", "Sweep1/4cw", "taperw");
			aParam.addMethod( method );
			
		//	Sw parameter
			method = new Sfn_b_AR("bw", "ARw");
			imgURL = getResource("SwLabelImg");
			aParam = new AutoParam("Sw", imgURL, NonSI.SQUARE_FOOT, method, _pdb );
			resource = MacOSUtilities.getResource("Sw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new SVerifier() );
			method = new Sfn_b_Cr_Ct("bw", "Crw", "Ctw");
			aParam.addMethod( method );
			aParam.setAvailUnits(areaUnits);

		//	Crw parameter
			method = new Crfn_S_b_Ct("Sw", "bw", "Ctw");
			imgURL = getResource("CrwLabelImg");
			aParam = new AutoParam("Crw", imgURL, NonSI.FOOT, method, _pdb );
			resource = MacOSUtilities.getResource("Crw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new ChordVerifier() );
			method = new Crfn_taper_Ct("taperw", "Ctw");
			aParam.addMethod( method );
			method = new Crfn_S_b_taper("Sw", "bw", "taperw");
			aParam.addMethod( method );
			method = new Crfn_Cbar_taper("MACw", "taperw");
			aParam.addMethod( method );
			aParam.setAvailUnits(lengthUnits);
			AutoParam crParam = aParam;
			
		//	Ctw parameter
			method = new Ctfn_S_b_Cr("Sw", "bw", "Crw");
			imgURL = getResource("CtwLabelImg");
			aParam = new AutoParam("Ctw", imgURL, NonSI.FOOT, method, _pdb );
			resource = MacOSUtilities.getResource("Ctw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new ChordVerifier() );
			method = new Ctfn_taper_Cr("taperw", "Crw");
			aParam.addMethod( method );
			aParam.setAvailUnits(lengthUnits);
			AutoParam ctParam = aParam;
			
		//	Taper ratio parameter
			method = new taperfn_Cr_Ct("Crw", "Ctw");
			imgURL = getResource("taperwLabelImg");
			aParam = new AutoParam("taperw", imgURL, method, _pdb );
			resource = MacOSUtilities.getResource("taperw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new taperVerifier() );
			method = new taperfn_Cr_Cbar("Crw", "MACw");
			aParam.addMethod( method );
			method = new taperfn_etaMAC("EtaMACw");
			aParam.addMethod( method );
			method = new taperfn_swpLE_swp4_AR("SweepLEw", "Sweep1/4cw", "ARw");
			aParam.addMethod( method );
			
		
		//	MACw parameter
			method = new Cbarfn_Cr_taper("Crw", "taperw");
			imgURL = getResource("MACwLabelImg");
			aParam = new AutoParam("MACw", imgURL, NonSI.FOOT, method, _pdb );
			resource = MacOSUtilities.getResource("Cbarw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new ChordVerifier() );
			aParam.setAvailUnits(lengthUnits);
			
			
		//	EtaMACw parameter
			method = new etaMACfn_taper("taperw");
			imgURL = getResource("etaMACwLabelImg");
			aParam = new AutoParam("EtaMACw", imgURL, method, _pdb );
			resource = MacOSUtilities.getResource("etaMACw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()) );
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new EtaMACVerifier() );
			method = new etaMACfn_yMAC_b("yMACw", "bw");
			aParam.addMethod( method );
			
			
		//	yMACw parameter
			method = new yMACfn_etaMAC_b("EtaMACw", "bw");
			imgURL = getResource("yMACwLabelImg");
			aParam = new AutoParam("yMACw", imgURL, NonSI.FOOT, method, _pdb );
			resource = MacOSUtilities.getResource("yMACw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setParamVerifier( new yMACVerifier() );
			aParam.setAvailUnits(lengthUnits);
			method = new yMACfn_xMAC_sweepLE("xMACw", "SweepLEw");
			aParam.addMethod( method );
			
			
		//	xMACw parameter
			method = new xMACfn_yMAC_sweepLE("yMACw", "SweepLEw");
			imgURL = getResource("xMACwLabelImg");
			aParam = new AutoParam("xMACw", imgURL, NonSI.FOOT, method, _pdb );
			resource = MacOSUtilities.getResource("xMACw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setAvailUnits(lengthUnits);
			
			
		//	SweepLEw parameter
			method = new sweepLEfn_sweep4_AR_taper("Sweep1/4cw", "ARw", "taperw");
			imgURL = getResource("sweepLEwLabelImg");
			aParam = new AutoParam("SweepLEw", imgURL, NonSI.DEGREE_ANGLE, method, _pdb );
			resource = MacOSUtilities.getResource("sweepLEw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			method = new sweepLEfn_sweepTE_AR_taper("SweepTEw", "ARw", "taperw");
			aParam.addMethod( method );
			method = new sweepLEfn_xMAC_yMAC("xMACw", "yMACw");
			aParam.addMethod( method );
			aParam.setAvailUnits(angularUnits);
			AutoParam SweepLEParam = aParam;


		//	Sweep1/4cw parameter
			method = new sweep4fn_sweepLE_AR_taper("SweepLEw", "ARw", "taperw");
			imgURL = getResource("sweep4wLabelImg");
			aParam = new AutoParam("Sweep1/4cw", imgURL, NonSI.DEGREE_ANGLE, method, _pdb );
			resource = MacOSUtilities.getResource("sweep4w.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setAvailUnits(angularUnits);


		//	SweepTEw parameter
			method = new sweepTEfn_sweepLE_AR_taper("SweepLEw", "ARw", "taperw");
			imgURL = getResource("sweeTEwLabelImg");
			aParam = new AutoParam("SweepTEw", imgURL, NonSI.DEGREE_ANGLE, method, _pdb );
			resource = MacOSUtilities.getResource("sweepTEw.html", "help", aName);
			help = new BrowserHelp(new URL(docBase, resource.getPath()));
			aParam.setHelp(helpIconURL, help);
			aParam.setAvailUnits(angularUnits);


		//	Have each parameter link up with the parameters that it depends on.
			AutoParam.linkAllParams(_pdb);
		}

		/**
		*  Method that uses the Java class loader to return the URL to a resource with the
		*  specified resource bundle name.
		**/
		private URL getResource(String resName) {
			return this.getClass().getResource(_resBundle.getString(resName));
		}
	}
	
}
