public class RuppinRegistrationProtocol {

  private static final int WAITING = 0;
  private static final int ASK_TO_REGISTER = 1;
  private static final int ASK_USERNAME = 2;
  private static final int ASK_PASSWORD = 3;
  private static final int ASK_STATUS = 4;
  private static final int ASK_YEARS = 5;

  private static final int ASK_TO_UPDATE = 6;
  private static final int ASK_UPDATE_USERNAME = 7;
  private static final int ASK_UPDATE_PASSWORD = 8;
  private static final int ASK_UPDATE_YEARS = 9;

  private static final int FINISHED = 10;

  private int state = WAITING;
  private ClientData currentClient;
  private boolean isRegistration;

  private boolean processingUpdateInput = false;

  public String processInput(String theInput) {
    String theOutput = null;

    switch (state) {
      case WAITING:
        theOutput = "Do you want to register? (yes/no)";
        state = ASK_TO_REGISTER;
        break;
      case ASK_TO_REGISTER:
        if (theInput.equalsIgnoreCase("yes")) {
          isRegistration = true;
          currentClient = new ClientData("", "", "", 0);
          theOutput = "Enter a username:";
          state = ASK_USERNAME;
        } else if (theInput.equalsIgnoreCase("no")) {
          isRegistration = false;
          theOutput = "Username:";
          state = ASK_USERNAME;
        } else {
          theOutput = "Please answer yes or no. Do you want to register?";
        }
        break;
      case ASK_USERNAME:
        ClientData existing = ServerStore.getInstance().getClient(theInput);

        if (isRegistration) {
          if (existing != null) {
            theOutput =
              "User with this name already exists. Please choose a different name:";
          } else {
            currentClient.setUsername(theInput);

            theOutput = "Checking name...###OK. Enter a strong password:";
            state = ASK_PASSWORD;
          }
        } else {
          if (existing == null) {
            theOutput = "Username not found. Please try again:";
          } else {
            currentClient = existing;
            theOutput = "Password:";
            state = ASK_PASSWORD;
          }
        }
        break;
      case ASK_PASSWORD:
        if (isRegistration) {
          boolean isValid = currentClient.setPassword(theInput);
          if (isValid) {
            theOutput =
              "Password accepted.###What is your academic status? (student/teacher/other)";
            state = ASK_STATUS;
          } else {
            theOutput =
              "Password not strong enough (needs 9 chars, a-z, A-Z, 0-9). Try again:";
          }
        } else {
          if (currentClient.getPassword().equals(theInput)) {
            theOutput =
              "Welcome back, " +
              currentClient.getUsername() +
              ".###" +
              "Last time you defined yourself as " +
              currentClient.getAcademicStatus() +
              " for " +
              currentClient.getSeniorityLevel() +
              " years.###" +
              "Do you want to update your information? (yes/no)";
            state = ASK_TO_UPDATE;
          } else {
            theOutput = "Wrong password. Try again:";
          }
        }
        break;
      case ASK_STATUS:
        String status = theInput.toLowerCase();
        if (
          status.equals("student") ||
          status.equals("teacher") ||
          status.equals("other")
        ) {
          currentClient.setAcademicStatus(status);
          theOutput = "How many years have you been at Ruppin?";
          state = ASK_YEARS;
        } else {
          theOutput =
            "Invalid status. Please choose: student, teacher, or other.";
        }
        break;
      case ASK_YEARS:
        try {
          int years = Integer.parseInt(theInput);
          currentClient.setSeniorityLevel(years);

          if (isRegistration) {
            ServerStore.getInstance().addClient(currentClient);
            theOutput = "Registration complete.";
            state = FINISHED;
          } else {
            theOutput =
              "Years of study updated successfully.###Thanks. Your information has been updated.";
            state = FINISHED;
          }
        } catch (NumberFormatException e) {
          theOutput = "Invalid number. Please enter digits only.";
        } catch (IllegalArgumentException e) {
          theOutput = "Value out of range. " + e.getMessage();
        }
        break;
      case ASK_TO_UPDATE:
        if (theInput.equalsIgnoreCase("no")) {
          theOutput = "Bye.";
          state = FINISHED;
        } else if (theInput.equalsIgnoreCase("yes")) {
          theOutput = "Do you want to change your username? (yes/no)";
          state = ASK_UPDATE_USERNAME;
          processingUpdateInput = false;
        } else {
          theOutput = "Please answer yes or no.";
        }
        break;
      case ASK_UPDATE_USERNAME:
        if (!processingUpdateInput) {
          if (theInput.equalsIgnoreCase("yes")) {
            theOutput = "Enter new username:";
            processingUpdateInput = true;
          } else {
            theOutput = "Do you want to change your password? (yes/no)";
            state = ASK_UPDATE_PASSWORD;
          }
        } else {
          ClientData check = ServerStore.getInstance().getClient(theInput);
          if (check != null) {
            theOutput =
              "Name not OK. Username exists. Choose a different name:";
          } else {
            currentClient.setUsername(theInput);
            theOutput =
              "Username updated successfully.###Do you want to change your password? (yes/no)";
            state = ASK_UPDATE_PASSWORD;
            processingUpdateInput = false;
          }
        }
        break;
      case ASK_UPDATE_PASSWORD:
        if (!processingUpdateInput) {
          if (theInput.equalsIgnoreCase("yes")) {
            theOutput = "Enter new password:";
            processingUpdateInput = true;
          } else {
            theOutput = "Do you want to update your years of study? (yes/no)";
            state = ASK_UPDATE_YEARS;
          }
        } else {
          boolean passOk = currentClient.setPassword(theInput);
          if (passOk) {
            theOutput =
              "Password updated successfully.###Do you want to update your years of study? (yes/no)";
            state = ASK_UPDATE_YEARS;
            processingUpdateInput = false;
          } else {
            theOutput = "Password not strong enough. Try again:";
          }
        }
        break;
      case ASK_UPDATE_YEARS:
        if (!processingUpdateInput) {
          if (theInput.equalsIgnoreCase("yes")) {
            theOutput = "Enter number of years:";
            processingUpdateInput = true;
          } else {
            theOutput = "Thanks. Your information has been updated.";
            state = FINISHED;
          }
        } else {
          try {
            int newYears = Integer.parseInt(theInput);
            currentClient.setSeniorityLevel(newYears);
            theOutput =
              "Years of study updated successfully.###Thanks. Your information has been updated.";
            state = FINISHED;
          } catch (NumberFormatException e) {
            theOutput = "Invalid number. Please enter digits only.";
          }
        }
        break;
      case FINISHED:
        theOutput = "Bye.";
        break;
      default:
        theOutput = "Error: Unknown state.";
    }
    return theOutput;
  }
}
