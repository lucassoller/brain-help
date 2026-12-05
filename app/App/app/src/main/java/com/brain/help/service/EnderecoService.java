package com.brain.help.service;


import com.brain.help.model.dto.endereco.EnderecoDTO;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface EnderecoService {

    @GET("endereco/buscar/todos")
    Call<List<EnderecoDTO>> buscarTodosEnderecos();

    @GET("endereco/buscar/todos/usuario")
    Call<List<EnderecoDTO>> buscarTodosEnderecosDoUsuario();

    @GET("endereco/buscar/{id}")
    Call<EnderecoDTO> buscarEnderecoPorId(@Path("id") Long id);

    @POST("endereco/cadastrar")
    Call<Void> cadastrarEndereco(@Body EnderecoDTO enderecoDTO);

    @PUT("endereco/editar")
    Call<Void> editarEndereco(@Body EnderecoDTO enderecoDTO);

    @DELETE("endereco/deletar/{id}")
    Call<Void> deletarEndereco(@Path("id") Long id);
}
