package entity;

import java.sql.Timestamp;

/**
 * Entity class representing a User database record.
 */
public class User {

    private int id;
    private String fullName;
    private String email;
    private String mobile;
    private String college;
    private String passwordHash;
    private Timestamp createdAt;

    /**
     * Default constructor.
     */
    public User() {}

    /**
     * Constructor for creating new registration profiles (no ID or Timestamp).
     */
    public User(String fullName, String email, String mobile, String college, String passwordHash) {
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
        this.college = college;
        this.passwordHash = passwordHash;
    }

    /**
     * Full parameterized constructor for database mappings.
     */
    public User(int id, String fullName, String email, String mobile, String college, String passwordHash, Timestamp createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
        this.college = college;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", mobile='" + mobile + '\'' +
                ", college='" + college + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
