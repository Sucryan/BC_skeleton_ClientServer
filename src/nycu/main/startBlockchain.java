package nycu.main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;

import nycu.types.Blockchain;

public class startBlockchain {

	public static void main(String[] args) {
		nycu.types.Blockchain blockchain = new nycu.types.Blockchain("Wayne");
		Thread networkThread = new Thread(()-> {networkServer(blockchain);});
		networkThread.start();
		
		while (true) {
			blockchain.mineBlock();
			blockchain.adjustDifficulty();
		}
	}
	
	public static void networkServer(Blockchain blockchain) {
		try {
			ServerSocket serverSocket = new ServerSocket(nycu.behavior.network.socketPort);
			nycu.tools.io.outln("Network Ready");
			while (true) {
				Socket clientSocket = serverSocket.accept();
				Thread clientThread = new Thread(
						() -> {
							clientHandler(clientSocket, blockchain);
						}
				);
				clientThread.start();
			}
		} catch (Exception e) {
			nycu.tools.io.errln("Cannot startup network server.");
			e.printStackTrace();
		}
	}
	
	public static void clientHandler(Socket clientSocket, nycu.types.Blockchain blockchain) {
		try {
			BufferedReader socketInput = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
			BufferedWriter socketOutput = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
			nycu.tools.io.outln(clientSocket.getInetAddress().getHostAddress() + " Connected.");
			String receivedMessage;
			while ((receivedMessage = socketInput.readLine()) != null) {
				nycu.tools.io.outln("Received: " + receivedMessage);
				if (receivedMessage.contains(", ")) {
					String[] messageElements = receivedMessage.split(", ");
					String request = messageElements[0];
					String requestContent = nycu.tools.converter.base64ToString(messageElements[1]);
					
					if (request.contentEquals("getBalance")) {
						// getBalance, address();
						socketOutput.write(nycu.tools.converter.stringToBase64(Double.toString(blockchain.getAccountBalance(requestContent))));
						socketOutput.newLine();
						socketOutput.flush();
					} else if (request.contentEquals("doTransact")) {
						// doTransact, b64transaction;
						nycu.types.Transaction receivedTransaction = new nycu.types.Transaction(requestContent);
						if (blockchain.receiveTransaction(receivedTransaction)) {
							socketOutput.write(nycu.tools.converter.stringToBase64("Ok"));
							socketOutput.newLine();
							socketOutput.flush();
						} else {
							socketOutput.write(nycu.tools.converter.stringToBase64("Error"));
							socketOutput.newLine();
							socketOutput.flush();
						}
					}
					// 在這邊新增getHistory 功能！
					else if (request.contentEquals("getHistory")){
						String history = blockchain.getTransactionHistory(requestContent);
						socketOutput.write(nycu.tools.converter.stringToBase64(history));
						socketOutput.newLine();
						socketOutput.flush();
					}
					
				} else {
					nycu.tools.io.errln("Client sent a command that the server could not understand.");
					socketOutput.write(nycu.tools.converter.stringToBase64("Error"));
					socketOutput.flush();
				}
			}
			socketInput.close();
			socketOutput.close();
			clientSocket.close();
			
		} catch (Exception e) {
			nycu.tools.io.errln("Socket: " + clientSocket.getInetAddress().toString() + " failed.");
			e.printStackTrace();
		}
	}

}
