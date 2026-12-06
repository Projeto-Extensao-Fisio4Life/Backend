package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import projeto.fisio4life.fenix.Enum.StatusSessaoEnum;
import projeto.fisio4life.fenix.Enum.TipoSessaoEnum;

import java.time.LocalDateTime;

@Entity
@Table(name = "sessao")
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sessao", nullable = false)
    private Integer id_sessao;

    @ManyToOne
    @JoinColumn(name = "fk_agendamento", nullable = false)
    private Agendamento agendamento;

    @ManyToOne
    @JoinColumn(name = "fk_servico_contratado", nullable = false)
    private ServicoContratado servico_contratado;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "pago", nullable = false, columnDefinition = "TINYINT")
    private Boolean pago = false;

    @Column(name = "data_sessao", nullable = false)
    private LocalDateTime data_sessao;

    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_sessao", nullable = false, length = 20)
    private TipoSessaoEnum tipo_sessao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_sessao", nullable = false, length = 20)
    private StatusSessaoEnum status_sessao;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "gera_cobranca", nullable = false, columnDefinition = "TINYINT")
    private Boolean gera_cobranca;

    public Sessao() {}
    public Integer getId_sessao() { return id_sessao; }
    public void setId_sessao(Integer valor) { this.id_sessao = valor; }
    public Agendamento getAgendamento() { return agendamento; }
    public void setAgendamento(Agendamento valor) { this.agendamento = valor; }
    public ServicoContratado getServico_contratado() { return servico_contratado; }
    public void setServico_contratado(ServicoContratado valor) { this.servico_contratado = valor; }
    public Boolean getPago() { return pago; }
    public void setPago(Boolean valor) { this.pago = valor; }
    public LocalDateTime getData_sessao() { return data_sessao; }
    public void setData_sessao(LocalDateTime valor) { this.data_sessao = valor; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String valor) { this.descricao = valor; }

    public TipoSessaoEnum getTipo_sessao() { return tipo_sessao; }
    public void setTipo_sessao(TipoSessaoEnum valor) { this.tipo_sessao = valor; }

    public StatusSessaoEnum getStatus_sessao() {
        return status_sessao;
    }

    public void setStatus_sessao(StatusSessaoEnum status_sessao) {
        this.status_sessao = status_sessao;
    }

    public Boolean getGera_cobranca() {
        return gera_cobranca;
    }

    public void setGera_cobranca(Boolean gera_cobranca) {
        this.gera_cobranca = gera_cobranca;
    }
}
