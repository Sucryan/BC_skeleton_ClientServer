package nycu.tools;

import java.util.Base64;

public class converter {
	public static String bytesToHex(byte[] hash) {
		StringBuilder hexString = new StringBuilder(2 * hash.length);
		for (int i = 0; i < hash.length; i++) {
			String hex = Integer.toHexString(0xff & hash[i]);
			if (hex.length() == 1) {
				hexString.append('0');
			}
			hexString.append(hex);
		}
		return hexString.toString();
	}
	
	public static String bytesToBase64(byte[] data) {
		return Base64.getEncoder().encodeToString(data);
	}
	
	public static String stringToBase64(String data) {
		return new String(bytesToBase64(data.getBytes()));
	}
	
	public static byte[] base64ToBytes(String base64) {
		return Base64.getDecoder().decode(base64);
	}
	
	public static String base64ToString(String base64) {
		return new String(base64ToBytes(base64));
	}
}
