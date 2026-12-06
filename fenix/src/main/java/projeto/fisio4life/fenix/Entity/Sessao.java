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
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_agendamento", nullable = false)
    private Agendamento agendamento;

    @ManyToOne
    @JoinColumn(name = "fk_servico_contratado", nullable = false)
    private ServicoContratado servicoContratado;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "pago", nullable = false, columnDefinition = "TINYINT")
    private Boolean pago = false;

    @Column(name = "data_sessao", nullable = false)
    private LocalDateTime dataSessao;

    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_sessao", nullable = false, length = 20)
    private TipoSessaoEnum tipoSessao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_sessao", nullable = false, length = 20)
    private StatusSessaoEnum statusSessao;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "gera_cobranca", nullable = false, columnDefinition = "TINYINT")
    private Boolean geraCobranca;

    public Sessao() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Agendamento getAgendamento() { return agendamento; }
    public void setAgendamento(Agendamento valor) { this.agendamento = valor; }
    public ServicoContratado getServicoContratado() { return servicoContratado; }
    public void setServicoContratado(ServicoContratado valor) { this.servicoContratado = valor; }
    public Boolean getPago() { return pago; }
    public void setPago(Boolean valor) { this.pago = valor; }
    public LocalDateTime getDataSessao() { return dataSessao; }
    public void setDataSessao(LocalDateTime valor) { this.dataSessao = valor; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String valor) { this.descricao = valor; }

    public TipoSessaoEnum getTipoSessao() { return tipoSessao; }
    public void setTipoSessao(TipoSessaoEnum valor) { this.tipoSessao = valor; }

    public StatusSessaoEnum getStatusSessao() {
        return statusSessao;
    }

    public void setStatusSessao(StatusSessaoEnum statusSessao) {
        this.statusSessao = statusSessao;
    }

    public Boolean getGeraCobranca() {
        return geraCobranca;
    }

    public void setGeraCobranca(Boolean geraCobranca) {
        this.geraCobranca = geraCobranca;
    }
}
