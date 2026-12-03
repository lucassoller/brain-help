package com.brain.help.model.dto;

public class LoginRequestDto {

    private String email;
    private String senha;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public LoginRequestDto(String email, String senha) {
        this.email = email;
        this.senha = senha;
    }

    public LoginRequestDto() {
        super();
        // TODO Auto-generated constructor stub
    }
}
