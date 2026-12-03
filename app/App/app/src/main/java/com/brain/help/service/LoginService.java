package com.brain.help.service;

import com.brain.help.model.dto.LoginRequestDto;
import com.brain.help.model.dto.LoginResponseDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface LoginService {

    @POST("public/login/dependente")
    Call<LoginResponseDto> logarDependente(@Body LoginRequestDto loginDto);
}
