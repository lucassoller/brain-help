package com.brain.help.service;

import com.brain.help.model.dto.fotografia.FotografiaDTO;
import com.brain.help.model.dto.fotografia.FotografiaResponseDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface FotografiaService {

    @GET("fotografias/buscar/todas")
    Call<List<FotografiaResponseDTO>> buscarTodasFotografias();

    @GET("fotografias/buscar/{id}")
    Call<FotografiaResponseDTO> buscarFotografiaPorId(@Path("id") Long id);

    @POST("fotografias/cadastrar")
    Call<Void> cadastrarFotografia(@Body FotografiaDTO fotografiaDTO);

    @PUT("fotografias/editar/{id}")
    Call<Void> editarFotografia(@Path("id") Long id, @Body FotografiaDTO fotografiaDTO);

    @DELETE("fotografias/deletar/{id}")
    Call<Void> deletarFotografia(@Path("id") Long id);
}