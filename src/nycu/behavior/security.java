package nycu.behavior;

public class security {
	public final static String hashAlgorithm = "SHA3-256";
	/* Supported Algorithms: 
	 * MD2 (32 words)
	 * MD4 (32 words)
	 * MD5 (32 words)
	 * SHA-1 (40 words)
	 * SHA-224 (56 words)
	 * SHA-256 (64 words)
	 * SHA-384 (96 words)
	 * SHA-512 (128 words)
	 * SHA3-224 (56 words)
	 * SHA3-256 (64 words)
	 * SHA3-384 (96 words)
	 * SHA3-512 (128 words)
	 * */
	
	public final static String publicKeyAlgorithm = "RSA";
	public final static int publicKeyLength = 512;
	public final static String signatureAlgorithm = "SHA3-256withRSA";
	
	/* Supported Algorithms:
	 * MD2withRSA
	 * MD5withRSA
	 * SHA1withRSA
	 * SHA224withRSA
	 * SHA256withRSA
	 * SHA384withRSA
	 * SHA512withRSA
	 * SHA3-224withRSA
	 * SHA3-256withRSA
	 * SHA3-384withRSA
	 * SHA3-512withRSA
	 */
}
