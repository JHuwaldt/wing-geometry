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

import java.io.*;
import java.awt.Toolkit;
import javax.swing.JFrame;

import net.roydesign.mac.MRJAdapter;


/**
*  A set of utilities that are used by my programs when running
*  under MacOS only.  These static methods provide Mac specific functionality
*  but all the methods in it can be called safely from any platform.  On non-Mac systems,
*  the wost that will happen when calling these methods is nothing and sometimes appropriate
*  non-Mac behavior is provided.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author   Joseph A. Huwaldt   Date:  September 3, 2000
*  @version  April 24, 2009
**/
public class MacOSUtilities {

	private static final boolean kIsMacOS = System.getProperty("mrj.version") != null;

	/**
	*  Returns true if this program is running in any MacOS 8/9/X environment,
	*  false is returned otherwise.
	**/
	public static boolean isMacOS() {
		return kIsMacOS;
	}

	/**
	*  Returns true if this program is running in a MacOS 8/9 environment,
	*  false is returned otherwise.
	**/
	public static  boolean isMacOSClassic() {
		return kIsMacOS && System.getProperty("os.name").equalsIgnoreCase("Mac OS");
	}

	/**
	*  Returns true if this program is running in a MacOS X environment,
	*  false is returned otherwise.
	**/
	public static boolean isMacOSX() {
		return kIsMacOS && System.getProperty("os.name").equalsIgnoreCase("Mac OS X");
	}

	/**
	*  Converts an output file's type and creator codes to match the input
	*  file's.  This method does nothing on non-MacOS platforms.
	*
	*  @param  input  The file the creator and type code will be copied from.
	*  @param  output The file that will by given the creator and type code.
	**/
	public static void copyCreatorType(File input, File output) throws IOException {
		if (isMacOS()) {
			String creator = MRJAdapter.getFileCreator( input );
			String type = MRJAdapter.getFileType( input );
			
			MRJAdapter.setFileCreatorAndType(output, creator, type);
		}
	}
	
	/**
	*  Sets the specified file to the specified MacOS creator and type.
	*
	*  @param  file     The file to have it's type and creator set.
	*  @param  creator  The creator code to set this file to.
	*  @param  type     The type code to set this file to.
	**/
	public static void setCreatorType(File file, String creator, String type) throws IOException {
		if (isMacOS()) {
			MRJAdapter.setFileCreatorAndType(file, creator, type);
		}
	}
	
	/**
	*  Returns the a File reference to the specified resource in the MacOS X application
	*  bundle's Resource directory.  This method takes advantage of the application
	*  bundle's used by MacOS X to hide resources from the user.
	*  If not running on a MacOS X system, then the resource is searched for in three
	*  locations.  1st the directory that the application is running in.  2nd the
	*  default application name supplied is combined with
	*  ".app/Contents/Resources/" + resourceName and searched for in the current directory.
	*  This is how a MacOS X application bundle would appear on a non-Mac system.
	*  Third, the default application name is combined with ".app/Contents/Resources/" + resourceName
	*  and searched for in the install directory (if it can be determined).
	*
	*  @param  resourceName   The name of the resource file.
	*  @param  defaultAppName The default application name to use if not running on MacOS.
	*  @throws FileNotFoundException if the specified resource file could not be found.
	**/
	public static File getResource(String resourceName, String defaultAppName) throws FileNotFoundException {
		File file = null;
		
		if (isMacOSX()) {
			//	Ask MacOS X to locate the resource for us.
			file = MRJAdapter.getBundleResource(resourceName);
			if (!file.exists())	throw new FileNotFoundException(file.getPath());
		
		} else if (isMacOSClassic()) {
			//	On MacOS 9 we depend on the user.dir.
			String sep = "/";
			String userDir = System.getProperty("user.dir");
			int idx = userDir.lastIndexOf(sep);
			if (idx < 1)	idx = userDir.length();
			userDir = userDir.substring(0, idx);
			StringBuffer path = new StringBuffer(userDir);
			path.append(sep);
			path.append("Resources");
			path.append(sep);
			path.append(resourceName);
			file = new File(path.toString());
			if (!file.exists())	throw new FileNotFoundException(path.toString());
			
		} else {
		
			//	First look for the resource in the application directory.
			file = new File(resourceName);
			
			if (!file.exists()) {
			
				//	Try looking in a MacOS X style application bundle in current (working) directory.
				String sep = System.getProperty("file.separator");
				StringBuffer path = new StringBuffer(defaultAppName);
				path.append(".app");
				path.append(sep);
				path.append("Contents");
				path.append(sep);
				path.append("Resources");
				path.append(sep);
				path.append(resourceName);
				file = new File(path.toString());
				
				//	Try looking for MacOS X style application bundle in install directory (if known).
				if (!file.exists()) {
					String installPath = System.getProperty("lax.root.install.dir");
					if (installPath == null || installPath.equals(""))
						installPath = System.getProperty("user.dir");
					
					installPath = installPath.replace( File.separatorChar, '/' );
					if (!installPath.endsWith("/"))
						path.insert(0, "/");
					path.insert(0, installPath);
					file = new File(path.toString());

					//	Couldn't find the resource file anywhere.
					if (!file.exists())	throw new FileNotFoundException(path.toString());
				}
				
			}
		}
		
		return file;
	}
	
