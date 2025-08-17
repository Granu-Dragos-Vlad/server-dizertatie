package com.example.springserver.repository.entity;

public class ResetPassDTO {

    private String email;
    private String password;

    public ResetPassDTO(){};

    public ResetPassDTO(String email, String newpass)
    {
        this.email=email;
        this.password=newpass;
    }


    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
