package com.brain.help.service;

import com.brain.help.model.dto.tarefa.TarefaDTO;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface TarefaService {

    @POST("tarefas/cadastrar")
    Call<TarefaResponseDTO> cadastrarTarefa(@Body TarefaDTO tarefaDTO);

    @GET("tarefas/buscar/todas")
    Call<List<TarefaResponseDTO>> buscarTodasTarefas();

    @GET("tarefas/buscar/{id}")
    Call<TarefaResponseDTO> buscarTarefaPorId(@Path("id") Long id);

    @GET("tarefas/buscar")
    Call<List<TarefaResponseDTO>> buscarPorTarefa(@Query("termo") String termo);

    @PUT("tarefas/editar/{id}")
    Call<TarefaResponseDTO> editarTarefa(@Path("id") Long id, @Body TarefaDTO tarefaDTO);

    @PATCH("tarefas/finalizar/{id}")
    Call<TarefaResponseDTO> finalizarTarefa(@Path("id") Long id);

    @PATCH("tarefas/reabrir/{id}")
    Call<TarefaResponseDTO> reabrirTarefa(@Path("id") Long id);

    @DELETE("tarefas/deletar/{id}")
    Call<Void> deletarTarefa(@Path("id") Long id);
}