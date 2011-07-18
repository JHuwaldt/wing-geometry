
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
package jahuwaldt.io;

import java.io.*;
import java.nio.ByteBuffer;


/**
* This is a utility class of static methods for working with files.
* 	
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt	Date: November 27, 2009
*  @version February 11, 2010
**/
public class FileUtils {

	/**
	*  Copy a file from the source to the destination locations.
	*
	*  @param src  The source file.
	*  @param dst  The destination file to copy the source file to.
	**/
	public static void copy(File src, File dst) throws IOException {
		
		// If src and dst are the same; hence no copying is required.
		if (sameFile(src,dst))	return;

		InputStream in = null;
		OutputStream out = null;
		try {
		
			in = new FileInputStream(src);
			out = new FileOutputStream(dst);
			copy(in,out);
			
		} finally {
			if (in != null)		in.close();
			if (out != null)	out.close();
		}
	}
	
	/**
	*  Copy the input stream to the output stream.
	*
	*  @param in  The source input stream.
	*  @param out  The destination output stream.
	**/
	public static void copy(InputStream in, OutputStream out) throws IOException {
		byte[] buf = new byte[1024];
		int len;
		while ((len = in.read(buf)) > 0) {
			out.write(buf, 0, len);
		}
	}
	
	/**
	*  Attempt to rename a file from the source File location to the destination File location.
	*  If the standard atmoic rename fails, this method falls back on copying the file which
	*  is dangerous as it is not atomic. The fall back will not work if the source or 
	*  destination is a directory and an exception is thrown in that case.
	*
	*  @param src  The source file to be renamed.  Upon exit, this object MAY point to the same
	*              location as "dst" or it may be left unchanged.  Either way, barring an
	*              exception, the file will no longer exist at the input src path location.
	*  @param dst  The destination path to rename the source file to.
	**/
	public static void rename(File src, File dst) throws IOException {
		if (!src.exists())
			throw new FileNotFoundException("\"" + src.getPath() + "\" not found.");
		
		//	If the source and destimation are the same, no rename is required.
		if (sameFile(src,dst))	return;
		
		//	Make sure we can write to the destination location.
		if (dst.exists()) {
			//	The file already exists, can we write to it?
			if (!dst.canWrite())
				throw new IOException("Can not write to \"" + dst.getPath() + "\".");
			
		} else {
			//	The file does not already exist.  Can we create a file here?
			boolean success = dst.createNewFile();
			if (!success)
				throw new IOException("Can not write to \"" + dst.getPath() + "\".");
			dst.delete();
		}
		
		try {
			//	Try to use the atomic rename first.
			boolean success = src.renameTo(dst);
			if (!success) {
				//	Delete the destination file, if it exists.  Then wait a second and try again.
				if (dst.exists())	dst.delete();
				Thread.sleep(1000);
				success = src.renameTo(dst);
				
				if (!success) {
					//	If renaming the file doesn't work, fall back on copying it.
					//	This doesn't work for directories.
					if (!src.isFile())
						throw new IOException("Move failed, source is dir: \"" + src.getPath() + "\".");
					if (dst.isDirectory())
						throw new IOException("Move failed, destination is dir: \"" + dst.getPath() + "\".");
					copy(src, dst);
					src.delete();
				}
			}
		} catch (InterruptedException e) {
			throw new InterruptedIOException();
		}
	}
	
	
	/**
	*  Returns a buffer that contains the contents of the specified file.
	*
	*  @param file  The file to be read into a new ByteBuffer.
	*  @return The buffer containing the contents of the specified file.
	**/
	public static byte[] file2Buffer(File file) throws IOException {
	
		//	Read the file into a byte buffer.
		if (file.length() > (long)Integer.MAX_VALUE)
			throw new IOException(file.getName() + " is to large to convert into a ByteBuffer!");
		
		int fileSize = (int)file.length();
		byte [] buffer = new byte[fileSize];
		FileInputStream fis = new FileInputStream(file);
		fis.read(buffer,0,fileSize);
		fis.close();
		
		return buffer;
	}
	
	/**
	*  Write the entire contents of a byte array to the specified file.
	*
	*  @param buffer  The buffer to be written to the file.
	*  @param file    The file to write the buffer to
	*				  (it's existing contents will be overwritten).
	**/
	public static void buffer2File(byte[] buffer, File file) throws IOException {
	
		FileOutputStream fos = new FileOutputStream(file);
		fos.write(buffer);
		fos.close();
		
	}
	
	/**
	*  Returns a ByteBuffer that contains the contents of the specified file.
	*
	*  @param file  The file to be read into a new ByteBuffer.
	*  @return The ByteBuffer containing the contents of the specified file.
	**/
	public static ByteBuffer file2ByteBuffer(File file) throws IOException {
	
		//	Read the file into a byte buffer.
		if (file.length() > Integer.MAX_VALUE)
			throw new IOException(file.getName() + " is to large to convert into a ByteBuffer!");
		
		int fileSize = (int)file.length();
		byte [] mybytearray = new byte[fileSize];
		FileInputStream fis = new FileInputStream(file);
		fis.read(mybytearray,0,fileSize);
		fis.close();
		
		ByteBuffer buffer = ByteBuffer.wrap(mybytearray);
		
		return buffer;
	}
	
	/**
	*  Write the entire contents of a ByteBuffer to the specified file.
	*
	*  @param buffer  The buffer to be written to the file.
	*  @param file    The file to write the buffer to
	*				  (it's existing contents will be overwritten).
	**/
	public static void byteBuffer2File(ByteBuffer buffer, File file) throws IOException {
	
		byte[] mybytearray;
		if (buffer.hasArray())
			mybytearray = buffer.array();
			
		else {
			mybytearray = new byte[buffer.capacity()];
			buffer.position(0);
			buffer.get(mybytearray);
		}
		
		FileOutputStream fos = new FileOutputStream(file);
		fos.write(mybytearray);
		fos.close();
		
	}
	
	/**
	*  Create a temporary directory using the specified prefix.
	*
	*  @param prefix  The prefix string to be used in generating the
	*				  file's name; must be at least three characters long.
	**/
	public static File createTempDirectory(String prefix) throws IOException {
	
		File tempFile = File.createTempFile(prefix, "", null);
		if (!tempFile.delete() || !tempFile.mkdir())
			throw new IOException("Could not create temporary directory: " + tempFile.getPath());
		
		return tempFile;        
	}
	
	/**
	*  Recursively deletes the directory tree indicated by the specified path.
	*  The directory and all of it's contents are deleted.
	*
	*  @param path  The directory to be deleted.  If a plain file is passed in rather than
	*               a directory, it is simply deleted.
	**/
	public static boolean deleteDirectory(File path) {
		if( path.exists() && path.isDirectory() ) {
			File[] files = path.listFiles();
			for(File file : files) {
				if(file.isDirectory())
					deleteDirectory(file);
				else
					file.delete();
			}
		}
		return( path.delete() );
	}

	/**
	*  Returns <code>true</code> if and only if the two File objects
	*  refer to the same file in the file system.
	*
	*  @throws IOException If an I/O error occurs, which is possible because
	*          the construction of the canonical pathname may require
	*          filesystem queries.
	**/
	public static boolean sameFile(File f1, File f2) throws IOException {
		return f1.getCanonicalPath().equals(f2.getCanonicalPath());
	}
	
}
