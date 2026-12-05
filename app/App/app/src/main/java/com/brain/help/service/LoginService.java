package com.brain.help.service;

import com.brain.help.model.dto.login.LoginRequestDTO;
import com.brain.help.model.dto.login.LoginResponseDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface LoginService {

    @POST("public/login/dependente")
    Call<LoginResponseDTO> logarDependente(@Body LoginRequestDTO loginDTO);
}
