package org.example.kurskino.models;

public class User {
    private Integer id;
    private String login;
    private Integer idRole;

    public User(Integer id, String login, Integer idRole){
        this.id = id;
        this.login = login;
        this.idRole = idRole;
    }

    public void setDefalt(){
        this.id = 0;
        this.login = "";
        this.idRole = 0;
    }

    public String getLogin() {
        return login;
    }

    public Integer getIdRole() {
        return idRole;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setIdRole(Integer idRole) {
        this.idRole = idRole;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
