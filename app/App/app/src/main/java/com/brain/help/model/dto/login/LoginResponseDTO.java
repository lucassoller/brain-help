package com.brain.help.model.dto.login;

public class LoginResponseDTO {

    private String email;
    private String token;
    private Long id;
    private String nome;
    private String role;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LoginResponseDTO(String email, String token, Long id, String nome, String role) {
        this.email = email;
        this.token = token;
        this.id = id;
        this.nome = nome;
        this.role = role;
    }

    public LoginResponseDTO() {
        super();
        // TODO Auto-generated constructor stub
    }
}
