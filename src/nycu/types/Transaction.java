package nycu.types;

public class Transaction {
	private String sender;
	private String receiver;
	private double amount;
	private double fee;
	private long timestamp;
	private String message;
	private String signature; //This is sender's signature;
	
	public Transaction() {
		this.sender= "";
		this.receiver = "";
		this.amount = 0;
		this.fee = 0;
		this.timestamp = 0;
		this.message = "";
		this.signature = "";
	}
	
	public Transaction(
			String sender,
			String receiver,
			double amount,
			double fee,
			long timestamp,
			String message,
			String signature
	) {
		this.sender = sender;
		this.receiver = receiver;
		this.amount = amount;
		this.fee = fee;
		if (timestamp == 0) {
			this.timestamp = nycu.tools.instantMaker.getNowLong();
		} else {
			this.timestamp = timestamp;
		}
		this.message = message;
		this.signature = signature;
	}
	
	public Transaction(String b64EncodedString) {
		this.fromBase64(b64EncodedString);
	}

	public String getSender() {
		return this.sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getReceiver() {
		return this.receiver;
	}

	public void setReceiver(String receiver) {
		this.receiver = receiver;
	}

	public double getAmount() {
		return this.amount;
	}

	public void setAmount(float amount) {
		this.amount = amount;
	}

	public double getFee() {
		return this.fee;
	}

	public void setFee(double fee) {
		this.fee = fee;
	}
	
	public long getTimestamp() {
		return this.timestamp;
	}
	
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}

	public String getMessage() {
		return this.message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getSignature() {
		return signature;
	}

	public void setSignature(String signature) {
		this.signature = signature;
	}
	
	@Override
	public String toString() {
		return "Transaction [sender:" + sender + ", receiver:" + receiver + ", amount:" + amount + ", fee:" + fee + ", timestamp:" + timestamp
				+ ", message:" + message + ", signature:" + signature + "]";
	}
	
	public String toStringWithContentOnly() {
		return "Transaction [sender:" + sender + ", receiver:" + receiver + ", amount:" + amount + ", fee:" + fee + ", timestamp:" + timestamp
				+ ", message:" + message + "]";
	}

	public String toBase64() {
		return "Transaction [sender:" + nycu.tools.converter.stringToBase64(sender) + ", receiver:" + nycu.tools.converter.stringToBase64(receiver) + ", amount:" + nycu.tools.converter.stringToBase64(Double.toString(amount)) + ", fee:" + nycu.tools.converter.stringToBase64(Double.toString(fee)) + ", timestamp:" + nycu.tools.converter.stringToBase64(Long.toString(timestamp))
				+ ", message:" + nycu.tools.converter.stringToBase64(message) + ", signature:" + nycu.tools.converter.stringToBase64(signature) + "]";
	}
	
	public String toBase64WithContentOnly() {
		return "Transaction [sender:" + nycu.tools.converter.stringToBase64(sender) + ", receiver:" + nycu.tools.converter.stringToBase64(receiver) + ", amount:" + nycu.tools.converter.stringToBase64(Double.toString(amount)) + ", fee:" + nycu.tools.converter.stringToBase64(Double.toString(fee)) + ", timestamp:" + nycu.tools.converter.stringToBase64(Long.toString(timestamp))
		+ ", message:" + nycu.tools.converter.stringToBase64(message) + "]";
	}
	
	public boolean fromBase64(String b64TransactionString) {
		try {
			String handlingString = b64TransactionString.substring(13, b64TransactionString.length()-1);
			//System.out.println(handlingString);
			String[] attributes = handlingString.split(", ");
			for (String attribute : attributes) {
				String[] elements = attribute.split(":");
				String item = elements[0];
				String value = elements[1];
				if (item.contentEquals("sender")) {
					this.sender = nycu.tools.converter.base64ToString(value);
				} else if (item.contentEquals("receiver")) {
					this.receiver = nycu.tools.converter.base64ToString(value);
				} else if (item.contentEquals("amount")) {
					this.amount = Double.valueOf(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("fee")) {
					this.fee = Double.valueOf(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("timestamp")) {
					this.timestamp = Long.valueOf(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("message")) {
					this.message = nycu.tools.converter.base64ToString(value);
				} else if (item.contentEquals("signature")) {
					this.signature = nycu.tools.converter.base64ToString(value);
				}
			}
			return true;
		} catch (Exception e) {
			nycu.tools.io.errln("Cannot restore Transaction from " + b64TransactionString + ".");
			e.printStackTrace();
			return false;
		}
	}
	
	public String toHash() {
		return nycu.tools.hashMaker.hashString(toBase64());
	}
	
	public String toHashWithContentOnly() {
		return nycu.tools.hashMaker.hashString(toBase64WithContentOnly());
	}
}