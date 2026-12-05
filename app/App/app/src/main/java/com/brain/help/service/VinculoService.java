package com.brain.help.service;

import com.brain.help.model.Vinculo;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface VinculoService {

    @GET("vinculo/buscar/todos")
    Call<List<Vinculo>> buscarTodosVinculos();

    @GET("vinculo/buscar/todos/usuario")
    Call<List<Vinculo>> buscarTodosVinculosDoUsuario();

    @GET("vinculo/buscar/{id}")
    Call<Vinculo> buscarVinculoPorId(@Path("id") Long id);

    @POST("vinculo/cadastrar")
    Call<Void> cadastrarVinculo(@Body Vinculo vinculo);

    @PUT("vinculo/editar")
    Call<Void> editarVinculo(@Body Vinculo vinculo);

    @DELETE("vinculo/deletar/{id}")
    Call<Void> deletarVinculo(@Path("id") Long id);
}