package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "prontuario")
public class Prontuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prontuario", nullable = false)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "fk_paciente", nullable = false, unique = true)
    private Paciente paciente;

    @Column(name = "data_abertura")
    private LocalDateTime dataAbertura;

    @Column(name = "status_prontuario", nullable = false, length = 30)
    private String statusProntuario;

    @Column(name = "observacao_inicial", length = 255)
    private String observacaoInicial;

    @PrePersist
    void preencherDataPadrao() {
        if (dataAbertura == null) dataAbertura = LocalDateTime.now();
    }

    public Prontuario() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente valor) { this.paciente = valor; }
    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDateTime valor) { this.dataAbertura = valor; }
    public String getStatusProntuario() { return statusProntuario; }
    public void setStatusProntuario(String valor) { this.statusProntuario = valor; }
    public String getObservacaoInicial() { return observacaoInicial; }
    public void setObservacaoInicial(String valor) { this.observacaoInicial = valor; }
}
