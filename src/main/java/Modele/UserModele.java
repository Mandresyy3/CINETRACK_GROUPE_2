package Modele;

public class UserModele {
    private String userName;
    private String mp;
    private Role role;
    private int id;

    public UserModele(String userName, String mp, Role role) {
        this.userName = userName;
        this.mp = mp;
        this.role = role;
    }

    public UserModele(String userName, String mp, Role role, int id) {
        this.userName = userName;
        this.mp = mp;
        this.role = role;
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public String getMp() {
        return mp;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isGestionnaire() {
        return role == Role.GESTIONNAIRE;
    }

    public int getId() {
        return id;
    }
}