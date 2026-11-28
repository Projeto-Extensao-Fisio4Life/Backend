package projeto.fisio4life.fenix.Dto.bloqueioAgenda;

import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;

import java.time.LocalDateTime;

public class BloqueioAgendaRequestDto {

    private Integer idFisioterapeuta;
    private Integer idClinica; // nullable -> quando nulo, bloqueio global
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private Boolean diaInteiro;
    private TipoBloqueioEnum tipoBloqueio;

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

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDateTime dataFim) {
        this.dataFim = dataFim;
    }

    public Boolean getDiaInteiro() {
        return diaInteiro;
    }

    public void setDiaInteiro(Boolean diaInteiro) {
        this.diaInteiro = diaInteiro;
    }

    public TipoBloqueioEnum getTipoBloqueio() {
        return tipoBloqueio;
    }

    public void setTipoBloqueio(TipoBloqueioEnum tipoBloqueio) {
        this.tipoBloqueio = tipoBloqueio;
    }
}
