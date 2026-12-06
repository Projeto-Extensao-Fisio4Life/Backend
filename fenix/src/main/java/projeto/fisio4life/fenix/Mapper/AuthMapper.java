package projeto.fisio4life.fenix.Mapper;

import projeto.fisio4life.fenix.Dto.authDto.AuthFisioterapeutaResponseDto;
import projeto.fisio4life.fenix.Dto.authDto.AuthPacienteResponseDto;
import projeto.fisio4life.fenix.Dto.authDto.AuthResponseDto;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Usuario;

public class AuthMapper {


    public static AuthResponseDto toResponse(Usuario usuario, Fisioterapeuta fisioterapeuta, String token) {
        return new AuthFisioterapeutaResponseDto(
                usuario.getId(),
                usuario.getEndereco().getId(),
                usuario.getNome(),
                usuario.getDataNascimento(),
                usuario.getEmail(),
                usuario.getCelular(),
                usuario.getTelefone(),
                usuario.getTipoUsuario(),
                usuario.getDataCadastro(),
                usuario.getStatusUsuario(),
                token,
                fisioterapeuta.getId(),
                fisioterapeuta.getCrefito(),
                fisioterapeuta.getEspecialidade(),
                fisioterapeuta.getCnpj()
        );

    }
    public static AuthResponseDto toResponse(Usuario usuario, String token) {
        return new AuthResponseDto(
                usuario.getId(),
                usuario.getEndereco().getId(),
                usuario.getNome(),
                usuario.getDataNascimento(),
                usuario.getEmail(),
                usuario.getCelular(),
                usuario.getTelefone(),
                usuario.getTipoUsuario(),
                usuario.getDataCadastro(),
                usuario.getStatusUsuario(),
                token
        );

    }

    public static AuthResponseDto toResponse(Usuario usuario, Paciente paciente, String token) {
        return new AuthPacienteResponseDto(
                usuario.getId(),
                usuario.getEndereco().getId(),
                usuario.getNome(),
                usuario.getDataNascimento(),
                usuario.getEmail(),
                usuario.getCelular(),
                usuario.getTelefone(),
                usuario.getTipoUsuario(),
                usuario.getDataCadastro(),
                usuario.getStatusUsuario(),
                token,
                paciente.getId(),
                paciente.getCpf(),
                paciente.getPermiteAtendimentoGrupo()
        );

    }


}
