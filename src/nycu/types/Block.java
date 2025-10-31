package nycu.types;

import java.util.ArrayList;

public class Block {
	private String previousHash;
	private String hash;
	private int difficulty;
	private int nonce;
	private long timestamp;
	private ArrayList<nycu.types.Transaction> transactions;
	private TransactionMerkleTree merkleTree;
	private String miner;
	private double minerRewards;
	
	public Block() {
		this.previousHash = "";
		this.hash = "";
		this.difficulty = 0;
		this.nonce = 0;
		this.timestamp = 0;
		this.miner = "";
		this.minerRewards = 0;
		this.transactions = new ArrayList<nycu.types.Transaction>();
		this.merkleTree = new TransactionMerkleTree(this.transactions);
	}
	
	public Block(
			String previousHash,
			String hash,
			int difficulty,
			int nonce,
			long timestamp,
			ArrayList<nycu.types.Transaction> transactions,
			String miner,
			double minerRewards
	) {
		this.previousHash = previousHash;
		this.hash = hash;
		this.difficulty = difficulty;
		this.nonce = nonce;
		if (timestamp == 0) {
			this.timestamp = nycu.tools.instantMaker.getNowLong();
		} else {
			this.timestamp = timestamp;
		}
		this.transactions = transactions;
		this.merkleTree = new TransactionMerkleTree(transactions);
		this.miner = miner;
		this.minerRewards = minerRewards;
	}
	
	public Block(String b64EncodedBlock) {
		this.fromBase64(b64EncodedBlock);
	}

	public String getPreviousHash() {
		return previousHash;
	}

	public void setPreviousHash(String previousHash) {
		this.previousHash = previousHash;
	}

	public String getHash() {
		return hash;
	}

	public void setHash(String hash) {
		this.hash = hash;
	}

	public int getDifficulty() {
		return difficulty;
	}

	public void setDifficulty(int difficulty) {
		this.difficulty = difficulty;
	}

	public int getNonce() {
		return nonce;
	}

	public void setNonce(int nonce) {
		this.nonce = nonce;
	}

	public long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
	
	public ArrayList<Transaction> getTransactions() {
		return transactions;
	}

	public void addTransaction(Transaction newTransaction) {
		transactions.addLast(newTransaction);
		this.merkleTree = new TransactionMerkleTree(this.transactions);
	}
	
	public void delTransaction(int location) {
		if (transactions.size() > location) {
			transactions.remove(location);
			this.merkleTree = new TransactionMerkleTree(this.transactions);
		}	
	}
	
	public String getMerkleRoot() {
		return merkleTree.getMerkleRoot();
	}

	public String getMiner() {
		return miner;
	}

	public void setMiner(String miner) {
		this.miner = miner;
	}

	public double getMinerRewards() {
		return minerRewards;
	}

	public void setMinerRewards(double minerRewards) {
		this.minerRewards = minerRewards;
		
	}
	
	@Override
	public String toString() {
		String transactionsString = "";
		if (this.transactions.size() != 0) {
			for (nycu.types.Transaction transaction : this.transactions) {
				transactionsString += transaction.toString() + ":";
			}
			transactionsString = transactionsString.substring(0, transactionsString.length() -1);
		}
		
		return "Block [previousHash:" + this.previousHash + ", hash:" + this.hash + ", difficulty:" + Integer.toString(this.difficulty) + ", nonce:"
				+ Integer.toString(this.nonce) + ", timestamp:" + Long.toString(this.timestamp) + ", transactions:" + transactionsString + ", merkleTree:" + this.merkleTree.getMerkleRoot()
				+ ", miner:" + this.miner + ", minerRewards:" + Double.toString(this.minerRewards) + "]";
	}
	
	public String toStringWithContentOnly() {
		String transactionsString = "";
		if (this.transactions.size() != 0) {
			for (nycu.types.Transaction transaction : this.transactions) {
				transactionsString += transaction.toString() + ":";
			}
			transactionsString = transactionsString.substring(0, transactionsString.length() -1);
		}
		
		return "Block [previousHash:" + this.previousHash + ", difficulty:" + Integer.toString(this.difficulty) + ", nonce:" 
				+ Integer.toString(this.nonce) + ", timestamp:" + Long.toString(this.timestamp) + ", transactions:" + transactionsString + ", merkleTree:" + this.merkleTree.getMerkleRoot()
				+ ", miner:" + this.miner + ", minerRewards:" + Double.toString(this.minerRewards) + "]";
	}
	
