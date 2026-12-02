package com.example.help.service;

import com.example.help.model.dto.LoginRequestDto;
import com.example.help.model.dto.LoginResponseDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface LoginService {

    @POST("public/login/diagnosticado")
    Call<LoginResponseDto> logarDiagnosticado(@Body LoginRequestDto loginDto);
}
