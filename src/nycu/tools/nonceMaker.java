package nycu.tools;

import java.security.SecureRandom;

public class nonceMaker {
	final private static int nonce_mode = 1;
	private static SecureRandom secureRandom = new SecureRandom();
	private static int counter = 0;
	
	public static int getNonce() {
		switch (nonce_mode) {
		case 0:
			return additionMode();
		case 1:
			return randomMode();
		default:
			return additionMode();
		}
	}
	
	private static int additionMode() {
		return counter++;
	}
	
	private static int randomMode() {
		return secureRandom.nextInt(0, Integer.MAX_VALUE);
	}
}
