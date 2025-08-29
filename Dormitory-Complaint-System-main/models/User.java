package models;

public class User {
    private int userId;
    private String name;
    private String email;
    private String role;
    private String password;
    private String phone;
    private int dormId;
    private String roomNo;


    // Default constructor
    public User() {
        // Optionally initialize fields with default values
        this.userId = 0;
        this.name = "";
        this.email = "";
        this.role = "";
        this.password = "";
        this.phone = "";
        this.dormId = 0;
        this.roomNo = "";
    }

    public User(int userId, String name, String email, String role, String password, String phone, int dormId, String roomNo) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.password = password;
        this.phone = phone;
        this.dormId = dormId;
        this.roomNo = roomNo;
    }

    public User(String name, String email, String role, String password, String phone, int dormId, String roomNo) {
        this(-1, name, email, role, password, phone, dormId, roomNo);
    }

    // Getters and Setters

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getDormId() { return dormId; }
    public void setDormId(int dormId) { this.dormId = dormId; }

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
}
