package nycu.tools;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;

public class security {
	private static PublicKey restorePublicKeyFromAddress(String address) {
		try {
			byte[] publicKeyBytes = nycu.tools.converter.base64ToBytes(address);
			return KeyFactory.getInstance(nycu.behavior.security.publicKeyAlgorithm).generatePublic(new X509EncodedKeySpec(publicKeyBytes));
		} catch (Exception e) {
			nycu.tools.io.errln("Cannot restore public key from: " + address);
			e.printStackTrace();
			return null;
		}
	}
	
	public static boolean isSignatureValid(String address, String data, String encodedSignature) {
		try {
			PublicKey restoredPublicKey = restorePublicKeyFromAddress(address);
			Signature signer = Signature.getInstance(nycu.behavior.security.signatureAlgorithm);
			signer.initVerify(restoredPublicKey);
			signer.update(data.getBytes());
			byte[] signature = nycu.tools.converter.base64ToBytes(encodedSignature);
			return signer.verify(signature);
		} catch (Exception e) {
			nycu.tools.io.errln("Something went wrong when validating signature");
			e.printStackTrace();
			return false;
		}		
	}
}
