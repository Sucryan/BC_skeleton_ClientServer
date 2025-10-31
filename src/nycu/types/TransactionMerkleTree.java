package nycu.types;

import java.util.ArrayList;

public class TransactionMerkleTree {
	private static class MerkleNode {
		private String hash;
		private MerkleNode left;
		private MerkleNode right;
		
		MerkleNode(String hash) {
			this.hash = hash;
		}
		
		MerkleNode(String hash, MerkleNode left, MerkleNode right) {
			this.hash = hash;
			this.left = left;
			this.right = right;
		}
	}
	
	private MerkleNode root;
	
	public TransactionMerkleTree(ArrayList<nycu.types.Transaction> transactions) {
		try {
			this.root = buildTree(transactions);
		} catch (Exception e) {
			//nycu.tools.io.errln("Cannot calculate MerkleTree because there are no transactions in the block!");
		}
		
	}
	
	private MerkleNode buildTree(ArrayList<nycu.types.Transaction> transactions) {
		ArrayList<MerkleNode> currentLevelNodes = new ArrayList<MerkleNode>();
		for (nycu.types.Transaction transaction : transactions) {
			currentLevelNodes.add(new MerkleNode(transaction.toHash()));
		}
		
		while (currentLevelNodes.size() > 1) {
			ArrayList<MerkleNode> nextLevelNodes = new ArrayList<MerkleNode>();
			for (int i = 0; i < currentLevelNodes.size(); i+= 2) {
				MerkleNode left = currentLevelNodes.get(i);
				MerkleNode right = (i + 1 < currentLevelNodes.size()) ? currentLevelNodes.get(i + 1) : left;
				
				String combinedHashes = left.hash + right.hash;
				String parentHash = nycu.tools.hashMaker.hashString(combinedHashes);
				nextLevelNodes.add(new MerkleNode(parentHash, left, right));
			}
			currentLevelNodes = nextLevelNodes;
		}
		
		return currentLevelNodes.get(0);
	}
	
	public String getMerkleRoot() {
		if (this.root == null) {
			return nycu.tools.hashMaker.hashString("");
		} else {
			return root.hash;
		}
	}
	
}
