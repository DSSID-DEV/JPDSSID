package com.dssid.dev.config.database;

public class Database {
    private String name;
    private String host;
    private Credencials credencials;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Credencials getCredencials() {
        return credencials;
    }

    public void setCredencials(Credencials credencials) {
        this.credencials = credencials;
    }
}