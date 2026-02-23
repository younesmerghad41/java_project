package common;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Role { ADMIN, STANDARD }

    private final String username;
    private String password;   // In production: hashed
    private String name;
    private String address;
    private String email;
    private String phone;
    private Role role;

    public User(String username, String password, String name, String address,
                String email, String phone, Role role) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public boolean checkPassword(String pwd) { return this.password.equals(pwd); }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }

    @Override
    public String toString() {
        return String.format("User{%s, role=%s, email=%s}", username, role, email);
    }
}
