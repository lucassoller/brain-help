package com.brain.help.service;

import com.brain.help.model.dto.fotografia.FotografiaDTO;
import com.brain.help.model.dto.fotografia.FotografiaResponseDTO;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface FotografiaService {

    @GET("fotografias/buscar/todas")
    Call<List<FotografiaResponseDTO>> buscarTodasFotografias();

    @GET("fotografias/buscar/{id}")
    Call<FotografiaResponseDTO> buscarFotografiaPorId(@Path("id") Long id);

    @GET("fotografias/buscar")
    Call<List<FotografiaResponseDTO>> buscarPorLugar(@Query("termo") String termo);

    @POST("fotografias/cadastrar")
    Call<Void> cadastrarFotografia(@Body FotografiaDTO fotografiaDTO);

    @PUT("fotografias/editar/{id}")
    Call<Void> editarFotografia(@Path("id") Long id, @Body FotografiaDTO fotografiaDTO);

    @DELETE("fotografias/deletar/{id}")
    Call<Void> deletarFotografia(@Path("id") Long id);
}