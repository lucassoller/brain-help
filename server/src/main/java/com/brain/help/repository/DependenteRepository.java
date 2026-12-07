package com.brain.help.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.brain.help.entity.Dependente;
import org.springframework.data.repository.query.Param;

public interface DependenteRepository extends JpaRepository<Dependente, Long>{
	Optional<Dependente> findByEmail(String email);

	boolean existsByEmail(String email);

	List<Dependente> findByMedicoIdOrderByNomeAsc(Long medicoId);

	Dependente findByIdAndMedicoId(Long id, Long medicoId);

	@Query("""
        SELECT d FROM Dependente d
        WHERE d.medico IS NULL
        ORDER BY d.nome ASC
    """)
	List<Dependente> buscarDisponiveis();

	@Query("""
        SELECT d FROM Dependente d
        WHERE d.medico IS NULL
          AND (
               LOWER(CONCAT(d.nome, ' ', d.sobrenome)) LIKE LOWER(CONCAT('%', :termo, '%'))
            OR LOWER(d.email) LIKE LOWER(CONCAT('%', :termo, '%'))
          )
        ORDER BY d.nome ASC
    """)
	List<Dependente> buscarDisponiveisPorNomeOuEmail(@Param("termo") String termo);


	@Query("""
        SELECT d FROM Dependente d
        WHERE d.medico.id = :medicoId
          AND (
               LOWER(CONCAT(d.nome, ' ', d.sobrenome)) LIKE LOWER(CONCAT('%', :termo, '%'))
            OR LOWER(d.email) LIKE LOWER(CONCAT('%', :termo, '%'))
          )
        ORDER BY d.nome ASC
    """)
	List<Dependente> buscarVinculadosPorNomeOuEmail(@Param("medicoId") Long medicoId, @Param("termo") String termo);

	@Query("""
    SELECT d FROM Dependente d
    LEFT JOIN FETCH d.medico m
    LEFT JOIN FETCH m.enderecoConsultorio
    WHERE d.id = :id
""")
	Optional<Dependente> buscarComMedicoPorId(@Param("id") Long id);
}