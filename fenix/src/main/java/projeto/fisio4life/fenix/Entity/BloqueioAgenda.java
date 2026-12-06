package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;
import projeto.fisio4life.fenix.Entity.BooleanToTinyIntConverter;

import java.time.LocalDateTime;

@Entity
public class BloqueioAgenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bloqueio", nullable = false)
    private Integer id_bloqueio;

    @ManyToOne
    @JoinColumn(name = "fk_fisioterapeuta", nullable = false)
    private Fisioterapeuta fisioterapeuta;

    @ManyToOne
    @JoinColumn(name = "fk_clinica", nullable = true)
    private Clinica clinica;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime data_inicio;

    @Column(name = "data_fim", nullable = false)
    private LocalDateTime data_fim;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "dia_inteiro", nullable = false, columnDefinition = "TINYINT")
    private Boolean dia_inteiro; // stored as TINYINT via converter

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_bloqueio", nullable = false, length = 45)
    private TipoBloqueioEnum tipo_bloqueio;    // Ex: 'COMPROMISSO', 'FERIAS', 'FOLGA'

    public BloqueioAgenda() {
    }

    public Integer getId_bloqueio() {
        return id_bloqueio;
    }

    public void setId_bloqueio(Integer id_bloqueio) {
        this.id_bloqueio = id_bloqueio;
    }

    public Fisioterapeuta getFisioterapeuta() {
        return fisioterapeuta;
    }

    public void setFisioterapeuta(Fisioterapeuta fisioterapeuta) {
        this.fisioterapeuta = fisioterapeuta;
    }

    public Clinica getClinica() {
        return clinica;
    }

    public void setClinica(Clinica clinica) {
        this.clinica = clinica;
    }

    public LocalDateTime getData_inicio() {
        return data_inicio;
    }

    public void setData_inicio(LocalDateTime data_inicio) {
        this.data_inicio = data_inicio;
    }

    public LocalDateTime getData_fim() {
        return data_fim;
    }

    public void setData_fim(LocalDateTime data_fim) {
        this.data_fim = data_fim;
    }

    public Boolean getDia_inteiro() {
        return dia_inteiro;
    }

    public void setDia_inteiro(Boolean dia_inteiro) {
        this.dia_inteiro = dia_inteiro;
    }

    public TipoBloqueioEnum getTipo_bloqueio() {
        return tipo_bloqueio;
    }

    public void setTipo_bloqueio(TipoBloqueioEnum tipo_bloqueio) {
        this.tipo_bloqueio = tipo_bloqueio;
    }
}
