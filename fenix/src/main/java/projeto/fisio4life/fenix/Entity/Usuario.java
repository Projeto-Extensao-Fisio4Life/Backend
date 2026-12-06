package projeto.fisio4life.fenix.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CollectionIdJdbcTypeCode;
import org.hibernate.type.descriptor.jdbc.TinyIntAsSmallIntJdbcType;
import projeto.fisio4life.fenix.Enum.StatusUsuarioEnum;
import projeto.fisio4life.fenix.Enum.TipoUsuarioEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario", nullable = false)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_endereco", nullable = false)
    private Endereco endereco;

    @Column(name = "nome", nullable = false, length = 255)
    private String nome;

    @Column(name = "senha", nullable = false, length = 60)
    private String senha;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "celular", nullable = false, length = 14)
    private String celular;

    @Column(name = "telefone", nullable = true, length = 14)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_usuario", nullable = false, length = 45)
    private TipoUsuarioEnum tipoUsuario;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDateTime dataCadastro;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status_usuario", nullable = false, columnDefinition = "TINYINT")
    private StatusUsuarioEnum statusUsuario;

    public Usuario() {
    }

    public Usuario(Integer id, Endereco endereco, String nome, String senha, String email, String celular, String telefone, TipoUsuarioEnum tipoUsuario, LocalDate dataNascimento, LocalDateTime dataCadastro, StatusUsuarioEnum statusUsuario) {
        this.id = id;
        this.endereco = endereco;
        this.nome = nome;
        this.senha = senha;
        this.email = email;
        this.celular = celular;
        this.telefone = telefone;
        this.tipoUsuario = tipoUsuario;
        this.dataNascimento = dataNascimento;
        this.dataCadastro = dataCadastro;
        this.statusUsuario = statusUsuario;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public TipoUsuarioEnum getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuarioEnum tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public StatusUsuarioEnum getStatusUsuario() {
        return statusUsuario;
    }

    public void setStatusUsuario(StatusUsuarioEnum statusUsuario) {
        this.statusUsuario = statusUsuario;
    }
}
