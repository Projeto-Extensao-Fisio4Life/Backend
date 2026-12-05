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
    private Integer id_servico_contratado;

    @ManyToOne
    @JoinColumn(name = "fk_paciente", nullable = false)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "fk_servico", nullable = false)
    private Servico servico;

    @Column(name = "sessoes_contratadas", nullable = false)
    private Integer sessoes_contratadas;

    @Column(name = "sessoes_utilizadas", nullable = false)
    private Integer sessoes_utilizadas = 0;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime data_hora;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_servico", nullable = false, length = 20)
    private StatusServicoContratadoEnum status_servico;

    @Column(name = "observacao", length = 255)
    private String observacao;

    public ServicoContratado() {}

    public Integer getId_servico_contratado() {
        return id_servico_contratado;
    }

    public void setId_servico_contratado(Integer id_servico_contratado) {
        this.id_servico_contratado = id_servico_contratado;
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

    public Integer getSessoes_contratadas() {
        return sessoes_contratadas;
    }

    public void setSessoes_contratadas(Integer sessoes_contratadas) {
        this.sessoes_contratadas = sessoes_contratadas;
    }

    public Integer getSessoes_utilizadas() {
        return sessoes_utilizadas;
    }

    public void setSessoes_utilizadas(Integer sessoes_utilizadas) {
        this.sessoes_utilizadas = sessoes_utilizadas;
    }

    public LocalDateTime getData_hora() {
        return data_hora;
    }

    public void setData_hora(LocalDateTime data_hora) {
        this.data_hora = data_hora;
    }

    public StatusServicoContratadoEnum getStatus_servico() {
        return status_servico;
    }

    public void setStatus_servico(StatusServicoContratadoEnum status_servico) {
        this.status_servico = status_servico;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
