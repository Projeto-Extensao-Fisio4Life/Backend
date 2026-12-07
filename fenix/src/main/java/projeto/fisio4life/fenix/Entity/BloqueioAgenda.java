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
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_fisioterapeuta", nullable = false)
    private Fisioterapeuta fisioterapeuta;

    @ManyToOne
    @JoinColumn(name = "fk_clinica", nullable = true)
    private Clinica clinica;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    @Column(name = "data_fim", nullable = false)
    private LocalDateTime dataFim;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "dia_inteiro", nullable = false, columnDefinition = "TINYINT")
    private Boolean diaInteiro; // stored as TINYINT via converter

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_bloqueio", nullable = false, length = 45)
    private TipoBloqueioEnum tipoBloqueio;    // Ex: 'COMPROMISSO', 'FERIAS', 'FOLGA'

    public BloqueioAgenda() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDateTime dataFim) {
        this.dataFim = dataFim;
    }

    public Boolean getDiaInteiro() {
        return diaInteiro;
    }

    public void setDiaInteiro(Boolean diaInteiro) {
        this.diaInteiro = diaInteiro;
    }

    public TipoBloqueioEnum getTipoBloqueio() {
        return tipoBloqueio;
    }

    public void setTipoBloqueio(TipoBloqueioEnum tipoBloqueio) {
        this.tipoBloqueio = tipoBloqueio;
    }
}
