package com.brain.help.service;

import com.brain.help.model.dto.tarefa.TarefaDTO;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface TarefaService {

    @POST("tarefas/cadastrar")
    Call<TarefaResponseDTO> cadastrarTarefa(@Body TarefaDTO tarefaDTO);

    @GET("tarefas/buscar/todas")
    Call<List<TarefaResponseDTO>> buscarTodasTarefas();

    @GET("tarefas/buscar/{id}")
    Call<TarefaResponseDTO> buscarTarefaPorId(@Path("id") Long id);

    @PUT("tarefas/editar/{id}")
    Call<TarefaResponseDTO> editarTarefa(@Path("id") Long id, @Body TarefaDTO tarefaDTO);

    @PATCH("tarefas/finalizar/{id}")
    Call<TarefaResponseDTO> finalizarTarefa(@Path("id") Long id);

    @PATCH("tarefas/reabrir/{id}")
    Call<TarefaResponseDTO> reabrirTarefa(@Path("id") Long id);

    @DELETE("tarefas/deletar/{id}")
    Call<Void> deletarTarefa(@Path("id") Long id);
}