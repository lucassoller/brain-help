package com.brain.help.service;

import java.util.List;
import com.brain.help.model.dto.desempenho.DesempenhoDTO;
import com.brain.help.model.dto.desempenho.DesempenhoResponseDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface DesempenhoService {

    @GET("desempenhos/buscar/todos")
    Call<List<DesempenhoResponseDTO>> buscarTodosDesempenhosDoUsuario();

    @POST("desempenhos/cadastrar")
    Call<Void> cadastrarDesempenho(@Body DesempenhoDTO desempenhoDTO);
}