package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paciente", nullable = false)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "fk_usuario", nullable = false, unique = true)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "fk_fisioterapeuta_responsavel", nullable = true)
    private Fisioterapeuta fisioterapeutaResponsavel;

    @Column(name = "cpf", nullable = false, length = 11)
    private String cpf;

    @Convert(converter = BooleanToTinyIntConverter.class)
    @Column(name = "permite_atendimento_grupo", nullable = false)
    private Boolean permiteAtendimentoGrupo;

    public Paciente() {}
    public Integer getId() { return id; }
    public void setId(Integer valor) { this.id = valor; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario valor) { this.usuario = valor; }
    public Fisioterapeuta getFisioterapeutaResponsavel() { return fisioterapeutaResponsavel; }
    public void setFisioterapeutaResponsavel(Fisioterapeuta valor) { this.fisioterapeutaResponsavel = valor; }
    public String getCpf() { return cpf; }
    public void setCpf(String valor) { this.cpf = valor; }
    public Boolean getPermiteAtendimentoGrupo() { return permiteAtendimentoGrupo; }
    public void setPermiteAtendimentoGrupo(Boolean valor) { this.permiteAtendimentoGrupo = valor; }
}
