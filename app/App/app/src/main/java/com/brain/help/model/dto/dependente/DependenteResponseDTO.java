package com.brain.help.model.dto.dependente;

import com.brain.help.model.dto.endereco.EnderecoResponseDTO;
import com.brain.help.model.enumerated.EstagioAlzheimer;
import com.brain.help.model.enumerated.Sexo;
import java.io.Serializable;

public class DependenteResponseDTO implements Serializable {

    private Integer id;
    private String nome;
    private String sobrenome;
    private String email;
    private String telefone;
    private String senha;
    private String confirmarSenha;
    private String dataNascimento;
    private String dataDiagnostico;
    private Sexo sexo;
    private EstagioAlzheimer estagioAlzheimer;
    private String foto;
    private String chaveSeguranca;

    private EnderecoResponseDTO endereco;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public String getDataDiagnostico() {
        return dataDiagnostico;
    }

    public void setDataDiagnostico(String dataDiagnostico) {
        this.dataDiagnostico = dataDiagnostico;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public void setSobrenome(String sobrenome) {
        this.sobrenome = sobrenome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getConfirmarSenha() {
        return confirmarSenha;
    }

    public void setConfirmarSenha(String confirmarSenha) {
        this.confirmarSenha = confirmarSenha;
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(String dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public EstagioAlzheimer getEstagioAlzheimer() {
        return estagioAlzheimer;
    }

    public void setEstagioAlzheimer(EstagioAlzheimer estagioAlzheimer) {
        this.estagioAlzheimer = estagioAlzheimer;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getChaveSeguranca() {
        return chaveSeguranca;
    }

    public void setChaveSeguranca(String chaveSeguranca) {
        this.chaveSeguranca = chaveSeguranca;
    }

    public EnderecoResponseDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoResponseDTO endereco) {
        this.endereco = endereco;
    }

    public DependenteResponseDTO(Integer id, String nome, String sobrenome, String email, String telefone, String senha, String confirmarSenha, String dataNascimento, String dataDiagnostico, Sexo sexo, EstagioAlzheimer estagioAlzheimer, String foto, String chaveSeguranca, EnderecoResponseDTO endereco) {
        this.id = id;
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.email = email;
        this.telefone = telefone;
        this.senha = senha;
        this.confirmarSenha = confirmarSenha;
        this.dataNascimento = dataNascimento;
        this.dataDiagnostico = dataDiagnostico;
        this.sexo = sexo;
        this.estagioAlzheimer = estagioAlzheimer;
        this.foto = foto;
        this.chaveSeguranca = chaveSeguranca;
        this.endereco = endereco;
    }

    public DependenteResponseDTO() {
    }
}
