package model;

public class Client {
    private int idClient;
    private String nomClient;
    private String telClient;

    public Client() {}

    public Client(int idClient, String nomClient, String telClient) {
        this.idClient = idClient;
        this.nomClient = nomClient;
        this.telClient = telClient;
    }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
    public String getTelClient() { return telClient; }
    public void setTelClient(String telClient) { this.telClient = telClient; }

    @Override
    public String toString() {
        return nomClient + " (" + telClient + ")";
    }
}