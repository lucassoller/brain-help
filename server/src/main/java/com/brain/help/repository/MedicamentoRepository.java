package com.brain.help.repository;

import com.brain.help.entity.Medicamento;
import com.brain.help.enums.StatusMedicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

	List<Medicamento> findByDependenteIdOrderByNomeMedicamentoAsc(Long dependenteId);

	Optional<Medicamento> findByIdAndDependenteId(Long id, Long dependenteId);

	@Query("""
        SELECT m FROM Medicamento m
        WHERE m.dependente.id = :dependenteId
          AND (
              LOWER(m.nomeMedicamento) LIKE LOWER(CONCAT('%', :termo, '%'))
          )
        ORDER BY m.nomeMedicamento ASC
    """)
	List<Medicamento> buscarPorDependenteENome(@Param("dependenteId") Long dependenteId,
											   @Param("termo") String termo);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
        UPDATE Medicamento m
        SET m.statusMedicamento = :encerrado
        WHERE m.statusMedicamento = :emAndamento
          AND m.dataHoraFinal IS NOT NULL
          AND m.dataHoraFinal < :agora
    """)
	int encerrarMedicamentosVencidos(@Param("emAndamento") StatusMedicamento emAndamento,
									 @Param("encerrado") StatusMedicamento encerrado,
									 @Param("agora") LocalDateTime agora);
}