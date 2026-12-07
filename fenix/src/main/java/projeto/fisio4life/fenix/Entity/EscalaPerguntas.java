package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "escala_perguntas")
public class EscalaPerguntas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_escala_perguntas", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_escala", nullable = false)
    private Escala escala;

    @Column(name = "titulo_pergunta", nullable = false, length = 45)
    private String tituloPergunta;

    @Column(name = "tipo_dado", nullable = false, length = 45)
    private String tipoDado;

    public EscalaPerguntas() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Escala getEscala() { return escala; }
    public void setEscala(Escala valor) { this.escala = valor; }
    public String getTituloPergunta() { return tituloPergunta; }
    public void setTituloPergunta(String valor) { this.tituloPergunta = valor; }
    public String getTipoDado() { return tipoDado; }
    public void setTipoDado(String valor) { this.tipoDado = valor; }
}
