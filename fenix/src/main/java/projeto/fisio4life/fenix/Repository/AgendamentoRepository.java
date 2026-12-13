package projeto.fisio4life.fenix.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Integer> {

    @Query("""
        SELECT a FROM Agendamento a
        WHERE a.fisioterapeuta.id IN :ids
          AND a.dataAgendamento BETWEEN :dataInicio AND :dataFim
        """)
    List<Agendamento> findByFisioterapeutaIdsAndDataBetween(
            @Param("ids") Collection<Integer> ids,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim);

    @Query("""
        SELECT a FROM Agendamento a
        WHERE a.clinica.id = :idClinica
          AND a.dataAgendamento BETWEEN :dataInicio AND :dataFim
        """)
    List<Agendamento> findByClinicaIdAndDataBetween(
            @Param("idClinica") Integer idClinica,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim);

    @Query("""
        SELECT a FROM Agendamento a
        WHERE (:idClinica IS NULL OR a.clinica.id = :idClinica)
          AND (:idFisioterapeuta IS NULL OR a.fisioterapeuta.id = :idFisioterapeuta)
          AND (:idPaciente IS NULL OR a.paciente.id = :idPaciente)
          AND (:dataInicio IS NULL OR a.dataAgendamento >= :dataInicio)
          AND (:dataFim IS NULL OR a.dataAgendamento <= :dataFim)
        ORDER BY a.dataAgendamento ASC, a.horaInicio ASC, a.id ASC
        """)
    List<Agendamento> buscarComFiltros(
            @Param("idClinica") Integer idClinica,
            @Param("idFisioterapeuta") Integer idFisioterapeuta,
            @Param("idPaciente") Integer idPaciente,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim);

    @Query("""
        SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
        FROM Agendamento a
        WHERE a.fisioterapeuta.id = :idFisioterapeuta
          AND a.dataAgendamento = :data
          AND a.horaInicio < :horaFim
          AND a.horaFim > :horaInicio
          AND a.statusAgendamento <> :statusCancelado
          AND (:idAtual IS NULL OR a.id <> :idAtual)
        """)
    boolean existeConflito(
        @Param("idFisioterapeuta") Integer idFisioterapeuta,
        @Param("data") LocalDate data,
        @Param("horaInicio") LocalTime horaInicio,
        @Param("horaFim") LocalTime horaFim,
        @Param("statusCancelado") RegraStatusEnum statusCancelado,
        @Param("idAtual") Integer idAtual
    );

    @Query("SELECT a FROM Agendamento a WHERE a.fisioterapeuta.id = :idFisioterapeuta AND a.dataAgendamento >= :data")
    List<Agendamento> findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
        @Param("idFisioterapeuta") Integer idFisioterapeuta,
        @Param("data") LocalDate data
    );

    // Compatibility methods for older test code / method names
    @Query("SELECT a FROM Agendamento a WHERE a.fisioterapeuta.id = :idFisioterapeuta AND a.dataAgendamento >= :data")
    List<Agendamento> findByFisioterapeutaIdAndDataAgendamentoGreaterThanEqual(@Param("idFisioterapeuta") Integer idFisioterapeuta, @Param("data") LocalDate data);

    @Query("SELECT a FROM Agendamento a WHERE a.fisioterapeuta.id = :idFisioterapeuta AND a.dataAgendamento >= :data")
    List<Agendamento> findByFisioterapeutaIdFisioterapeutaAndDataAgendamentoGreaterThanEqual(@Param("idFisioterapeuta") Integer idFisioterapeuta, @Param("data") LocalDate data);

    @Query("SELECT a FROM Agendamento a WHERE a.id = :id AND a.dataAgendamento >= :data")
    List<Agendamento> findByIdAndDataAgendamentoGreaterThanEqual(@Param("id") Integer id, @Param("data") LocalDate data);

    @Query("SELECT a FROM Agendamento a WHERE a.fisioterapeuta.id = :idFisioterapeuta")
    List<Agendamento> findByFisioterapeutaId(@Param("idFisioterapeuta") Integer idFisioterapeuta);
}
