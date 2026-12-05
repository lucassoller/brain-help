package com.brain.help.service;

import com.brain.help.model.Fotografia;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface FotografiaService {

    @GET("fotografia/buscar/todos")
    Call<List<Fotografia>> buscarTodasFotografias();

    @GET("fotografia/buscar/todos/usuario")
    Call<List<Fotografia>> buscarTodasFotografiasDoUsuario();

    @GET("fotografia/buscar/{id}")
    Call<Fotografia> buscarFotografiaPorId(@Path("id") Long id);

    @POST("fotografia/cadastrar")
    Call<Void> cadastrarFotografia(@Body Fotografia fotografia);

    @PUT("fotografia/editar")
    Call<Void> editarFotografia(@Body Fotografia fotografia);

    @DELETE("fotografia/deletar/{id}")
    Call<Void> deletarFotografia(@Path("id") Long id);
}
