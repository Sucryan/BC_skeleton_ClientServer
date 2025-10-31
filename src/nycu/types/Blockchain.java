package nycu.types;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;

public class Blockchain {
	private nycu.types.Wallet wallet;
	private int difficulty = 0;
	private ArrayList<nycu.types.Block> chain;
	private ArrayList<nycu.types.Transaction> pendingTransactions;
	
	public Blockchain(String walletName) {
		wallet = new nycu.types.Wallet(walletName);
		nycu.tools.io.outln("Account: " + wallet.getAccount() + " loaded.");
		difficulty = nycu.behavior.blockchain.initDifficulty;
		chain = new ArrayList<nycu.types.Block>();
		pendingTransactions = new ArrayList<nycu.types.Transaction>();
		createGenesis();
	}
	
	private void createGenesis() {
		if (chain.isEmpty()) {
			nycu.tools.io.outln("Creating Genesis Block...");
			mineBlock();
			nycu.tools.io.outln("Your Genesis Block is: ");
			nycu.tools.io.outln(chain.getFirst().toString());
		} else {
			nycu.tools.io.errln("Chain already init, cannot form genesis block.");
		}
	}
	
	public void mineBlock() {
		Instant start = Instant.now();
		String prefixZero = "";
		for (int i = 0; i < difficulty; i++) {
			prefixZero += "0";
		}
		
		nycu.types.Block newBlock = new nycu.types.Block();
		newBlock.setDifficulty(difficulty);
		newBlock.setMiner(wallet.getAccount());
		newBlock.setMinerRewards(nycu.behavior.blockchain.mining_rewards);
		if (chain.size() == 0) {
			newBlock.setPreviousHash("0");
		} else {
			nycu.types.Block lastBlock = chain.getLast();
			newBlock.setPreviousHash(lastBlock.getHash());
			newBlock = addTransactionsToBlock(newBlock);
		}
		while (true) {
			newBlock.setNonce(nycu.tools.nonceMaker.getNonce());
			newBlock.setTimestamp(nycu.tools.instantMaker.getNowLong());
			String tempHash = nycu.tools.hashMaker.hashString(newBlock.toBase64WithContentOnly());
			if (tempHash.startsWith(prefixZero)) {
				newBlock.setHash(tempHash);
				break;
			}
		}
		Instant end = Instant.now();
		nycu.tools.io.outln("Hash Found: " + newBlock.getHash() + " @ Difficulty: " + Integer.toString(newBlock.getDifficulty()) + ", Time Cost: " + ChronoUnit.SECONDS.between(start, end));
		chain.add(newBlock);
		//nycu.tools.io.outln(newBlock.toString());
		//nycu.tools.io.outln("This difficulty: " + Integer.toString(difficulty));
	}
	
	public boolean receiveTransaction(nycu.types.Transaction newTransaction) {
		if (nycu.tools.security.isSignatureValid(newTransaction.getSender(), newTransaction.toBase64WithContentOnly(), newTransaction.getSignature())) {
			nycu.tools.io.outln(newTransaction.toStringWithContentOnly());
			nycu.tools.io.outln("Has a valid signature.");
			if (
					(newTransaction.getFee() + newTransaction.getAmount()) > getAccountBalance(newTransaction.getSender())
			) {
				nycu.tools.io.errln("However, the sender account do not have sufficient fund. Discarding...");
				return false;
			} else {
				pendingTransactions.add(newTransaction);
				nycu.tools.io.outln("Transaction Accepted.");
				return true;
			}
		} else {
			nycu.tools.io.errln(newTransaction.toStringWithContentOnly());
			nycu.tools.io.errln("Does not have a valid signature. Discarding...");
			return false;
		}
	}
	
