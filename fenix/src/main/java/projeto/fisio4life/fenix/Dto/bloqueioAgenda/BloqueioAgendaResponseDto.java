package projeto.fisio4life.fenix.Dto.bloqueioAgenda;

import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;


import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class BloqueioAgendaResponseDto {

    private Integer idBloqueio;
    private Integer idFisioterapeuta;
    private Integer idClinica;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private Boolean diaInteiro;
    private TipoBloqueioEnum tipoBloqueio;

    private List<AgendamentoImpactado> alertasAgendamento;

    public Integer getIdBloqueio() {
        return idBloqueio;
    }

    public void setIdBloqueio(Integer idBloqueio) {
        this.idBloqueio = idBloqueio;
    }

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

    public List<AgendamentoImpactado> getAlertasAgendamento() {
        return alertasAgendamento;
    }

    public void setAlertasAgendamento(List<AgendamentoImpactado> alertasAgendamento) {
        this.alertasAgendamento = alertasAgendamento;
    }

    public static class AgendamentoImpactado {
        private Integer idAgendamento;
        private String data;
        private LocalTime horaInicio;
        private LocalTime horaFim;
        private String nomePaciente;

        public Integer getIdAgendamento() {
            return idAgendamento;
        }

        public void setIdAgendamento(Integer idAgendamento) {
            this.idAgendamento = idAgendamento;
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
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

        public String getNomePaciente() {
            return nomePaciente;
        }

        public void setNomePaciente(String nomePaciente) {
            this.nomePaciente = nomePaciente;
        }
    }

}
