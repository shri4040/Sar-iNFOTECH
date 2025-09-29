package sar.hrservice.job.model;

public class Login {
    
    private String usernameOrEmail;
    private String password;
    private Role role;  // Added role field

    public Login() {
    }

    public Login(String usernameOrEmail, String password, Role role) {
        this.usernameOrEmail = usernameOrEmail;
        this.password = password;
        this.role = role;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {   // ✅ Getter for role
        return role;
    }

    public void setRole(Role role) {  // ✅ Setter for role
        this.role = role;
    }

    @Override
    public String toString() {
        return "Login [usernameOrEmail=" + usernameOrEmail + ", password=" + password + ", role=" + role + "]";
    }
}
