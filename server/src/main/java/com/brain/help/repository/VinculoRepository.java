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
		  AND LOWER(CONCAT(v.nome, ' ', v.sobrenome)) LIKE LOWER(CONCAT('%', :termo, '%'))
			OR LOWER(v.vinculo) LIKE LOWER(CONCAT('%', :termo, '%'))
		ORDER BY v.contatoEmergencia DESC, v.nome ASC
	""")
	List<Vinculo> buscarPorDependenteENomeOuVinculo(@Param("dependenteId") Long dependenteId,
										   @Param("termo") String termo);


	Optional<Vinculo> findByIdAndDependenteId(Long id, Long dependenteId);

	long countByDependenteIdAndContatoEmergenciaTrue(Long dependenteId);
}
