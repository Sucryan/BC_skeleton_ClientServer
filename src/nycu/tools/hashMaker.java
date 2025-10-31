package nycu.tools;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class hashMaker {
	public static String hashBytes(byte[] data) {
		try {
			MessageDigest digest = MessageDigest.getInstance(nycu.behavior.security.hashAlgorithm);
			return nycu.tools.converter.bytesToHex(digest.digest(data));
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			System.err.println("Something went wrong when hashing data.");
			return "";
		}
	}
	
	public static String hashString(String data) {
		return hashBytes(data.getBytes());
	}
	
	public static boolean validateBytes(String hash, byte[] data) {
		if (hash.contentEquals(hashBytes(data))) {
			return true;
		} else {
			return false;
		}
	}
	
	public static boolean validateString(String hash, String data) {
		return validateBytes(hash, data.getBytes());
	}
}
