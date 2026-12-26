
package org.example.chat.model;

public class ChatUser {

    private long userId;
    private String username;
    private String fullName;
    private String role;
    private String maSv;

    public ChatUser(long userId, String username,
                    String fullName, String role, String maSv) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.maSv = maSv;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public String getMaSv() {
        return maSv;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
