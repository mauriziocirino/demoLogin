package model;

public class User {

    private int id;
    private String user;
    private String pass;
    private String email;
    private String ruolo;

    public User() {
        this.ruolo = "user";
    }

    public User(String user, String pass) {
        this.user = user;
        this.pass = pass;
        this.ruolo = "user";
    }

    public User(String user, String pass, String email, String ruolo) {
        this.user = user;
        this.pass = pass;
        this.email = email;
        this.ruolo = (ruolo != null && !ruolo.trim().isEmpty()) ? ruolo : "user";
    }

    public User(int id, String user, String pass, String email, String ruolo) {
        this.id = id;
        this.user = user;
        this.pass = pass;
        this.email = email;
        this.ruolo = (ruolo != null && !ruolo.trim().isEmpty()) ? ruolo : "user";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getUsername() {
        return user;
    }

    public void setUsername(String username) {
        this.user = username;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getPassword() {
        return pass;
    }

    public void setPassword(String password) {
        this.pass = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRuolo() {
        return ruolo;
    }

    public void setRuolo(String ruolo) {
        this.ruolo = ruolo;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", user='" + user + '\'' +
                ", email='" + email + '\'' +
                ", ruolo='" + ruolo + '\'' +
                '}';
    }
}
