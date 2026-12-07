package projeto.fisio4life.fenix.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import projeto.fisio4life.fenix.Entity.EscalaProntuario;

public interface EscalaProntuarioRepository extends JpaRepository<EscalaProntuario, Integer> {
    @Query("SELECT ep FROM EscalaProntuario ep WHERE ep.prontuario.id = :idProntuario ORDER BY ep.dataResposta DESC")
    java.util.List<EscalaProntuario> buscarPorProntuario(@Param("idProntuario") Integer idProntuario);

    @Query("SELECT ep FROM EscalaProntuario ep WHERE ep.escala.id = :idEscala ORDER BY ep.dataResposta DESC")
    java.util.List<EscalaProntuario> buscarPorEscala(@Param("idEscala") Integer idEscala);
}
