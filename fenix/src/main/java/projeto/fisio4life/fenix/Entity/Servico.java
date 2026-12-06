package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;

import java.math.BigDecimal;

@Entity
@Table(name = "servico")
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servico", nullable = false)
    private Integer id;

    @Column(name = "nome", nullable = false, length = 45)
    private String nome;

    @Column(name = "quantidade_sessoes", nullable = false)
    private Integer quantidadeSessoes;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "status_servico", nullable = false, columnDefinition = "TINYINT")
    private RegraStatusEnum statusServico;

    @Column(name = "valor_sessao", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorSessao;


    public Servico() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public String getNome() { return nome; }
    public void setNome(String valor) { this.nome = valor; }
    public Integer getQuantidadeSessoes() { return quantidadeSessoes; }
    public void setQuantidadeSessoes(Integer valor) { this.quantidadeSessoes = valor; }
    public String getTipo() { return tipo; }
    public void setTipo(String valor) { this.tipo = valor; }
    public RegraStatusEnum getStatusServico() { return statusServico; }
    public void setStatusServico(RegraStatusEnum valor) { this.statusServico = valor; }

    public BigDecimal getValorSessao() {
        return valorSessao;
    }

    public void setValorSessao(BigDecimal valorSessao) {
        this.valorSessao = valorSessao;
    }
}
