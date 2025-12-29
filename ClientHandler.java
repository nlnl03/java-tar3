import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

  private Socket clientSocket;
  private Object protocol;

  public ClientHandler(Socket socket, Object protocol) {
    this.clientSocket = socket;
    this.protocol = protocol;
  }

  @Override
  public void run() {
    try (
      PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
      BufferedReader in = new BufferedReader(
        new InputStreamReader(clientSocket.getInputStream())
      );
    ) {
      String inputLine, outputLine;

      
      if (protocol instanceof KnockKnockProtocol) {
        outputLine = ((KnockKnockProtocol) protocol).processInput(null);
      } else {
        outputLine = ((RuppinRegistrationProtocol) protocol).processInput(null);
      }
      out.println(outputLine);

      
      while ((inputLine = in.readLine()) != null) {
        if (protocol instanceof KnockKnockProtocol) {
          outputLine = ((KnockKnockProtocol) protocol).processInput(inputLine);
        } else {
          outputLine = ((RuppinRegistrationProtocol) protocol).processInput(
              inputLine
            );
        }

        out.println(outputLine);

        if (
          outputLine.equals("Bye.") ||
          outputLine.equals("Registration complete.") ||
          outputLine.contains("have been updated")
        ) {
          break;
        }
      }
    } catch (IOException e) {
      System.err.println("Error handling client: " + e.getMessage());
    } finally {
      try {
        clientSocket.close();
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
  }
}
