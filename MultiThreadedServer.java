import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MultiThreadedServer {

  public static void main(String[] args) {
    System.out.println("--- Server Started ---");

    new Thread(() -> {
      try (ServerSocket serverSocket = new ServerSocket(4444)) {
        System.out.println("Listening on port 4444 (KnockKnock)...");
        while (true) {
          Socket clientSocket = serverSocket.accept();
          ClientHandler handler = new ClientHandler(
            clientSocket,
            new KnockKnockProtocol()
          );
          new Thread(handler).start();
        }
      } catch (IOException e) {
        e.printStackTrace();
      }
    }).start();

    new Thread(() -> {
      try (ServerSocket serverSocket = new ServerSocket(4445)) {
        System.out.println("Listening on port 4445 (Registration)...");
        while (true) {
          Socket clientSocket = serverSocket.accept();
          ClientHandler handler = new ClientHandler(
            clientSocket,
            new RuppinRegistrationProtocol()
          );
          new Thread(handler).start();
        }
      } catch (IOException e) {
        e.printStackTrace();
      }
    }).start();
  }
}
