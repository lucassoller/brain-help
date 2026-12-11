package com.brain.help.model.dto.senha;

public class RecuperarSenhaDTO {
    private String email;

    public RecuperarSenhaDTO() {
    }

    public RecuperarSenhaDTO(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}