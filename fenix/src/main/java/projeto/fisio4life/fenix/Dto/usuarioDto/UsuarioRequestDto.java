package projeto.fisio4life.fenix.Dto.usuarioDto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import projeto.fisio4life.fenix.Dto.enderecoDto.EnderecoRequestDto;
import projeto.fisio4life.fenix.Enum.StatusUsuarioEnum;
import projeto.fisio4life.fenix.Enum.TipoUsuarioEnum;

import java.time.LocalDate;

public class UsuarioRequestDto {

    @Valid
    @NotNull
    private EnderecoRequestDto endereco;

    @NotBlank
    @Size(max = 255)
    private String nome;

    @NotNull
    @Past
    private LocalDate dataNascimento;

    @NotBlank
    @Size(min = 8, max = 60)
    private String senha;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 13, max = 14)
    private String celular;

    @Size(min = 12, max = 13, message = "O telefone deve possuir entre 12 e 13 dígitos.")
    private String telefone;

    @NotNull
    private TipoUsuarioEnum tipoUsuario;

    @NotNull
    private StatusUsuarioEnum statusUsuario;

    public UsuarioRequestDto() {}

    public EnderecoRequestDto getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequestDto endereco) {
        this.endereco = endereco;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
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

    public StatusUsuarioEnum getStatusUsuario() {
        return statusUsuario;
    }

    public void setStatusUsuario(StatusUsuarioEnum statusUsuario) {
        this.statusUsuario = statusUsuario;
    }
}
