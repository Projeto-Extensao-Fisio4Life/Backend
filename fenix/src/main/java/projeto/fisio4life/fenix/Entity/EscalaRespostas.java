package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "escala_respostas")
public class EscalaRespostas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_escala_respostas", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_escala_prontuario", nullable = false)
    private EscalaProntuario escalaProntuario;

    @ManyToOne
    @JoinColumn(name = "fk_escala_perguntas", nullable = false)
    private EscalaPerguntas escalaPerguntas;

    @Column(name = "valor_resposta", nullable = false, length = 45)
    private String valorResposta;

    public EscalaRespostas() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public EscalaProntuario getEscalaProntuario() { return escalaProntuario; }
    public void setEscalaProntuario(EscalaProntuario valor) { this.escalaProntuario = valor; }
    public EscalaPerguntas getEscalaPerguntas() { return escalaPerguntas; }
    public void setEscalaPerguntas(EscalaPerguntas valor) { this.escalaPerguntas = valor; }
    public String getValorResposta() { return valorResposta; }
    public void setValorResposta(String valor) { this.valorResposta = valor; }
}
