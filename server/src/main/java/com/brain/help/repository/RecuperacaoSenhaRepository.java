package com.brain.help.repository;

import com.brain.help.entity.RecuperacaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RecuperacaoSenhaRepository extends JpaRepository<RecuperacaoSenha, Long> {

    Optional<RecuperacaoSenha> findByToken(String token);

    @Modifying
    @Query("DELETE FROM RecuperacaoSenha r WHERE r.expiracao < :limite")
    void deleteByExpiracaoBefore(@Param("limite") LocalDateTime limite);
}