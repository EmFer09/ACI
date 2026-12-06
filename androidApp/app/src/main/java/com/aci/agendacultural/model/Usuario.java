package com.aci.agendacultural.model;

public class Usuario {

    private Integer userId;
    private String userName;
    private String email;
    private String contrasenyaHash;


    public Usuario(){

    }

    public Usuario (Integer userId, String userName, String email, String contrasenyaHash){
        this.userId = userId;
        this.userName = userName;
        this.email = email ;
        this.contrasenyaHash = contrasenyaHash;
    }
    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasenyaHash() {
        return contrasenyaHash;
    }

    public void setContrasenyaHash(String contrasenyaHash) {
        this.contrasenyaHash = contrasenyaHash;
    }

}
