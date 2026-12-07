package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "escala_prontuario")
public class EscalaProntuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_escala_prontuario", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_prontuario", nullable = false)
    private Prontuario prontuario;

    @ManyToOne
    @JoinColumn(name = "fk_escala", nullable = false)
    private Escala escala;

    @Column(name = "data_resposta", nullable = false)
    private LocalDateTime dataResposta;

    public EscalaProntuario() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Prontuario getProntuario() { return prontuario; }
    public void setProntuario(Prontuario valor) { this.prontuario = valor; }
    public Escala getEscala() { return escala; }
    public void setEscala(Escala valor) { this.escala = valor; }
    public LocalDateTime getDataResposta() { return dataResposta; }
    public void setDataResposta(LocalDateTime valor) { this.dataResposta = valor; }
}
