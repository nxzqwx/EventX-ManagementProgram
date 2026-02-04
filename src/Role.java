public class Role {
    private String roleType;

    public Role() {
        roleType = "attendee";
    }

    public Role(String roleType) {
        this.roleType = roleType;
    }

    public String getRoleType() {
        return roleType;
    }

    public void setRoleType(String roleType) {
        this.roleType = roleType;
    }

    public boolean insertRole(EventXdatabase db, String type) {
        return db.insertRole(type);
    }
}