package projeto.fisio4life.fenix.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;

import java.util.List;

public interface AgendaFisioterapeutaRepository extends JpaRepository<AgendaFisioterapeuta, Integer> {

    @Query("SELECT a FROM AgendaFisioterapeuta a WHERE a.fisioterapeuta.id = :idFisioterapeuta")
    List<AgendaFisioterapeuta> findByFisioterapeutaId_fisioterapeuta(Integer idFisioterapeuta);

    // Compatibility alias used by tests and older code
    @Query("SELECT a FROM AgendaFisioterapeuta a WHERE a.fisioterapeuta.id = :idFisioterapeuta")
    List<AgendaFisioterapeuta> findByFisioterapeutaId(Integer idFisioterapeuta);

    @Query("SELECT DISTINCT a.fisioterapeuta FROM AgendaFisioterapeuta a WHERE a.clinica.id = :idClinica")
    List<Fisioterapeuta> findFisioterapeutasByClinicaId(Integer idClinica);

}
