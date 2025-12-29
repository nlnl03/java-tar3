public class ClientData {

  private String username;
  private String password;
  private String academicStatus;
  private int seniorityLevel;

  public ClientData(
    String username,
    String password,
    String academicStatus,
    int seniorityLevel
  ) {
    this.username = username;
    this.password = password;
    this.academicStatus = academicStatus;
    this.seniorityLevel = seniorityLevel;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public String getAcademicStatus() {
    return academicStatus;
  }

  public int getSeniorityLevel() {
    return seniorityLevel;
  }

  public void setAcademicStatus(String academicStatus) {
    if (academicStatus == null || academicStatus.isEmpty()) {
      throw new IllegalArgumentException(
        "Academic status cannot be null or empty"
      );
    }
    this.academicStatus = academicStatus;
  }

  public boolean setPassword(String newPassword) {
    if (newPassword == null) return false;
    if (newPassword.length() < 9) return false;
    if (!newPassword.matches(".*[A-Z].*")) return false;
    if (!newPassword.matches(".*[a-z].*")) return false;
    if (!newPassword.matches(".*[0-9].*")) return false;

    this.password = newPassword;
    return true;
  }

  public void setSeniorityLevel(int seniorityLevel) {
    this.seniorityLevel = seniorityLevel;
  }

  public void setUsername(String username) {
    if (username == null || username.isEmpty()) {
      throw new IllegalArgumentException("Username cannot be null or empty");
    }
    this.username = username;
  }

  public String toString() {
    return (
      username + "," + password + "," + academicStatus + "," + seniorityLevel
    );
  }

  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    ClientData other = (ClientData) obj;
    return username.equals(other.username);
  }
}
