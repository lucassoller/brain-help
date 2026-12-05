package com.brain.help.service;

import com.brain.help.model.Musica;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface MusicaService {

    @GET("musica/buscar/todos")
    Call<List<Musica>> buscarTodasMusicas();

    @GET("musica/buscar/todos/usuario")
    Call<List<Musica>> buscarTodasMusicasDoUsuario();

    @GET("musica/buscar/{id}")
    Call<Musica> buscarMusicaPorId(@Path("id") Long id);

    @POST("musica/cadastrar")
    Call<Void> cadastrarMusica(@Body Musica musica);

    @PUT("musica/editar")
    Call<Void> editarMusica(@Body Musica musica);

    @DELETE("musica/deletar/{id}")
    Call<Void> deletarMusica(@Path("id") Long id);
}