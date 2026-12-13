package projeto.fisio4life.fenix.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;

public interface BloqueioAgendaRepository extends JpaRepository<BloqueioAgenda, Integer> {

    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
        FROM BloqueioAgenda b
        WHERE b.fisioterapeuta.id = :idFisioterapeuta
          AND (b.clinica IS NULL OR :idClinica IS NULL OR b.clinica.id = :idClinica)
          AND b.dataInicio < :dataFim
          AND b.dataFim > :dataInicio
          AND (:idAtual IS NULL OR b.id <> :idAtual)
        """)
    boolean existeConflito(@Param("idFisioterapeuta") Integer idFisioterapeuta,
                           @Param("idClinica") Integer idClinica,
                           @Param("dataInicio") LocalDateTime dataInicio,
                           @Param("dataFim") LocalDateTime dataFim,
                           @Param("idAtual") Integer idAtual);

    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
        FROM BloqueioAgenda b
        WHERE b.fisioterapeuta.id = :idFisioterapeuta
          AND b.tipoBloqueio = :tipoBloqueio
          AND b.dataInicio < :dataFim
          AND b.dataFim > :dataInicio
        """)
    boolean existeConflitoPorTipo(@Param("idFisioterapeuta") Integer idFisioterapeuta,
                                  @Param("dataInicio") LocalDateTime dataInicio,
                                  @Param("dataFim") LocalDateTime dataFim,
                                  @Param("tipoBloqueio") TipoBloqueioEnum tipoBloqueio);

    @Query("SELECT b FROM BloqueioAgenda b WHERE b.fisioterapeuta.id = :idFisioterapeuta")
    List<BloqueioAgenda> findByFisioterapeutaId(@Param("idFisioterapeuta") Integer idFisioterapeuta);

    @Query("""
        SELECT b FROM BloqueioAgenda b
        WHERE b.fisioterapeuta.id IN :ids
          AND b.dataInicio < :dataFim
          AND b.dataFim > :dataInicio
        """)
    List<BloqueioAgenda> findConflitantesNoPeriodo(@Param("ids") Collection<Integer> ids,
                                                   @Param("dataInicio") LocalDateTime dataInicio,
                                                   @Param("dataFim") LocalDateTime dataFim);

    @Query("""
        SELECT b FROM BloqueioAgenda b
        WHERE b.fisioterapeuta.id = :idFisioterapeuta
          AND b.dataInicio < :dataFim
          AND b.dataFim > :dataInicio
        """)
    List<BloqueioAgenda> findByFisioterapeutaIdAndPeriodo(@Param("idFisioterapeuta") Integer idFisioterapeuta,
                                                          @Param("dataInicio") LocalDateTime dataInicio,
                                                          @Param("dataFim") LocalDateTime dataFim);

}