	/**
	*  Returns the a File reference to the specified resource in the specified
	*  sub-directory of the application bundle's Resource directory.  This
	*  method takes advantage of the application bundle's used by MacOS X to
	*  hide resources from the user.
	*  If not running on a MacOS X system, then the resource is searched for in three
	*  locations.  1st the directory that the application is running in.  2nd the
	*  default application name supplied is combined with
	*  ".app/Contents/Resources/" + resourceName and searched for in the current directory.
	*  This is how a MacOS X application bundle would appear on a non-Mac system.
	*  Third, the default application name is combined with ".app/Contents/Resources/" + resourceName
	*  and searched for in the install directory (if it can be determined).
	*
	*  @param  resourceName   The name of the resource file.
	*  @param  subDirName     The name of the sub-directory under Resources.
	*  @param  defaultAppName The default application name to use if not running on MacOS.
	*  @throws FileNotFoundException if the specified resource file could not be found.
	**/
	public static File getResource(String resourceName, String subDirName, String defaultAppName)
															throws FileNotFoundException {
		File file = null;
		
		if (isMacOSX()) {
			//	Ask MacOS X to locate the resource for us.
			file = MRJAdapter.getBundleResource(resourceName, subDirName);
			if (!file.exists())	throw new FileNotFoundException(file.getPath());
		
		} else if (isMacOSClassic()) {
			//	On MacOS 9 we depend on the user.dir.
			String sep = "/";
			String userDir = System.getProperty("user.dir");
			int idx = userDir.lastIndexOf(sep);
			if (idx < 1)	idx = userDir.length();
			userDir = userDir.substring(0, idx);
			StringBuffer path = new StringBuffer(userDir);
			path.append(sep);
			path.append("Resources");
			path.append(sep);
			path.append(subDirName);
			path.append(sep);
			path.append(resourceName);
			file = new File(path.toString());
			if (!file.exists())	throw new FileNotFoundException(path.toString());
			
		} else {
		
			//	First look for the resource in the application directory.
			String sep = System.getProperty("file.separator");
			StringBuffer path = new StringBuffer(subDirName);
			path.append(sep);
			path.append(resourceName);
			file = new File(path.toString());
			
			if (!file.exists()) {
			
				//	Try looking in a MacOS X style application bundle in current (working) directory.
				path = new StringBuffer(defaultAppName);
				path.append(".app");
				path.append(sep);
				path.append("Contents");
				path.append(sep);
				path.append("Resources");
				path.append(sep);
				path.append(subDirName);
				path.append(sep);
				path.append(resourceName);
				file = new File(path.toString());
				
				//	Try looking for MacOS X style application bundle in install directory (if known).
				if (!file.exists()) {
					String installPath = System.getProperty("lax.root.install.dir");
					if (installPath == null || installPath.equals(""))
						installPath = System.getProperty("user.dir");
					
					installPath = installPath.replace( File.separatorChar, '/' );
					if (!installPath.endsWith("/"))
						path.insert(0, "/");
					path.insert(0, installPath);
					file = new File(path.toString());

					//	Couldn't find the resource file anywhere.
					if (!file.exists())	throw new FileNotFoundException(path.toString());
				}
			}
		}
		
		return file;
	}
	
	
	/**
	*  Method that returns a File reference to a preference file for this application.
	*  Preferences are stored in different locations on the MacOS than for other OS's.
	*  This method trys to take that into account.
	*
	*  @param  prefix  The name of the preference file to use (".properties" will be appended automatically).
	*  @return A File reference to the properties file in the appropriate location.
	**/
	public static File getPreferenceFile(String prefix) {
		File file = null;
		
		if (isMacOS()) {
			//  Ask MacOS where the preference file should be.
			try {
				File dir = MRJAdapter.findFolder( MRJAdapter.kUserDomain, MRJAdapter.kPreferencesFolderType, true);
				file = new File(dir, prefix + ".properties");
			} catch (FileNotFoundException ignore) { }
		}
		
		if (file == null) {
			File dir = new File(System.getProperty("user.home"));
			file = new File(dir, "." + prefix + ".properties"); 
		}
		
		return file;
	}
	
	
}
