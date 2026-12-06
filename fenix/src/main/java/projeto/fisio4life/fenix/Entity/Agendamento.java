package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "agendamento")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agendamento", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_clinica", nullable = false)
    private Clinica clinica;

    @ManyToOne
    @JoinColumn(name = "fk_fisioterapeuta", nullable = false)
    private Fisioterapeuta fisioterapeuta;

    @ManyToOne
    @JoinColumn(name = "fk_paciente", nullable = false)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "fk_servico_contratado", nullable = false)
    private ServicoContratado servicoContratado;

    @Column(name = "data_agendamento", nullable = false)
    private LocalDate dataAgendamento;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fim", nullable = false)
    private LocalTime horaFim;

    @Column(name = "status_agendamento", nullable = false, columnDefinition = "TINYINT")
    private RegraStatusEnum statusAgendamento;

    @Column(name = "observacao", nullable = true, length = 255)
    private String observacao;

    public Agendamento() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Clinica getClinica() { return clinica; }
    public void setClinica(Clinica clinica) { this.clinica = clinica; }

    public Fisioterapeuta getFisioterapeuta() { return fisioterapeuta; }
    public void setFisioterapeuta(Fisioterapeuta fisioterapeuta) { this.fisioterapeuta = fisioterapeuta; }

    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }

    public ServicoContratado getServicoContratado() { return servicoContratado; }
    public void setServicoContratado(ServicoContratado servicoContratado) { this.servicoContratado = servicoContratado; }

    public LocalDate getDataAgendamento() { return dataAgendamento; }
    public void setDataAgendamento(LocalDate dataAgendamento) { this.dataAgendamento = dataAgendamento; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }

    public RegraStatusEnum getStatusAgendamento() { return statusAgendamento; }
    public void setStatusAgendamento(RegraStatusEnum statusAgendamento) { this.statusAgendamento = statusAgendamento; }

    // Legacy accessors (snake_case) for backward compatibility
    public Integer getId_agendamento() { return getId(); }
    public void setId_agendamento(Integer id_agendamento) { setId(id_agendamento); }

    public LocalDate getData_agendamento() { return getDataAgendamento(); }
    public void setData_agendamento(LocalDate data_agendamento) { setDataAgendamento(data_agendamento); }

    public LocalTime getHora_inicio() { return getHoraInicio(); }
    public void setHora_inicio(LocalTime hora_inicio) { setHoraInicio(hora_inicio); }

    public LocalTime getHora_fim() { return getHoraFim(); }
    public void setHora_fim(LocalTime hora_fim) { setHoraFim(hora_fim); }

    public RegraStatusEnum getStatus_agendamento() { return getStatusAgendamento(); }
    public void setStatus_agendamento(RegraStatusEnum status_agendamento) { setStatusAgendamento(status_agendamento); }

    public ServicoContratado getServico_contratado() { return getServicoContratado(); }
    public void setServico_contratado(ServicoContratado servico_contratado) { setServicoContratado(servico_contratado); }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
