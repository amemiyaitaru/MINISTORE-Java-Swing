package DTO;

public class AccountDTO {
    // ------Attributes------
    private int id;
    private String username;
    private String password;
    private String full_name;
    private String role;
    private int status;
    private String email;

    // ------Constructors------
    // Empty
    public AccountDTO(){

    }

    // Full
    public AccountDTO(int id, String username, String password, String full_name, String role, int status, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.full_name = full_name;
        this.role = role;
        this.status = status;
        this.email = email;
    }

    // Without ID (for adding accounts)
    public AccountDTO(String username, String password, String full_name, String role, int status, String email) {
        this.username = username;
        this.password = password;
        this.full_name = full_name;
        this.role = role;
        this.status = status;
        this.email = email;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Debug
    @Override
    public String toString() {
        return full_name + " (" + role + ")";
    }

}
