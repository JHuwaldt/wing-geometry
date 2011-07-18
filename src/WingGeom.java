/*
*  WingGeom  -- A Java Application that calculates wing geometry parameters.
*  Copyright (C) 1998-2011, Joseph A. Huwaldt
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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.ResourceBundle;
import java.util.jar.JarEntry;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import javax.measure.unit.Unit;
import javax.measure.converter.ConversionException;
import javax.measure.unit.SI;
import javax.measure.unit.NonSI;
import javax.measure.quantity.*;

import com.centerkey.utils.BareBonesBrowserLaunch;

import net.roydesign.mac.MRJAdapter;
import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.ui.StandardMacAboutFrame;

import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.QuitListener;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MacOSUtilities;
import jahuwaldt.swing.SplashScreen;
import jahuwaldt.util.BrowserHelp;
import jahuwaldt.io.FileUtils;
import jahuwaldt.io.JarUtils;
import jahuwaldt.js.ParamTools.*;
import jahuwaldt.js.pmethods.winggeom.*;


/**
*  Application to calculate the parameters related to
*  trapizoidal wing geometry.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt   Date: January 10, 1998
*  @version  July 17, 2011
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
	
	//	The base File for the help files used by this application.
	private static File _helpBase;
	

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
		
		//	Extract the help files from this application's JAR file into a temporary directory
		//	so that they can be accessed by a web browser.
		_helpBase = extractHelpFiles();
		
		//	Create a quit listener that deletes our help files which have been saved off.
		this.addQuitListener(new QuitListener() {
			public boolean quit() {
				//	Delete the temporary directory created earlier.
				FileUtils.deleteDirectory(_helpBase);
				return false;
			}
		});
		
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
	*  Method that extracts the help files from this application's JAR file and saves them
	*  in a temporary directory.  A reference to the temporary directory is returned.
	**/
	private File extractHelpFiles() throws Exception {
		
		//	Get a reference to the JAR file that this program is running from.
		URL jarURL = this.getClass().getProtectionDomain().getCodeSource().getLocation();
		
		//	Create a temporary directory.
		File tmpDir = FileUtils.createTempDirectory("WingGeom");
		
		//	Extract the help directory from inside the JAR into the temporary directory.
		InputStream is = jarURL.openStream();
		JarUtils.extractJar(is, tmpDir, new JarEntry("help"));
		is.close();
		
		return tmpDir;
	}
	
	/**
	*  Return a reference to the help files as a URL.
	*
	*  @param fileName  The name of the particular help file requested.
	*  @return A URL pointing to the specified help file (which is in a temporary directory
	*          as it is extracted from this application's JAR file).
	**/
	public URL getHelpFileURL(String fileName) throws MalformedURLException {
		return new URL(_helpBase.toURI().toURL(), "help/" + fileName);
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
							//  Display the selected URL in the default browser for this platform.
							BareBonesBrowserLaunch.openURL(e.getURL().toString());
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
			text += "<a href=\"mailto:jbhuw@me.com\">jbhuw@me.com</a><br>";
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
		
		//	The application name.
		private String _appName = _resBundle.getString("appName");
		
		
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
			Unit[] areaUnits = {	NonSI.SQUARE_FOOT,
									NonSI.SQUARE_INCH,
									SI.SQUARE_METRE,
									SI.CENTIMETER.times(SI.CENTIMETER).asType(Area.class) };
			Unit[] lengthUnits = {	NonSI.FOOT,
									NonSI.INCH,
									SI.METER,
									SI.CENTIMETER };
			Unit[] angularUnits = {	NonSI.DEGREE_ANGLE, SI.RADIAN};
			
		//	Get reference to the Help button image.
			URL helpIconURL = getResource("helpIconImg");
			
		//	Create an object to contain the inputs we are using.
			AutoParamInputs inputs = new AutoParamInputs();
			inputs.theDatabase = _pdb;
			
			
		//	bw parameter
			//	Fill in the inputs data structure.
			inputs.label = "bw";
			inputs.desc = "Wing span from tip-to-tip.";
			inputs.symbolURL = getResource("bwLabelImg");
			inputs.theUnits = NonSI.FOOT;
			inputs.availUnits = lengthUnits;
			inputs.verifierMethod = new bVerifier();
			//	Create the parameter object (automatically stored in _pdb through inputs.theDatabase).
			AutoParam aParam = new AutoParam( inputs );
			//	Add help information for this parameter.
			aParam.setHelp(helpIconURL, getHelp("bw.html"));
			//	Add calculation methods.
			aParam.addMethod( new bfn_S_AR("Sw", "ARw") );
			aParam.addMethod( new bfn_S_Cr_Ct("Sw", "Crw", "Ctw") );
			aParam.addMethod( new bfn_AR_Cr_Ct("ARw", "Crw", "Ctw") );
			aParam.addMethod( new bfn_yMAC_etaMAC("yMACw", "EtaMACw") );
			
		//	ARw parameter
			inputs.label = "ARw";
			inputs.desc = "Trapezoidal wing aspect ratio.";
			inputs.symbolURL = getResource("ARLabelImg");
			inputs.theUnits = Dimensionless.UNIT;
			inputs.availUnits = null;
			inputs.verifierMethod = new ARVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("ARw.html"));
			aParam.addMethod( new ARfn_b_S("bw", "Sw") );
			aParam.addMethod( new ARfn_b_Cr_Ct("bw", "Crw", "Ctw") );
			aParam.addMethod( new ARfn_sweepLE_sweep4_taper("SweepLEw", "Sweep1/4cw", "taperw") );
			
		//	Sw parameter
			inputs.label = "Sw";
			inputs.desc = "Trapezoidal projected wing area.";
			inputs.symbolURL = getResource("SwLabelImg");
			inputs.theUnits = NonSI.SQUARE_FOOT;
			inputs.availUnits = areaUnits;
			inputs.verifierMethod = new SVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("Sw.html"));
			aParam.addMethod( new Sfn_b_AR("bw", "ARw") );
			aParam.addMethod( new Sfn_b_Cr_Ct("bw", "Crw", "Ctw") );

		//	Crw parameter
			inputs.label = "Crw";
			inputs.desc = "Wing root chord length.";
			inputs.symbolURL = getResource("CrwLabelImg");
			inputs.theUnits = NonSI.FOOT;
			inputs.availUnits = lengthUnits;
			inputs.verifierMethod = new ChordVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("Crw.html"));
			aParam.addMethod( new Crfn_S_b_Ct("Sw", "bw", "Ctw") );
			aParam.addMethod( new Crfn_taper_Ct("taperw", "Ctw") );
			aParam.addMethod( new Crfn_S_b_taper("Sw", "bw", "taperw") );
			aParam.addMethod( new Crfn_Cbar_taper("MACw", "taperw") );
			
		//	Ctw parameter
			inputs.label = "Ctw";
			inputs.desc = "Wing tip chord length.";
			inputs.symbolURL = getResource("CtwLabelImg");
			inputs.theUnits = NonSI.FOOT;
			inputs.availUnits = lengthUnits;
			inputs.verifierMethod = new ChordVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("Ctw.html"));
			aParam.addMethod( new Ctfn_S_b_Cr("Sw", "bw", "Crw") );
			aParam.addMethod( new Ctfn_taper_Cr("taperw", "Crw") );
			
		//	Taper ratio parameter
			inputs.label = "taperw";
			inputs.desc = "Wing tip-to-root chord taper ratio.";
			inputs.symbolURL = getResource("taperwLabelImg");
			inputs.theUnits = Dimensionless.UNIT;
			inputs.availUnits = null;
			inputs.verifierMethod = new taperVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("taperw.html"));
			aParam.addMethod( new taperfn_Cr_Ct("Crw", "Ctw") );
			aParam.addMethod( new taperfn_Cr_Cbar("Crw", "MACw") );
			aParam.addMethod( new taperfn_etaMAC("EtaMACw") );
			aParam.addMethod( new taperfn_swpLE_swp4_AR("SweepLEw", "Sweep1/4cw", "ARw") );
			
		
		//	MACw parameter
			inputs.label = "MACw";
			inputs.desc = "Wing mean geometric chord length.";
			inputs.symbolURL = getResource("MACwLabelImg");
			inputs.theUnits = NonSI.FOOT;
			inputs.availUnits = lengthUnits;
			inputs.verifierMethod = new ChordVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("Cbarw.html"));
			aParam.addMethod( new Cbarfn_Cr_taper("Crw", "taperw") );
			
			
		//	EtaMACw parameter
			inputs.label = "EtaMACw";
			inputs.desc = "Wing fractional spanwise location of mean geometric chord.";
			inputs.symbolURL = getResource("etaMACwLabelImg");
			inputs.theUnits = Dimensionless.UNIT;
			inputs.availUnits = null;
			inputs.verifierMethod = new EtaMACVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("etaMACw.html"));
			aParam.addMethod( new etaMACfn_taper("taperw") );
			aParam.addMethod( new etaMACfn_yMAC_b("yMACw", "bw") );
			
			
		//	yMACw parameter
			inputs.label = "yMACw";
			inputs.desc = "Wing spanwise location of mean geometric chord.";
			inputs.symbolURL = getResource("yMACwLabelImg");
			inputs.theUnits = NonSI.FOOT;
			inputs.availUnits = lengthUnits;
			inputs.verifierMethod = new yMACVerifier();
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("yMACw.html"));
			aParam.addMethod( new yMACfn_etaMAC_b("EtaMACw", "bw") );
			aParam.addMethod( new yMACfn_xMAC_sweepLE("xMACw", "SweepLEw") );
			
			
		//	xMACw parameter
			inputs.label = "xMACw";
			inputs.desc = "Wing leading edge of MAC distance aft of apex.";
			inputs.symbolURL = getResource("xMACwLabelImg");
			inputs.theUnits = NonSI.FOOT;
			inputs.availUnits = lengthUnits;
			inputs.verifierMethod = null;
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("xMACw.html"));
			aParam.addMethod( new xMACfn_yMAC_sweepLE("yMACw", "SweepLEw") );
			
			
		//	SweepLEw parameter
			inputs.label = "SweepLEw";
			inputs.desc = "Wing leading edge sweep angle.";
			inputs.symbolURL = getResource("sweepLEwLabelImg");
			inputs.theUnits = NonSI.DEGREE_ANGLE;
			inputs.availUnits = angularUnits;
			inputs.verifierMethod = null;
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("sweepLEw.html"));
			aParam.addMethod( new sweepLEfn_sweep4_AR_taper("Sweep1/4cw", "ARw", "taperw") );
			aParam.addMethod( new sweepLEfn_sweepTE_AR_taper("SweepTEw", "ARw", "taperw") );
			aParam.addMethod( new sweepLEfn_xMAC_yMAC("xMACw", "yMACw") );


		//	Sweep1/4cw parameter
			inputs.label = "Sweep1/4cw";
			inputs.desc = "Wing 1/4 chord sweep angle.";
			inputs.symbolURL = getResource("sweep4wLabelImg");
			inputs.theUnits = NonSI.DEGREE_ANGLE;
			inputs.availUnits = angularUnits;
			inputs.verifierMethod = null;
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("sweep4w.html"));
			aParam.addMethod( new sweep4fn_sweepLE_AR_taper("SweepLEw", "ARw", "taperw") );


		//	SweepTEw parameter
			inputs.label = "SweepTEw";
			inputs.desc = "Wing trailing edge sweep angle.";
			inputs.symbolURL = getResource("sweeTEwLabelImg");
			inputs.theUnits = NonSI.DEGREE_ANGLE;
			inputs.availUnits = angularUnits;
			inputs.verifierMethod = null;
			aParam = new AutoParam( inputs );
			aParam.setHelp(helpIconURL, getHelp("sweepTEw.html"));
			aParam.addMethod( new sweepTEfn_sweepLE_AR_taper("SweepLEw", "ARw", "taperw") );


		//	Have each parameter link up with the parameters that it depends on.
			AutoParam.linkAllParams(_pdb);
		}

		/**
		*  Method that uses the Java class loader to return the URL to a resource with the
		*  specified resource bundle item name.
		**/
		private URL getResource(String resName) {
			return this.getClass().getResource(_resBundle.getString(resName));
		}
		
		/**
		*  Method that returns a help method which loads the specified web page from
		*  the "help" sub-directory in the application's JAR file.
		**/
		private BrowserHelp getHelp(String fileName) throws FileNotFoundException, MalformedURLException {
			URL helpURL = getHelpFileURL(fileName);
			BrowserHelp help = new BrowserHelp(helpURL);
			return help;
		}
	}
	
}
