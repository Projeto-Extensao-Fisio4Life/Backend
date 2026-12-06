package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "agenda_fisioterapeuta")
public class AgendaFisioterapeuta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agenda_fisioterapeuta", nullable = false)
    private Integer id_agenda_fisioterapeuta;

    @ManyToOne
    @JoinColumn(name = "fk_fisioterapeuta", nullable = false)
    private Fisioterapeuta fisioterapeuta;

    @ManyToOne
    @JoinColumn(name = "fk_clinica", nullable = false)
    private Clinica clinica;

    @Column(name = "dia_semana")
    private Integer diaSemana; // 1 = Domingo, 2 = Segunda, 3 = Terça, 4 = Quarta, 5 = Quinta, 6 = Sexta e 7 = Sábado nullable para exceções

    @Column(name = "tipo_regra", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TipoRegraAgendaFisioterapeutaEnum tipoRegra;

    @Column(name = "data_agenda")
    private LocalDate dataAgenda; // nullable para regras semanais

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fim", nullable = false)
    private LocalTime horaFim;

    public Integer getId_agenda_fisioterapeuta() {
        return id_agenda_fisioterapeuta;
    }

    public void setId_agenda_fisioterapeuta(Integer id_agenda_fisioterapeuta) {
        this.id_agenda_fisioterapeuta = id_agenda_fisioterapeuta;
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

    public Integer getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(Integer diaSemana) {
        this.diaSemana = diaSemana;
    }

    public TipoRegraAgendaFisioterapeutaEnum getTipoRegra() {
        return tipoRegra;
    }

    public void setTipoRegra(TipoRegraAgendaFisioterapeutaEnum tipoRegra) {
        this.tipoRegra = tipoRegra;
    }

    public LocalDate getDataAgenda() {
        return dataAgenda;
    }

    public void setDataAgenda(LocalDate dataAgenda) {
        this.dataAgenda = dataAgenda;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }
}
