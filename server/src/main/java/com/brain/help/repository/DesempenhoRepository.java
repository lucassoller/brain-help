package com.brain.help.repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.brain.help.entity.Desempenho;
import com.brain.help.entity.Dependente;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DesempenhoRepository extends JpaRepository<Desempenho, Long>{
	List<Desempenho> findByDependenteIdOrderByDataRealizacaoDesc(Long dependenteId);

	Optional<Desempenho> findByIdAndDependenteId(Long id, Long dependenteId);

	@Query("""
    SELECT d FROM Desempenho d
    WHERE d.dependente.id = :dependenteId
      AND (CAST(:inicio AS timestamp) IS NULL OR d.dataRealizacao >= :inicio)
      AND (CAST(:fim AS timestamp) IS NULL OR d.dataRealizacao <= :fim)
    ORDER BY d.dataRealizacao DESC
""")
	List<Desempenho> buscarDesempenhosDoVinculadoPorData(
			@Param("dependenteId") Long dependenteId,
			@Param("inicio") LocalDateTime inicio,
			@Param("fim") LocalDateTime fim);
}