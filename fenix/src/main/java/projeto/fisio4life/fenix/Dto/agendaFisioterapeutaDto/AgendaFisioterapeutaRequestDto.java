package projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto;

import jakarta.validation.constraints.NotNull;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;

import java.time.LocalDate;

public class AgendaFisioterapeutaRequestDto {

    @NotNull
    private Integer idFisioterapeuta;

    @NotNull
    private Integer idClinica;

    private Integer diaSemana;

    @NotNull
    private TipoRegraAgendaFisioterapeutaEnum tipoRegra;

    private LocalDate dataAgenda;

    @NotNull
    private String horaInicio;

    @NotNull
    private String horaFim;

    public Integer getIdFisioterapeuta() {
        return idFisioterapeuta;
    }

    public void setIdFisioterapeuta(Integer idFisioterapeuta) {
        this.idFisioterapeuta = idFisioterapeuta;
    }

    public Integer getIdClinica() {
        return idClinica;
    }

    public void setIdClinica(Integer idClinica) {
        this.idClinica = idClinica;
    }

    public Integer getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(Integer diaSemana) {
        this.diaSemana = diaSemana;
    }

    public TipoRegraAgendaFisioterapeutaEnum getTipoRegra() {
        return tipoRegra;
    }

    public void setTipoRegra(TipoRegraAgendaFisioterapeutaEnum tipoRegra) {
        this.tipoRegra = tipoRegra;
    }

    public LocalDate getDataAgenda() {
        return dataAgenda;
    }

    public void setDataAgenda(LocalDate dataAgenda) {
        this.dataAgenda = dataAgenda;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(String horaFim) {
        this.horaFim = horaFim;
    }
}