	private nycu.types.Block addTransactionsToBlock(nycu.types.Block newBlock){
		pendingTransactions.sort(Comparator.comparingDouble(nycu.types.Transaction::getFee));
		if (pendingTransactions.size() > nycu.behavior.blockchain.maxTransactionInBlock) {
			for (int i = 0; i < nycu.behavior.blockchain.maxTransactionInBlock; i++) {
				newBlock.addTransaction(pendingTransactions.getFirst());
				pendingTransactions.removeFirst();
			}
		} else {
			int pendingTransactionsSize = pendingTransactions.size();
			for (int i = 0; i < pendingTransactionsSize; i++) {
				newBlock.addTransaction(pendingTransactions.getFirst());
				pendingTransactions.removeFirst();
			}
		}
		return newBlock;
	}
	
	public void adjustDifficulty() {
		if (chain.size() % nycu.behavior.blockchain.adjustDifficultyInEvery == 1 && chain.size() > nycu.behavior.blockchain.adjustDifficultyInEvery) {
			long timestampStart = chain.get(chain.size() - nycu.behavior.blockchain.adjustDifficultyInEvery - 1).getTimestamp();
			long timestampEnd = chain.get(chain.size() - 1).getTimestamp();
			long secondsInBetween = ChronoUnit.SECONDS.between(
					nycu.tools.instantMaker.getInstantFromLong(timestampStart),
					nycu.tools.instantMaker.getInstantFromLong(timestampEnd));
			double averageBlockTime = (double) secondsInBetween / (double) nycu.behavior.blockchain.adjustDifficultyInEvery;
			if (averageBlockTime > (double) nycu.behavior.blockchain.blockTimeInEvery) {
				if (difficulty > 1) {
					nycu.tools.io.outln("Average Blockchain: " + Double.toString(averageBlockTime) + "s. Decrease difficulty.");
					difficulty--;
				} else {
					difficulty = 1;
				}
			} else {
				nycu.tools.io.outln("Average Blockchain: " + Double.toString(averageBlockTime) + "s. Increase difficulty.");
				difficulty++;
			}
		}
	}
	
	public double getAccountBalance(String account) {
		double balance = 0;
		for (nycu.types.Block block : chain) {
			boolean isMiner = false;
			if (block.getMiner().contentEquals(account)) {
				isMiner = true;
				balance += block.getMinerRewards();
			}
			for (nycu.types.Transaction transaction : block.getTransactions()) {
				if (isMiner) {
					balance += transaction.getFee();
				}
				if (transaction.getSender().contentEquals(account)) {
					balance -= transaction.getFee();
					balance -= transaction.getAmount();
				}
				if (transaction.getReceiver().contentEquals(account)) {
					balance += transaction.getAmount();
				}
			}
		}
		return balance;
	}
	
	// 加入新功能，交易紀錄！
	public String getTransactionHistory(String account) {
		StringBuilder history = new StringBuilder();
		history.append("===== Transaction History =====\n");

		int txCount = 0;

		for (int i = 0; i < chain.size(); i++) {
			nycu.types.Block block = chain.get(i);
			// 遍歷區塊中所有的交易
			for (nycu.types.Transaction tx : block.getTransactions()) {
				boolean isInvolved = false;
				String direction = "";
				if (tx.getSender().equals(account)) {
					isInvolved = true;
					direction = "Sent";
				}
				else if (tx.getReceiver().equals(account)) {
					isInvolved = true;
					direction = "Received";
				}

				if (isInvolved) {
					txCount++;
					history.append("\n--- Transaction #").append(txCount).append(" ---\n");
					history.append("Block: ").append(i).append("\n");
					history.append("Direction: ").append(direction).append("\n");
					history.append("Amount: ").append(tx.getAmount()).append("\n");
					history.append("Fee: ").append(tx.getFee()).append("\n");
					history.append("Message: ").append(tx.getMessage()).append("\n");
					history.append("Timestamp: ").append(tx.getTimestamp()).append("\n");
					
					if (direction.equals("SENT")) {
						history.append("To: ").append(tx.getReceiver()).append("\n");
					} else {
						history.append("From: ").append(tx.getSender()).append("\n");
					}
					history.append("================================================").append("\n");
				}
			}
		}
		if (txCount == 0) {
			history.append("No transactions found for this account.\n");
		} else {
			history.append("\nTotal Transactions: ").append(txCount).append("\n");
		}
		
		history.append("===========================");
		return history.toString();
	}
}
