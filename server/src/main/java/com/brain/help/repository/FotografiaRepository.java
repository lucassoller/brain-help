package com.brain.help.repository;

import com.brain.help.entity.Fotografia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FotografiaRepository extends JpaRepository<Fotografia, Long> {

	List<Fotografia> findByDependenteIdOrderByDataDesc(Long dependenteId);

	Optional<Fotografia> findByIdAndDependenteId(Long id, Long dependenteId);

	@Query("""
		SELECT f FROM Fotografia f
		WHERE f.dependente.id = :dependenteId
		  AND LOWER(f.lugar) LIKE LOWER(CONCAT('%', :termo, '%'))
		ORDER BY f.data DESC
	""")
	List<Fotografia> buscarPorDependenteELugar(@Param("dependenteId") Long dependenteId,
											  @Param("termo") String termo);
}