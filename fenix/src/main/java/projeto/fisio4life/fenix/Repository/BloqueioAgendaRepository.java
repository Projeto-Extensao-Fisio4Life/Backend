package projeto.fisio4life.fenix.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;

import java.time.LocalDateTime;

public interface BloqueioAgendaRepository extends JpaRepository<BloqueioAgenda, Integer> {

    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
        FROM BloqueioAgenda b
        WHERE b.fisioterapeuta.id_fisioterapeuta = :idFisioterapeuta
          AND (b.clinica IS NULL OR :idClinica IS NULL OR b.clinica.id_clinica = :idClinica)
          AND b.data_inicio < :dataFim
          AND b.data_fim > :dataInicio
          AND (:idAtual IS NULL OR b.id_bloqueio <> :idAtual)
        """)
    boolean existeConflito(@Param("idFisioterapeuta") Integer idFisioterapeuta,
                           @Param("idClinica") Integer idClinica,
                           @Param("dataInicio") LocalDateTime dataInicio,
                           @Param("dataFim") LocalDateTime dataFim,
                           @Param("idAtual") Integer idAtual);

}
