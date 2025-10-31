package nycu.main;

import java.time.Instant;
import java.util.ArrayList;

import nycu.types.Blockchain;

public class testTransaction {

	public static void main(String[] args) {
		//nycu.types.Transaction transaction = new nycu.types.Transaction("this", "that", 0, 0, 0, "message", "hash");
		//nycu.tools.io.outln(transaction.toBase64());
		//nycu.tools.io.outln(transaction.toString());
		
		//nycu.types.Transaction transaction2 = new nycu.types.Transaction();
		//transaction2.fromBase64("Transaction [sender:dGhpcw==, receiver:dGhhdA==, amounts:MC4w, fee:MC4w, timestamp:MA==, message:bWVzc2FnZQ==, signature:aGFzaA==]");
		//nycu.tools.io.outln(transaction2.toString());
		//nycu.tools.io.outln(transaction2.toBase64());
		
		//nycu.types.Transaction transaction3 = new nycu.types.Transaction();
		//transaction3.fromBase64("Transaction [sender:dGhpcw==, receiver:dGhhdA==, amounts:MC4w, fee:MC4w, timestamp:MA==, message:bWVzc2FnZQ==, signature:aGFzaA==]");
		//nycu.tools.io.outln(transaction3.toString());
		//nycu.tools.io.outln(transaction3.toBase64());
		
		//ArrayList<nycu.types.Transaction> arrList = new ArrayList<nycu.types.Transaction>();
		//arrList.add(transaction);
		//arrList.add(transaction2);
		//arrList.add(transaction3);
			
		//nycu.types.TransactionMerkleTree merkleTree = new nycu.types.TransactionMerkleTree(arrList);
		
		//nycu.tools.io.outln(merkleTree.getMerkleRoot());
		
		nycu.types.Wallet newWallet = new nycu.types.Wallet("Wayne");
		nycu.tools.io.outln(newWallet.getAccount());
		
		nycu.types.Wallet anotherWallet = new nycu.types.Wallet("Billy");
		nycu.tools.io.outln(anotherWallet.getAccount());
		
		nycu.types.Transaction transaction = new nycu.types.Transaction();
		
		transaction.setSender(newWallet.getAccount());
		transaction.setReceiver(anotherWallet.getAccount());
		transaction.setAmount(20);
		transaction.setFee(1);
		transaction.setMessage("Some Fund");
		transaction.setTimestamp(nycu.tools.instantMaker.getNowLong());
		transaction.setSignature(newWallet.sign(transaction.toBase64WithContentOnly()));
		
		
		nycu.tools.io.outln(transaction.toString());
		if (nycu.tools.security.isSignatureValid(transaction.getSender(), transaction.toBase64WithContentOnly(), transaction.getSignature())) {
			nycu.tools.io.outln("Signature Verified.");
		} else {
			nycu.tools.io.outln("Signature Not Verified.");
		}
		
		nycu.types.Transaction transaction2 = new nycu.types.Transaction();
		transaction2.setSender(newWallet.getAccount());
		transaction2.setReceiver(anotherWallet.getAccount());
		transaction2.setAmount(30);
		transaction2.setFee(2);
		transaction2.setMessage("Some Fund 2");
		transaction2.setTimestamp(nycu.tools.instantMaker.getNowLong());
		transaction2.setSignature(newWallet.sign(transaction2.toBase64WithContentOnly()));
		
		nycu.types.Transaction transaction3 = new nycu.types.Transaction();
		transaction3.setSender(newWallet.getAccount());
		transaction3.setReceiver(anotherWallet.getAccount());
		transaction3.setAmount(30);
		transaction3.setFee(3);
		transaction3.setMessage("Some Fund 3");
		transaction3.setTimestamp(nycu.tools.instantMaker.getNowLong());
		transaction3.setSignature(newWallet.sign(transaction3.toBase64WithContentOnly()));
		
		nycu.types.Block newBlock = new nycu.types.Block();
		newBlock.setPreviousHash("00");
		newBlock.setHash("01");
		newBlock.setMiner("This Miner");
		newBlock.setMinerRewards(nycu.behavior.blockchain.mining_rewards);
		newBlock.setNonce(2);
		newBlock.setTimestamp(Instant.now().toEpochMilli());
		newBlock.setDifficulty(3);
		newBlock.addTransaction(transaction3);
		newBlock.addTransaction(transaction2);
		newBlock.addTransaction(transaction);
		
		nycu.tools.io.outln(newBlock.toString());
		nycu.tools.io.outln(newBlock.toStringWithContentOnly());
		nycu.tools.io.outln(newBlock.toBase64());
		nycu.tools.io.outln(newBlock.toBase64WithContentOnly());
		
		nycu.types.Block newBlock2 = new nycu.types.Block(newBlock.toBase64());
		nycu.tools.io.outln(newBlock2.toBase64());
		nycu.tools.io.outln(newBlock2.toBase64WithContentOnly());
		
		if (newBlock.toHash().contentEquals(newBlock2.toHash())) {
			nycu.tools.io.outln("Block identified.");
		}
		
		nycu.types.Block newBlock3 = new nycu.types.Block();
		nycu.types.Block newBlock4 = new nycu.types.Block(newBlock.toBase64());
		
		nycu.tools.io.outln(newBlock.getMerkleRoot());
		nycu.tools.io.outln(newBlock2.getMerkleRoot());
		nycu.tools.io.outln(newBlock3.getMerkleRoot());
		//newWallet.getAccount();
		
		//nycu.types.Blockchain.initBlockchain("Wayne");
		
		nycu.tools.io.outln("Transaction1: " + transaction.toString());
		nycu.tools.io.outln("Transaction1 Encode: " + nycu.tools.converter.stringToBase64(transaction.toBase64()));
		nycu.tools.io.outln("Block1: " + newBlock.toString());
		nycu.tools.io.outln("Block1 Encode: " + nycu.tools.converter.stringToBase64(newBlock.toBase64()));
		
	}

}
