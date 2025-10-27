package libraryapp.model;

import java.io.Serializable;
import java.util.UUID;

public class Member implements Serializable {
    private String id;
    private String name;
    private String phone;

    public Member(String name, String phone) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    @Override
    public String toString() { return name + " (" + phone + ")"; }
}
