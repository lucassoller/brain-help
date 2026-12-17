package com.brain.help.repository;

import java.util.List;
import java.util.Optional;

import com.brain.help.projection.TelefoneProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.brain.help.entity.Dependente;
import org.springframework.data.repository.query.Param;

public interface DependenteRepository extends JpaRepository<Dependente, Long>{
	Optional<Dependente> findByEmail(String email);

	boolean existsByEmail(String email);

	Dependente findByIdAndMedicoId(Long id, Long medicoId);

	Page<Dependente> findByMedicoId(Long medicoId, Pageable pageable);

	@Query("""
        SELECT d FROM Dependente d
        WHERE d.medico IS NULL
    """)
    Page<Dependente> buscarDisponiveis(Pageable pageable);

	@Query("""
        SELECT d FROM Dependente d
        WHERE d.medico IS NULL
          AND (
               LOWER(CONCAT(d.nome, ' ', d.sobrenome)) LIKE LOWER(CONCAT('%', :termo, '%'))
            OR LOWER(d.email) LIKE LOWER(CONCAT('%', :termo, '%'))
          )
    """)
	Page<Dependente> buscarDisponiveisPorNomeOuEmail(@Param("termo") String termo, Pageable pageable);


	@Query("""
        SELECT d FROM Dependente d
        WHERE d.medico.id = :medicoId
          AND (
               LOWER(CONCAT(d.nome, ' ', d.sobrenome)) LIKE LOWER(CONCAT('%', :termo, '%'))
            OR LOWER(d.email) LIKE LOWER(CONCAT('%', :termo, '%'))
          )
    """)
	Page<Dependente> buscarVinculadosPorNomeOuEmail(@Param("medicoId") Long medicoId, @Param("termo") String termo, Pageable pageable);

	@Query("""
    SELECT d FROM Dependente d
    LEFT JOIN FETCH d.medico m
    LEFT JOIN FETCH m.enderecoConsultorio
    WHERE d.id = :id
""")
	Optional<Dependente> buscarComMedicoPorId(@Param("id") Long id);

	@Query(value = """
        SELECT nome, sobrenome, telefone, vinculo
        FROM (
            SELECT v.nome AS nome,
                   v.sobrenome AS sobrenome,
                   v.telefone AS telefone,
                   v.vinculo AS vinculo,
                   1 AS ordem_vinculo
            FROM vinculo v
            WHERE v.dependente_id = :dependenteId
              AND v.contato_emergencia = true
              AND v.telefone IS NOT NULL
              AND TRIM(v.telefone) <> ''

            UNION ALL

            SELECT m.nome AS nome,
                   m.sobrenome AS sobrenome,
                   m.telefone AS telefone,
                   'medico' AS vinculo,
                   2 AS ordem_vinculo
            FROM dependente d
            JOIN medico m ON m.id = d.medico_id
            WHERE d.id = :dependenteId
              AND m.telefone IS NOT NULL
              AND TRIM(m.telefone) <> ''
        ) contatos_emergencia
        ORDER BY ordem_vinculo ASC, nome ASC, sobrenome ASC
        """, nativeQuery = true)
	List<TelefoneProjection> buscarTelefonesEmergencia(@Param("dependenteId") Long dependenteId);
}