import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ServerStore {

  private List<ClientData> clients;
  private static ServerStore instance = null;

  private ServerStore() {
    this.clients = new ArrayList<>();
  }

  public static ServerStore getInstance() {
    if (instance == null) {
      instance = new ServerStore();
    }
    return instance;
  }

  private void saveBackup() {
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    String timestamp = LocalDateTime.now().format(dtf);
    String filename = "backup_" + timestamp + ".csv";

    try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
      for (ClientData c : clients) {
        writer.println(c.toString());
      }

      System.out.println("Backup created: " + filename);
    } catch (IOException e) {
      System.err.println("Error saving backup: " + e.getMessage());
    }
  }

  public synchronized boolean addClient(ClientData client) {
    if (clients.contains(client)) return false;
    clients.add(client);

    if (clients.size() % 3 == 0) saveBackup();
    return true;
  }

  public synchronized ClientData getClient(String username) {
    for (ClientData c : clients) {
      if (c.getUsername().equals(username)) {
        return c;
      }
    }
    return null;
  }
}
