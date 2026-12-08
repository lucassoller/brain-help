package com.brain.help.service;

import com.brain.help.model.dto.musica.MusicaDTO;
import com.brain.help.model.dto.musica.MusicaResponseDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MusicaService {

    @POST("musicas/cadastrar")
    Call<MusicaResponseDTO> cadastrarMusica(@Body MusicaDTO musicaDTO);

    @GET("musicas/buscar/todas")
    Call<List<MusicaResponseDTO>> buscarTodasMusicas();

    @GET("musicas/buscar/{id}")
    Call<MusicaResponseDTO> buscarMusicaPorId(@Path("id") Long id);

    @GET("musicas/buscar")
    Call<List<MusicaResponseDTO>> buscarPorNomeOuCantor(@Query("termo") String termo);

    @PUT("musicas/editar/{id}")
    Call<MusicaResponseDTO> editarMusica(@Path("id") Long id, @Body MusicaDTO musicaDTO);

    @DELETE("musicas/deletar/{id}")
    Call<Void> deletarMusica(@Path("id") Long id);
}