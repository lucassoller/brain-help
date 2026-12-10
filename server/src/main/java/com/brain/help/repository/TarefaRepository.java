package com.brain.help.repository;

import com.brain.help.entity.Tarefa;
import com.brain.help.enums.StatusTarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

	List<Tarefa> findByDependenteIdOrderByDataCriacaoDesc(Long dependenteId);

	Optional<Tarefa> findByIdAndDependenteId(Long id, Long dependenteId);

	@Query("""
		SELECT t FROM Tarefa t
		WHERE t.dependente.id = :dependenteId
		  AND LOWER(t.tarefa) LIKE LOWER(CONCAT('%', :termo, '%'))
		ORDER BY t.tarefa ASC
	""")
	List<Tarefa> buscarPorDependenteETarefa(@Param("dependenteId") Long dependenteId,
											 @Param("termo") String termo);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
        UPDATE Tarefa t
        SET t.statusTarefa = :atrasada
        WHERE t.statusTarefa = :naoConcluida
          AND t.dataPrevista IS NOT NULL
          AND t.dataPrevista < :agora
    """)
	int marcarTarefasAtrasadas(@Param("naoConcluida") StatusTarefa naoConcluida,
							   @Param("atrasada") StatusTarefa atrasada,
							   @Param("agora") LocalDateTime agora);
}