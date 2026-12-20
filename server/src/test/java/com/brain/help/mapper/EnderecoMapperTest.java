package com.brain.help.mapper;

import com.brain.help.dto.endereco.EnderecoConsultorioDTO;
import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.dto.endereco.EnderecoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Endereco;
import com.brain.help.entity.EnderecoConsultorio;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnderecoMapperTest {

    private final EnderecoMapper mapper = new EnderecoMapper();

    @Test
    void deveRetornarNullQuandoDtoOuEntidadeForemNulos() {
        assertNull(mapper.toEntity(null, new Dependente()));
        assertNull(mapper.toDTO(null));
        assertNull(mapper.toConsultorioEntity(null));
        assertNull(mapper.toConsultorioDTO(null));
    }

    @Test
    void deveConverterEnderecoDtoParaEntityComDependente() {
        Dependente dependente = new Dependente();
        dependente.setId(1L);

        EnderecoDTO dto = new EnderecoDTO();
        dto.setTitulo("Casa");
        dto.setLogradouro("Rua das Flores");
        dto.setNumero(123);
        dto.setComplemento("Apto 101");
        dto.setBairro("Centro");
        dto.setCidade("Sapucaia do Sul");
        dto.setEstado("RS");
        dto.setCep("93200-000");
        dto.setFoto("   ");

        Endereco entity = mapper.toEntity(dto, dependente);

        assertNotNull(entity);
        assertSame(dependente, entity.getDependente());
        assertEquals("Casa", entity.getTitulo());
        assertEquals("Rua das Flores", entity.getLogradouro());
        assertEquals(123, entity.getNumero());
        assertEquals("Apto 101", entity.getComplemento());
        assertEquals("Centro", entity.getBairro());
        assertEquals("Sapucaia do Sul", entity.getCidade());
        assertEquals("RS", entity.getEstado());
        assertEquals("93200-000", entity.getCep());
        assertNull(entity.getFoto());
    }

    @Test
    void deveAtualizarEntityPreservandoTituloQuandoDtoForNuloOuEmBranco() {
        Endereco entity = new Endereco();
        entity.setTitulo("Título Original");
        entity.setFoto("foto-antiga");

        EnderecoDTO dto = new EnderecoDTO();
        dto.setTitulo("   ");
        dto.setLogradouro("Av. Borges de Medeiros");
        dto.setNumero(500);
        dto.setFoto("foto-nova");

        mapper.atualizarEntity(entity, dto);

        assertEquals("Título Original", entity.getTitulo());
        assertEquals("Av. Borges de Medeiros", entity.getLogradouro());
        assertEquals(500, entity.getNumero());
        assertEquals("foto-nova", entity.getFoto());
    }

    @Test
    void deveConverterEnderecoParaResponseDto() {
        Endereco entity = new Endereco();
        entity.setId(7L);
        entity.setTitulo("Principal");
        entity.setLogradouro("Rua A");
        entity.setComplemento("Casa");
        entity.setNumero(42);
        entity.setBairro("Centro");
        entity.setCidade("Porto Alegre");
        entity.setEstado("RS");
        entity.setCep("90000-000");
        entity.setFoto("img");
        entity.setPrincipal(true);

        EnderecoResponseDTO dto = mapper.toDTO(entity);

        assertNotNull(dto);
        assertEquals(7L, dto.getId());
        assertEquals("Principal", dto.getTitulo());
        assertEquals("Rua A", dto.getLogradouro());
        assertEquals("Casa", dto.getComplemento());
        assertEquals(42, dto.getNumero());
        assertTrue(dto.isPrincipal());
    }

    @Test
    void deveConverterConsultorioDtoEEntity() {
        EnderecoConsultorioDTO dto = new EnderecoConsultorioDTO();
        dto.setLogradouro("Av. Independência");
        dto.setNumero(200);
        dto.setComplemento("Sala 3");
        dto.setBairro("Independência");
        dto.setCidade("Porto Alegre");
        dto.setEstado("RS");
        dto.setCep("90035-070");

        EnderecoConsultorio entity = mapper.toConsultorioEntity(dto);
        EnderecoConsultorioDTO convertido = mapper.toConsultorioDTO(entity);

        assertNotNull(entity);
        assertEquals("Av. Independência", entity.getLogradouro());
        assertEquals(200, entity.getNumero());
        assertEquals("Sala 3", entity.getComplemento());

        assertNotNull(convertido);
        assertEquals("Av. Independência", convertido.getLogradouro());
        assertEquals(200, convertido.getNumero());
        assertEquals("Sala 3", convertido.getComplemento());
    }
}