package nycu.types;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.Cipher;

public class Wallet {
	private String walletName;
	private PublicKey publicKey;
	private PrivateKey privateKey;
	
	public Wallet(String name) {
		this.walletName = name;
		try {
			if (!nycu.tools.io.fileExist("wallets/"+ walletName + "/publicKey.key") || !nycu.tools.io.fileExist("wallets/"+ walletName + "/privateKey.key")) {
				
				nycu.tools.io.createDirectory("wallets/" + walletName);
				final KeyPairGenerator keyGen = KeyPairGenerator.getInstance(nycu.behavior.security.publicKeyAlgorithm);
				keyGen.initialize(nycu.behavior.security.publicKeyLength);
				final KeyPair keyPair = keyGen.generateKeyPair();
				
				this.publicKey = keyPair.getPublic();
				this.privateKey = keyPair.getPrivate();
				
				byte[] publicKeyBytes = publicKey.getEncoded();
				byte[] privateKeyBytes = privateKey.getEncoded();
				
				nycu.tools.io.writeFile("wallets/" + walletName + "/publicKey.key", publicKeyBytes, "c");
				nycu.tools.io.writeFile("wallets/" + walletName + "/privateKey.key", privateKeyBytes, "c");
				
				nycu.tools.io.outln("Key Generation Done.");
			} else {
				this.publicKey = KeyFactory.getInstance(nycu.behavior.security.publicKeyAlgorithm).generatePublic(new X509EncodedKeySpec(nycu.tools.io.readFile("wallets/"+ walletName + "/publicKey.key")));
				this.privateKey = KeyFactory.getInstance(nycu.behavior.security.publicKeyAlgorithm).generatePrivate(new PKCS8EncodedKeySpec(nycu.tools.io.readFile("wallets/"+ walletName + "/privateKey.key")));
			}
		} catch (Exception e) {
			nycu.tools.io.errln("Cannot load key pairs.");
			e.printStackTrace();
		}
	}
	
	public String getAccount() {
		return nycu.tools.converter.bytesToBase64(publicKey.getEncoded());
	}
	
	public String sign(String data) {
		try {
			Signature signer = Signature.getInstance(nycu.behavior.security.signatureAlgorithm);
			signer.initSign(privateKey);
			signer.update(data.getBytes());
			return nycu.tools.converter.bytesToBase64(signer.sign());
		} catch (Exception e) {
			nycu.tools.io.outln("Something went wrong when trying to sign.");
			e.printStackTrace();
			return "";
		}
	}
	
	public String decrypt(String encodedData) {
		try {
			Cipher cipher = Cipher.getInstance(nycu.behavior.security.publicKeyAlgorithm);
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			byte[] decryptedDataBytes = cipher.doFinal(nycu.tools.converter.base64ToBytes(encodedData));
			String decryptedData = new String(decryptedDataBytes);
			return decryptedData;
		} catch (Exception e) {
			nycu.tools.io.outln("Seomthing went wrong when trying to encrypt.");
			e.printStackTrace();
			return "";
		}
	}
}
