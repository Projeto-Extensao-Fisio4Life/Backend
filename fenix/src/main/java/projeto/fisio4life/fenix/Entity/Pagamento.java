package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pagamento", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_paciente", nullable = true)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "fk_servico", nullable = true)
    private Servico servico;

    @Column(name = "valor", nullable = true, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "forma_pagamento", nullable = true, length = 45)
    private String formaPagamento;

    @Column(name = "status_pagamento", nullable = true, columnDefinition = "TINYINT")
    private Byte statusPagamento;

    @Column(name = "data_concluida", nullable = true)
    private LocalDateTime dataConcluida;

    public Pagamento() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente valor) { this.paciente = valor; }
    public Servico getServico() { return servico; }
    public void setServico(Servico valor) { this.servico = valor; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String valor) { this.formaPagamento = valor; }
    public Byte getStatusPagamento() { return statusPagamento; }
    public void setStatusPagamento(Byte valor) { this.statusPagamento = valor; }
    public LocalDateTime getDataConcluida() { return dataConcluida; }
    public void setDataConcluida(LocalDateTime valor) { this.dataConcluida = valor; }
}
