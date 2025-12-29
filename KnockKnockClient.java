import java.io.*;
import java.net.*;

public class KnockKnockClient {

  public static void main(String[] args) throws IOException {
    BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));

    System.out.println("--- Universal Client Started ---");

    while (true) {
      System.out.println("\n------------------------------------------------");
      System.out.println("Please choose a service:");
      System.out.println(" [1] Knock Knock Jokes (Port 4444)");
      System.out.println(" [2] Registration System (Port 4445)");
      System.out.println(" [3] Quit");
      System.out.println("------------------------------------------------");
      System.out.print("Your choice: ");

      String choice = stdIn.readLine();
      int currentPort = 0;

      if (choice == null || choice.equalsIgnoreCase("3")) {
        System.out.println("Goodbye!");
        break;
      } else if (choice.equals("1")) {
        currentPort = 4444;
      } else if (choice.equals("2")) {
        currentPort = 4445;
      } else {
        System.out.println("Invalid choice. Please try again.");
        continue;
      }

      Socket socket = null;
      PrintWriter out = null;
      BufferedReader in = null;

      try {
        socket = new Socket("127.0.0.1", currentPort);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
      } catch (UnknownHostException e) {
        System.err.println("Don't know about host.");
        System.exit(1);
      } catch (IOException e) {
        System.err.println(
          "Couldn't get I/O for the connection. Is the server running?"
        );
        continue;
      }

      String fromServer;
      String fromUser;

      while ((fromServer = in.readLine()) != null) {
        System.out.println("Server: " + fromServer.replace("###", "\n"));

        if (
          fromServer.equals("Bye.") ||
          fromServer.equals("Registration complete.") ||
          fromServer.contains("has been updated")
        ) {
          break;
        }

        fromUser = stdIn.readLine();
        if (fromUser != null) {
          out.println(fromUser);
        }
      }

      out.close();
      in.close();
      socket.close();
    }

    stdIn.close();
  }
}
