package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

@Entity
@Table(name = "servico_contratado")
public class ServicoContratado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servico_contratado", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_paciente", nullable = false)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "fk_servico", nullable = false)
    private Servico servico;

    @Column(name = "sessoes_contratadas", nullable = false)
    private Integer sessoesContratadas;

    @Column(name = "sessoes_utilizadas", nullable = false)
    private Integer sessoesUtilizadas = 0;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_servico", nullable = false, length = 20)
    private StatusServicoContratadoEnum statusServico;

    @Column(name = "observacao", length = 255)
    private String observacao;

    public ServicoContratado() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public Integer getSessoesContratadas() {
        return sessoesContratadas;
    }

    public void setSessoesContratadas(Integer sessoesContratadas) {
        this.sessoesContratadas = sessoesContratadas;
    }

    public Integer getSessoesUtilizadas() {
        return sessoesUtilizadas;
    }

    public void setSessoesUtilizadas(Integer sessoesUtilizadas) {
        this.sessoesUtilizadas = sessoesUtilizadas;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public StatusServicoContratadoEnum getStatusServico() {
        return statusServico;
    }

    public void setStatusServico(StatusServicoContratadoEnum statusServico) {
        this.statusServico = statusServico;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
