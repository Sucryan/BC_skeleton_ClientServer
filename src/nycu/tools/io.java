package nycu.tools;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Stream;

public class io {
	public static void out(String toDisplay) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		out(toDisplay, nycu.behavior.io.mustTimestamp, nycu.behavior.io.mustVerbose, funcName);
	}
	
	public static void out(String toDisplay, boolean timestamp) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		if (timestamp) {
			out(toDisplay, true, nycu.behavior.io.mustVerbose, funcName);
		} else {
			out(toDisplay, nycu.behavior.io.mustTimestamp, nycu.behavior.io.mustVerbose, funcName);
		}
	}
	
	public static void out(String toDisplay, boolean timestamp, boolean funcVerbose) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		out(toDisplay, timestamp, funcVerbose, funcName);
	}
	
	public static void out(String toDisplay, boolean timestamp, boolean funcVerbose, String funcName) {
		if (funcVerbose) {
			System.out.print("[" + funcName + "]");
		}
		if (timestamp) {
			System.out.print("[" + Instant.now().toString()+ "]");
		}
		System.out.print(": " + toDisplay);
	}
	
	public static void outln(String toDisplay) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		out(toDisplay, nycu.behavior.io.mustTimestamp, nycu.behavior.io.mustVerbose, funcName);
		System.out.println();
		
	}
	
	public static void outln(String toDisplay, boolean timestamp) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		out(toDisplay, timestamp, nycu.behavior.io.mustVerbose, funcName);
		System.out.println();
	}
	
	public static void outln(String toDisplay, boolean timestamp, boolean funcVerbose) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		out(toDisplay, timestamp, funcVerbose, funcName);
		System.out.println();
	}
	
	public static void err(String toDisplay) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		err(toDisplay, nycu.behavior.io.mustTimestamp, nycu.behavior.io.mustVerbose, funcName);
	}
	
	public static void err(String toDisplay, boolean timestamp) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		if (timestamp) {
			err(toDisplay, true, nycu.behavior.io.mustVerbose, funcName);
		} else {
			err(toDisplay, nycu.behavior.io.mustTimestamp, nycu.behavior.io.mustVerbose, funcName);
		}
	}
	
	public static void err(String toDisplay, boolean timestamp, boolean funcVerbose) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		err(toDisplay, timestamp, funcVerbose, funcName);
	}
	
	public static void err(String toDisplay, boolean timestamp, boolean funcVerbose, String funcName) {
		if (funcVerbose) {
			System.err.print("[" + funcName + "]");
		}
		if (timestamp) {
			System.err.print("[" + Instant.now().toString()+ "]");
		}
		System.err.print(": " + toDisplay);
	}
	
	public static void errln(String toDisplay) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		err(toDisplay, nycu.behavior.io.mustTimestamp, nycu.behavior.io.mustVerbose, funcName);
		System.err.println();
	}
	
	public static void errln(String toDisplay, boolean timestamp) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		err(toDisplay, timestamp, nycu.behavior.io.mustVerbose, funcName);
		System.err.println();
	}
	
	public static void errln(String toDisplay, boolean timestamp, boolean funcVerbose) {
		String funcName = Thread.currentThread().getStackTrace()[2].getClassName() + "." + Thread.currentThread().getStackTrace()[2].getMethodName();
		err(toDisplay, timestamp, funcVerbose, funcName);
		System.err.println();
	}
	
	public static byte[] readFile(String location) {
		try {
			if (Files.exists(Path.of(location))) {
				byte[] content = Files.readAllBytes(Path.of(location));
				return content;
			} else {
				errln("File " + location + " does not exist.");
				byte[] emptyBytes = new byte[0];
				return emptyBytes;
			}
		} catch (Exception e) {
			errln("File " + location + " cannot be accessed.");
			e.printStackTrace();
			byte[] emptyBytes = new byte[0];
			return emptyBytes;
		}
	}
	
	public static boolean deleteFile(String location) {
		try {
			Files.deleteIfExists(Path.of(location));
			return true;
		} catch (Exception e) {
			errln("File " + location + " cannot be deleted.");
			e.printStackTrace();
			return false;
		}
	}
	
	public static boolean writeFile(String location, byte[] content, String writeMode) {
		// WriteMode : a, Append, c, Create, o, Overwrite. Append -> If file exist, append, if don't, create. 
		try {
			if (writeMode.contentEquals("c")) {
				if (Files.exists(Path.of(location))) {
					errln("File " + location + " exists. Please specify writeMode to Overwrite");
					return false;
				} else {
					Files.write(Path.of(location), content, StandardOpenOption.CREATE_NEW);
					return true;
				}
			} else if (writeMode.contentEquals("a")) {
				if (Files.exists(Path.of(location))) {
					Files.write(Path.of(location), content, StandardOpenOption.APPEND);
					return true;
				} else {
					Files.write(Path.of(location), content, StandardOpenOption.CREATE_NEW);
					return true;
				}
			} else if (writeMode.contentEquals("o")) {
				if (Files.exists(Path.of(location))) {
					errln("Warning! File " + location + " exists. And yuou specify to overwrite!");
					Files.deleteIfExists(Path.of(location));
					Files.write(Path.of(location), content, StandardOpenOption.CREATE_NEW);
					return true;
				} else {
					Files.write(Path.of(location), content, StandardOpenOption.CREATE_NEW);
					return true;
				}
			} else {
				errln("Write Mode: " + writeMode + " is not supported.");
				return false;
			}
		} catch (Exception e) {
			errln("File " + location + " cannot be accessed.");
			e.printStackTrace();
			return false;
		}
	}
	
	public static String[] readDirectory(String location) {
		ArrayList<String> listedFiles = new ArrayList<String>();
		try {
			if (isDirectory(location) && fileExist(location)) {
				DirectoryStream<Path> listOfFiles = Files.newDirectoryStream(Path.of(location));
				for (Path file : listOfFiles) {
					listedFiles.add(file.getFileName().toString());
				}
				String[] listedFilesArray = (String[])listedFiles.toArray();
				listOfFiles.close();
				return listedFilesArray;
			} else {
				errln("Either " + location + " is not a directory, not does not exist.");
				return new String[0];
			}
		} catch (Exception e) {
			errln("Directory " + location + " cannot be processed.");
			e.printStackTrace();
			return new String[0];
		}
	}
	
	public static boolean deleteDirectory(String location) {
		Path rootPath = Path.of(location);
		try {
			try (Stream<Path> walk = Files.walk(rootPath)) {
				walk.sorted(Comparator.reverseOrder()).map(Path::toFile).peek(System.out::println).forEach(File::delete);
				return true;
			} catch (Exception e) {
				errln("Directory " + location + " cannot be deleted.");
				return false;
			}
		} catch (Exception e) {
			errln("Directory " + location + " cannot be processed.");
			e.printStackTrace();
			return false;
		}
	}
	
	public static boolean createDirectory(String location) {
		if (isDirectory(location) && fileExist(location)) {
			errln("Directory " + location + " has already been created.");
			return false;
		} else {
			try {
				Files.createDirectory(Path.of(location));
				return true;
			} catch (Exception e) {
				errln("Directory " + location + " cannot be processed.");
				e.printStackTrace();
				return false;
			}
		}
	}
	
	public static boolean isDirectory(String location) {
		return Files.isDirectory(Path.of(location));
	}
	
	public static boolean fileExist(String location) {
		return Files.exists(Path.of(location));
	}
}
