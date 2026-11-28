package projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto;

import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;

import java.time.LocalDate;
import java.util.List;

public class AgendaFisioterapeutaResponseDto {

    private Integer idAgendaFisioterapeuta;
    private Integer idFisioterapeuta;
    private Integer idClinica;
    private Integer diaSemana;
    private TipoRegraAgendaFisioterapeutaEnum tipoRegra;
    private LocalDate dataAgenda;
    private String horaInicio;
    private String horaFim;

    // Alertas de agendamentos futuros impactados, sem cancelar os agendamentos
    private List<AgendamentoImpactado> alertasAgendamento;

    public Integer getIdAgendaFisioterapeuta() {
        return idAgendaFisioterapeuta;
    }

    public void setIdAgendaFisioterapeuta(Integer idAgendaFisioterapeuta) {
        this.idAgendaFisioterapeuta = idAgendaFisioterapeuta;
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

    public List<AgendamentoImpactado> getAlertasAgendamento() {
        return alertasAgendamento;
    }

    public void setAlertasAgendamento(List<AgendamentoImpactado> alertasAgendamento) {
        this.alertasAgendamento = alertasAgendamento;
    }

    // Classe para representar agendamentos impactados
    public static class AgendamentoImpactado {
        private Integer idAgendamento;
        private String data;
        private String horaInicio;
        private String horaFim;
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

        public String getNomePaciente() {
            return nomePaciente;
        }

        public void setNomePaciente(String nomePaciente) {
            this.nomePaciente = nomePaciente;
        }
    }
}
