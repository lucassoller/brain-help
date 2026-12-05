package com.brain.help.service;

import com.brain.help.model.Medicamento;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface MedicamentoService {

    @GET("medicamento/buscar/todos")
    Call<List<Medicamento>> buscarTodosMedicamentos();

    @GET("medicamento/buscar/todos/usuario")
    Call<List<Medicamento>> buscarTodosMedicamentosDoUsuario();

    @GET("medicamento/buscar/{id}")
    Call<Medicamento> buscarMedicamentoPorId(@Path("id") Long id);

    @POST("medicamento/cadastrar")
    Call<Void> cadastrarMedicamento(@Body Medicamento medicamento);

    @PUT("medicamento/editar")
    Call<Void> editarMedicamento(@Body Medicamento medicamento);

    @DELETE("medicamento/deletar/{id}")
    Call<Void> deletarMedicamento(@Path("id") Long id);
}
