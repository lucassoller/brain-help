package com.brain.help.service;

import com.brain.help.model.dto.atividade.Atividade;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface AtividadeService {

    @GET("atividade/buscar/todos")
    Call<List<Atividade>> buscarTodasAtividade();

    @GET("atividade/buscar/{id}")
    Call<Atividade> buscarAtividadePorId(@Path("ID") Long id);

    @POST("atividade/cadastrar")
    Call<Void> cadastrarAtividade(@Body Atividade atividade);

    @PUT("atividade/editar/{id}")
    Call<Void> editarAtividade(@Path("id") Long id, @Body Atividade atividade);

    @DELETE("atividade/deletar/{id}")
    Call<Void> deletarAtividade(@Path("id") Long id);
}