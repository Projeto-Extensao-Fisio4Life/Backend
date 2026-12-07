package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;

import projeto.fisio4life.fenix.Dto.fisioterapeutaDto.FisioterapeutaRequestDto;
import projeto.fisio4life.fenix.Dto.fisioterapeutaDto.FisioterapeutaResponseDto;
import projeto.fisio4life.fenix.Dto.usuarioDto.UsuarioRequestDto;
import projeto.fisio4life.fenix.Entity.Endereco;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Usuario;
import projeto.fisio4life.fenix.Enum.TipoUsuarioEnum;

public final class FisioterapeutaMapper {

    private FisioterapeutaMapper() {}

    public static Fisioterapeuta toEntity(FisioterapeutaRequestDto dto) {
        if (dto == null) {
            return null;
        }

        Fisioterapeuta entity = new Fisioterapeuta();

        if (dto.getUsuario() != null) {

            UsuarioRequestDto usuarioRequestDto = dto.getUsuario();

            Usuario usuario = new Usuario();

            if (usuarioRequestDto.getEndereco() != null) {
                Endereco endereco = new Endereco();

                endereco.setBairro(usuarioRequestDto.getEndereco().getBairro());
                endereco.setCep(usuarioRequestDto.getEndereco().getCep());
                endereco.setCidade(usuarioRequestDto.getEndereco().getCidade());
                endereco.setLogradouro(usuarioRequestDto.getEndereco().getLogradouro());
                endereco.setEstado(usuarioRequestDto.getEndereco().getEstado());
                endereco.setNumero(usuarioRequestDto.getEndereco().getNumero());

                usuario.setEndereco(endereco);
            }

            usuario.setNome(usuarioRequestDto.getNome());
            usuario.setDataNascimento(usuarioRequestDto.getDataNascimento());
            usuario.setEmail(usuarioRequestDto.getEmail());
            usuario.setCelular(usuarioRequestDto.getCelular());
            usuario.setTelefone(usuarioRequestDto.getTelefone());
            usuario.setSenha(usuarioRequestDto.getSenha());
            usuario.setStatusUsuario(usuarioRequestDto.getStatusUsuario());

            if (usuarioRequestDto.getTipoUsuario() == TipoUsuarioEnum.DONO_CLINICA) {
                usuario.setTipoUsuario(TipoUsuarioEnum.DONO_CLINICA);
            } else {
                usuario.setTipoUsuario(TipoUsuarioEnum.FISIOTERAPEUTA);
            }

            entity.setUsuario(usuario);
        }

        entity.setCrefito(dto.getCrefito());
        entity.setEspecialidade(dto.getEspecialidade());
        entity.setCnpj(dto.getCnpj());

        return entity;
    }

    public static FisioterapeutaResponseDto toResponseDto(Fisioterapeuta entity) {
        if (entity == null) {
            return null;
        }

        FisioterapeutaResponseDto dto = new FisioterapeutaResponseDto();

        dto.setIdFisioterapeuta(entity.getId());

        dto.setUsuario(UsuarioMapper.toResponseDto(entity.getUsuario()));

        dto.setCrefito(entity.getCrefito());
        dto.setEspecialidade(entity.getEspecialidade());
        dto.setCnpj(entity.getCnpj());

        return dto;
    }

    public static List<FisioterapeutaResponseDto> toResponseDto(
            List<Fisioterapeuta> entities) {

        if (entities == null || entities.isEmpty()) {
            return List.of();
        }

        return entities.stream()
                .map(FisioterapeutaMapper::toResponseDto)
                .collect(Collectors.toList());
    }
}