	public String toBase64() {
		String encodedTransactions = "";
		if (this.transactions.size() != 0) {
			for (nycu.types.Transaction transaction : this.transactions) {
				encodedTransactions += nycu.tools.converter.stringToBase64(transaction.toBase64()) + ", ";
			}
			encodedTransactions = encodedTransactions.substring(0, encodedTransactions.length() -2);
		}
		return "Block [previousHash:" + nycu.tools.converter.stringToBase64(this.previousHash) + ", hash:" + nycu.tools.converter.stringToBase64(this.hash) + ", difficulty:" + nycu.tools.converter.stringToBase64(Integer.toString(this.difficulty)) + ", nonce:"
				+ nycu.tools.converter.stringToBase64(Integer.toString(this.nonce)) + ", timestamp:" + nycu.tools.converter.stringToBase64(Long.toString(this.timestamp)) + ", transactions:" + nycu.tools.converter.stringToBase64(encodedTransactions) + ", merkleTree:" + nycu.tools.converter.stringToBase64(this.merkleTree.getMerkleRoot())
				+ ", miner:" + nycu.tools.converter.stringToBase64(this.miner) + ", minerRewards:" + nycu.tools.converter.stringToBase64(Double.toString(this.minerRewards)) + "]";
	}
	
	public String toBase64WithContentOnly() {
		String encodedTransactions = "";
		if (this.transactions.size() != 0) {
			for (nycu.types.Transaction transaction : this.transactions) {
				encodedTransactions += transaction.toBase64() + ", ";
			}
			encodedTransactions = encodedTransactions.substring(0, encodedTransactions.length() -2);
		}
		return "Block [previousHash:" + nycu.tools.converter.stringToBase64(this.previousHash) + ", difficulty:" + nycu.tools.converter.stringToBase64(Integer.toString(this.difficulty)) + ", nonce:" 
			+ ", timestamp:" + nycu.tools.converter.stringToBase64(Long.toString(this.timestamp)) + ", transactions:" + nycu.tools.converter.stringToBase64(encodedTransactions) + ", merkleTree:" + nycu.tools.converter.stringToBase64(this.merkleTree.getMerkleRoot())
			+ nycu.tools.converter.stringToBase64(Integer.toString(this.nonce)) + ", miner:" + nycu.tools.converter.stringToBase64(this.miner) + ", minerRewards:" + nycu.tools.converter.stringToBase64(Double.toString(this.minerRewards)) + "]";
	}
	
	public boolean fromBase64(String b64BlockString) {
		try {
			String handlingString = b64BlockString.substring(7, b64BlockString.length()-1);
			//System.out.println(handlingString);
			String[] attributes = handlingString.split(", ");
			for (String attribute : attributes) {
				String[] elements = attribute.split(":");
				String item = elements[0];
				String value = elements[1];
				if (item.contentEquals("previousHash")) {
					this.previousHash = nycu.tools.converter.base64ToString(value);
				} else if (item.contentEquals("hash")) {
					this.hash = nycu.tools.converter.base64ToString(value);
				} else if (item.contentEquals("difficulty")) {
					this.difficulty = Integer.parseInt(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("nonce")) {
					this.nonce = Integer.parseInt(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("timestamp")) {
					this.timestamp = Long.parseLong(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("miner")) {
					this.miner = nycu.tools.converter.base64ToString(value);
				} else if (item.contentEquals("minerRewards")) {
					this.minerRewards = Double.parseDouble(nycu.tools.converter.base64ToString(value));
				} else if (item.contentEquals("transactions")) {
					this.transactions = new ArrayList<nycu.types.Transaction>();
					String encodedTransactionsString = nycu.tools.converter.base64ToString(value);
					//nycu.tools.io.outln(encodedTransactionsString);
					String[] splitedEncodedTransactions = encodedTransactionsString.split(", ");
					if (splitedEncodedTransactions.length != 0) {
						for (String encodedTransaction : splitedEncodedTransactions) {
							//nycu.tools.io.outln(encodedTransaction);
							nycu.types.Transaction toRestore = new nycu.types.Transaction(nycu.tools.converter.base64ToString(encodedTransaction));
							this.addTransaction(toRestore);
						}
					}
				} else if (item.contentEquals("merkleTree")) {
					// Do nothing.
				}
			}
			return true;
		} catch (Exception e) {
			nycu.tools.io.errln("Cannot restore Block from " + b64BlockString + ".");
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
