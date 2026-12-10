package com.brain.help.service;

import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.model.dto.endereco.EnderecoResponseDTO;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface EnderecoService {

    @GET("enderecos/buscar/todos")
    Call<List<EnderecoResponseDTO>> buscarTodosEnderecosDoUsuario();

    @GET("enderecos/buscar/{id}")
    Call<EnderecoResponseDTO> buscarEnderecoPorId(@Path("id") Long id);

    @GET("enderecos/buscar")
    Call<List<EnderecoResponseDTO>> buscarPorTitulo(@Query("termo") String termo);

    @POST("enderecos/cadastrar")
    Call<EnderecoResponseDTO> cadastrarEndereco(@Body EnderecoDTO enderecoDTO);

    @PUT("enderecos/editar/{id}")
    Call<EnderecoResponseDTO> editarEndereco(@Path("id") Long id, @Body EnderecoDTO enderecoDTO);

    @DELETE("enderecos/deletar/{id}")
    Call<Void> deletarEndereco(@Path("id") Long id);
}