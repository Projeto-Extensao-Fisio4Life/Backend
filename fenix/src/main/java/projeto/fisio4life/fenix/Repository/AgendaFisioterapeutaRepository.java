package projeto.fisio4life.fenix.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;

import java.util.List;
import java.time.LocalDate;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;

public interface AgendaFisioterapeutaRepository extends JpaRepository<AgendaFisioterapeuta, Integer> {

    @org.springframework.data.jpa.repository.Query("SELECT a FROM AgendaFisioterapeuta a WHERE a.fisioterapeuta.id_fisioterapeuta = :idFisioterapeuta")
    List<AgendaFisioterapeuta> findByFisioterapeutaId_fisioterapeuta(Integer idFisioterapeuta);

    List<AgendaFisioterapeuta> findByTipoRegra(TipoRegraAgendaFisioterapeutaEnum tipoRegra);

    @org.springframework.data.jpa.repository.Query("SELECT a FROM AgendaFisioterapeuta a WHERE a.fisioterapeuta.id_fisioterapeuta = :idFisioterapeuta AND a.dataAgenda >= :data")
    List<AgendaFisioterapeuta> findByFisioterapeutaId_fisioterapeutaAndDataAgendaGreaterThanEqual(Integer idFisioterapeuta, LocalDate data);

    @org.springframework.data.jpa.repository.Query("SELECT a FROM AgendaFisioterapeuta a WHERE a.fisioterapeuta.id_fisioterapeuta = :idFisioterapeuta AND a.tipoRegra IN :tipos")
    List<AgendaFisioterapeuta> findByFisioterapeutaId_fisioterapeutaAndTipoRegraIn(Integer idFisioterapeuta, List<TipoRegraAgendaFisioterapeutaEnum> tipos);

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT a.fisioterapeuta FROM AgendaFisioterapeuta a WHERE a.clinica.id_clinica = :idClinica")
    java.util.List<projeto.fisio4life.fenix.Entity.Fisioterapeuta> findFisioterapeutasByClinicaId(Integer idClinica);

}
