package com.brain.help.service;

import com.brain.help.model.dto.medicamento.MedicamentoDTO;
import com.brain.help.model.dto.medicamento.MedicamentoResponseDTO;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MedicamentoService {

    @POST("medicamentos/cadastrar")
    Call<MedicamentoResponseDTO> cadastrarMedicamento(@Body MedicamentoDTO medicamento);

    @GET("medicamentos/buscar/todos")
    Call<List<MedicamentoResponseDTO>> buscarTodosMedicamentos();

    @GET("medicamentos/buscar/{id}")
    Call<MedicamentoResponseDTO> buscarMedicamentoPorId(@Path("id") Long id);

    @GET("medicamentos/buscar")
    Call<List<MedicamentoResponseDTO>> buscarPorNome(@Query("termo") String termo);

    @PUT("medicamentos/editar/{id}")
    Call<MedicamentoResponseDTO> editarMedicamento(@Path("id") Long id, @Body MedicamentoDTO medicamento);

    @DELETE("medicamentos/deletar/{id}")
    Call<Void> deletarMedicamento(@Path("id") Long id);
}