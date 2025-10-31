package nycu.main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.Scanner;

public class clientBlockchain {
    public static void main(String[] args) {
        // ===== 設定變數 ====
        // String senderName = "Wayne";
        // String receiverName = "Billy";
        // float amount = 3.0f;
        // double fee = 0.1;
        // String es = "Test Transaction from " + senderName + "to" + receiverName;
        // ==================

        // 0. additional Feature-1: 使用者UI!
        // 讓使用者輸入
        nycu.tools.io.outln("\nInput your wallet name:");
        Scanner sc = new Scanner(System.in);
        String senderName = sc.nextLine();

        // 1. 載入一個人的錢包
        nycu.types.Wallet sWallet = new nycu.types.Wallet(senderName);
        nycu.tools.io.outln("===== Wallet loaded. =====");
        nycu.tools.io.outln("Wallet Name: " + senderName);
        nycu.tools.io.outln("Account: " + sWallet.getAccount());

        // 2. 連線到Server
        try {
            Socket socket = new Socket(
                nycu.behavior.network.socketHost, // 127.0.0.1
                nycu.behavior.network.socketPort // 8300
            );
            nycu.tools.io.outln("Connected to Server.\n");

            // 3. 建立IO stream
            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            BufferedWriter output = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream())
            );
            // for 使用者界面！
            while (true){
                // 顯示使用者操作選單！
                nycu.tools.io.outln("=== Blockchain Client Menu ===");
                nycu.tools.io.outln("1. Check Balance");
                nycu.tools.io.outln("2. Send Transaction");
                nycu.tools.io.outln("3. View Transaction History");
                nycu.tools.io.outln("4. Exit");
                nycu.tools.io.outln("==============================");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine(); // 很重要！消耗掉換行符號
                nycu.tools.io.outln("");
                // 根據選擇執行功能
                if (choice == 1) {
                    // 查詢餘額
                    String balanceRequest = "getBalance, " + nycu.tools.converter.stringToBase64(sWallet.getAccount());

                    output.write(balanceRequest);
                    output.newLine();
                    output.flush();

                    String balanceResponse = input.readLine();
                    String balanceString = nycu.tools.converter.base64ToString(balanceResponse);
                    double balance = Double.parseDouble(balanceString);

                    nycu.tools.io.outln("=== Balance Info ===");
                    nycu.tools.io.outln("Wallet: " + senderName);
                    nycu.tools.io.outln("Balance: " + balance);
                    nycu.tools.io.outln("====================\n");
                } else if (choice == 2) {
                    // 發送交易
                    // 讓使用者輸入交易資訊
                    System.out.print("Enter receiver wallet name: ");
                    String receiverName = sc.nextLine();

                    System.out.print("Enter amount: ");
                    float amount = sc.nextFloat();

                    System.out.print("Enter fee: ");
                    double fee = sc.nextDouble();
                    sc.nextLine(); // 消耗換行符號

                    System.out.print("Enter message: ");
                    String mes = sc.nextLine();

                    // 4. 查詢Billy的餘額
                    // why to base64? 因為字串裡面可能有特殊字元，你直接用string送可能會導致程式碼誤判。
                    String balanceRequest = "getBalance, " + nycu.tools.converter.stringToBase64(sWallet.getAccount());

                    output.write(balanceRequest);
                    output.newLine(); // 因為server是用readline來讀，所以換行很重要
                    output.flush(); // 確保資料有送出去
                    
                    // 5. 讀取Server的回應
                    String balanceResponse = input.readLine();
                    String balanceString = nycu.tools.converter.base64ToString(balanceResponse);
                    double balance = Double.parseDouble(balanceString);

                    nycu.tools.io.outln("Sender Balance: " + balance);

                    // 6. 建立交易(sender 轉帳給 receiver)
                    nycu.types.Wallet rWallet = new nycu.types.Wallet(receiverName);

                    nycu.types.Transaction transaction = new nycu.types.Transaction();
                    transaction.setSender(sWallet.getAccount());
                    transaction.setReceiver(rWallet.getAccount());
                    transaction.setAmount(amount);
                    transaction.setFee(fee);
                    transaction.setMessage(mes);
                    transaction.setTimestamp(nycu.tools.instantMaker.getNowLong());
                    
                    // 7. 用Billy的私章去簽署這筆交易
                    transaction.setSignature(
                        sWallet.sign(transaction.toBase64WithContentOnly())
                    );

                    nycu.tools.io.outln("Transaction created: " + transaction.toString());

                    // 8. 將交易發給Server
                    String transactionRequest = "doTransact, " + nycu.tools.converter.stringToBase64(transaction.toBase64());
                    output.write(transactionRequest);
                    output.newLine();
                    output.flush();

                    // 9. 讀取Server的回應
                    String transactionResponse = input.readLine();
                    String resultString = nycu.tools.converter.base64ToString(transactionResponse);
                    if (resultString.equals("Ok")) {
                        nycu.tools.io.outln("================================================");
                        nycu.tools.io.outln("Transaction accepted by Server.!!!");
                        nycu.tools.io.outln("================================================");
                    }
                    else {
                        nycu.tools.io.outln("================================================");
                        nycu.tools.io.outln("Transaction rejected by Server. :(");
                        nycu.tools.io.outln("================================================");
                    }
                }
                else if (choice == 3) {
                    try{
                        String historyRequest = "getHistory, " + nycu.tools.converter.stringToBase64(sWallet.getAccount());
                        output.write(historyRequest);
                        output.newLine();
                        output.flush();

                        String historyResponse = input.readLine();
                        String historyString = nycu.tools.converter.base64ToString(historyResponse);
                        nycu.tools.io.outln("\n" + historyString + "\n");
                    } catch(Exception e) {
                        nycu.tools.io.errln("Error fetching transaction history.");
                        e.printStackTrace();
                    }
                } 
                else if (choice == 4) {
                    // 離開
                    nycu.tools.io.outln("Goodbye!");
                    break;
                } else {
                    nycu.tools.io.errln("Invalid choice! Please try again.\n");
                }

            }
            // 10. 關閉所有資源
            input.close();
            output.close();
            socket.close();
            sc.close();
            nycu.tools.io.outln("Connection closed.");

        } catch(Exception e) {
            nycu.tools.io.errln("Cannot connect to Server.");
            e.printStackTrace();
        }
    }
}