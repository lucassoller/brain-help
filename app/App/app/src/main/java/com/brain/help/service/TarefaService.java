package com.brain.help.service;

import com.brain.help.model.Tarefa;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface TarefaService {

    @GET("tarefa/buscar/todos")
    Call<List<Tarefa>> buscarTodasTarefas();

    @GET("tarefa/buscar/{id}")
    Call<Tarefa> buscarTarefaPorId(@Path("id") Long id);

    @POST("tarefa/cadastrar")
    Call<Void> cadastrarTarefa(@Body Tarefa tarefa);

    @PUT("tarefa/editar")
    Call<Void> editarTarefa(@Body Tarefa tarefa);

    @DELETE("tarefa/deletar/{id}")
    Call<Void> deletarTarefa(@Path("id") Long id);
}
