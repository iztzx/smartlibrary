package smartlibrary.entity;

public class Member {
    private int memberId;
    private String name;
    private String phone;
    private String email;
    private String memberType;
    private boolean active;

    public Member(int memberId, String name, String phone, String email, String memberType) {
        this.memberId = memberId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.memberType = memberType;
        this.active = true;
    }

    public Member(int memberId, String name, String phone, String email,
                  String memberType, boolean active) {
        this(memberId, name, phone, email, memberType);
        this.active = active;
    }

    public int getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getMemberType() { return memberType; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setMemberType(String memberType) { this.memberType = memberType; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "MemberID: " + memberId + " | Name: " + name + " | Phone: " + phone
                + " | Email: " + email + " | Type: " + memberType
                + " | Active: " + (active ? "Yes" : "No");
    }
}
