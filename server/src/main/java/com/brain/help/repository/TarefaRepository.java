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