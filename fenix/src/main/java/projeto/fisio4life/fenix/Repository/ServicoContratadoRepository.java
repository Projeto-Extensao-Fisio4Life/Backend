package projeto.fisio4life.fenix.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import projeto.fisio4life.fenix.Entity.ServicoContratado;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServicoContratadoRepository extends JpaRepository<ServicoContratado, Integer> {

    @Query("SELECT sc FROM ServicoContratado sc WHERE sc.paciente.id_paciente = :idPaciente ORDER BY sc.data_hora DESC")
    List<ServicoContratado> findByPacienteId_pacienteOrderByDataHoraDesc(@Param("idPaciente") Integer idPaciente);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sc FROM ServicoContratado sc WHERE sc.id_servico_contratado = :id")
    Optional<ServicoContratado> findByIdForUpdate(@Param("id") Integer id);
}
