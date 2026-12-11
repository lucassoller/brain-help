package com.brain.help.service;

import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.dto.login.LoginRequestDTO;
import com.brain.help.model.dto.login.LoginResponseDTO;
import com.brain.help.model.dto.senha.RecuperarSenhaDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthService {

    @POST("public/login/dependente")
    Call<LoginResponseDTO> logar(@Body LoginRequestDTO loginDTO);

    @POST("public/cadastrar/dependente")
    Call<Void> cadastrar(@Body DependenteDTO dependenteDTO);

    @POST("public/recuperar-senha/dependente")
    Call<Void> recuperarSenhaDependente(@Body RecuperarSenhaDTO dto);
}
