package com.brain.help.service;


import com.brain.help.model.EnderecoDTO;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface EnderecoService {

    @GET("endereco/buscar/todos")
    Call<List<EnderecoDTO>> buscarTodosEnderecos(@Header("Authorization") String token);

    @GET("endereco/buscar/todos/usuario")
    Call<List<EnderecoDTO>> buscarTodosEnderecosDoUsuario(@Header("Authorization") String token);

    @GET("endereco/buscar/{ID}")
    Call<EnderecoDTO> buscarEnderecoPorId(@Header("Authorization") String token, @Path("ID") Integer codEndereco);

    @POST("endereco/cadastrar")
    Call<Void> cadastrarEndereco(@Header("Authorization") String token, @Body EnderecoDTO enderecoDTO);

    @PUT("endereco/editar")
    Call<Void> editarEndereco(@Header("Authorization") String token, @Body EnderecoDTO enderecoDTO);

    @DELETE("endereco/deletar/{ID}")
    Call<Void> deletarEndereco(@Header("Authorization") String token, @Path("ID") Integer codEndereco);
}
