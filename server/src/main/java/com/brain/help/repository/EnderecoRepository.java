package com.brain.help.repository;

import com.brain.help.entity.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EnderecoRepository extends JpaRepository<Endereco, Long> {

	List<Endereco> findByDependenteIdOrderByPrincipalDescTituloAsc(Long dependenteId);

	Optional<Endereco> findByIdAndDependenteId(Long id, Long dependenteId);

	Optional<Endereco> findByDependenteIdAndPrincipalTrue(Long dependenteId);

	@Query("""
		SELECT e FROM Endereco e
		WHERE e.dependente.id = :dependenteId
		  AND LOWER(e.titulo) LIKE LOWER(CONCAT('%', :termo, '%'))
		ORDER BY e.titulo ASC
	""")
	List<Endereco> buscarPorDependenteETitulo(@Param("dependenteId") Long dependenteId,
											@Param("termo") String termo);
}