package projeto.fisio4life.fenix.Dto.pacienteDto;

/**
 * Payload do PATCH /api/pacientes/{id}/responsavel.
 * Enviar {@code null} em idFisioterapeutaResponsavel remove o vínculo.
 */
public class PacienteResponsavelRequestDto {

    private Integer idFisioterapeutaResponsavel;

    public PacienteResponsavelRequestDto() {}

    public Integer getIdFisioterapeutaResponsavel() {
        return idFisioterapeutaResponsavel;
    }

    public void setIdFisioterapeutaResponsavel(Integer idFisioterapeutaResponsavel) {
        this.idFisioterapeutaResponsavel = idFisioterapeutaResponsavel;
    }
}
