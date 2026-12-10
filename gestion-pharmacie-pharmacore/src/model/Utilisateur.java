package model;

public class Utilisateur {
    private int idUser;
    private String login;
    private String password;
    private String role;

    public Utilisateur(int idUser, String login, String password, String role) {
        this.idUser = idUser;
        this.login = login;
        this.password = password;
        this.role = role;
    }
    public int getIdUser() { return idUser; }
    public String getLogin() { return login; }
    public String getRole() { return role; }
}