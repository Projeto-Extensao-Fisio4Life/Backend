package projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto;

import jakarta.validation.constraints.NotNull;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;

import java.time.LocalDate;
import java.time.LocalTime;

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
    private LocalTime horaInicio;

    @NotNull
    private LocalTime horaFim;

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

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }
}
