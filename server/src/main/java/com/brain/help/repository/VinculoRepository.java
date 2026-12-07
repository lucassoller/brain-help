package com.brain.help.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.brain.help.entity.Vinculo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VinculoRepository extends JpaRepository<Vinculo, Long>{

	List<Vinculo> findByDependenteIdOrderByContatoEmergenciaDescNomeAsc(Long dependenteId);

	@Query("""
		SELECT v FROM Vinculo v
		WHERE v.dependente.id = :dependenteId
		  AND LOWER(CONCAT(v.nome, ' ', v.sobrenome)) LIKE LOWER(CONCAT('%', :nome, '%'))
		ORDER BY v.contatoEmergencia DESC, v.nome ASC
	""")
	List<Vinculo> buscarPorDependenteENome(@Param("dependenteId") Long dependenteId,
										   @Param("nome") String nome);

	List<Vinculo> findByDependenteIdAndVinculoContainingIgnoreCaseOrderByContatoEmergenciaDescNomeAsc(Long dependenteId, String vinculo);

	Optional<Vinculo> findByIdAndDependenteId(Long id, Long dependenteId);

	long countByDependenteIdAndContatoEmergenciaTrue(Long dependenteId);
}
