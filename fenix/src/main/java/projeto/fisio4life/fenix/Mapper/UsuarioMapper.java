package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.usuarioDto.UsuarioRequestDto;
import projeto.fisio4life.fenix.Dto.usuarioDto.UsuarioResponseDto;
import projeto.fisio4life.fenix.Entity.Usuario;

public final class UsuarioMapper {

    private UsuarioMapper() {}

    public static Usuario toEntity(UsuarioRequestDto dto) {
        if (dto == null) return null;

        Usuario entity = new Usuario();
        entity.setEndereco(EnderecoMapper.toEntity(dto.getEndereco()));
        entity.setNome(dto.getNome());
        entity.setDataNascimento(dto.getDataNascimento());
        entity.setEmail(dto.getEmail());
        entity.setCelular(dto.getCelular());
        entity.setTelefone(dto.getTelefone());
        entity.setSenha(dto.getSenha());
        entity.setTipoUsuario(dto.getTipoUsuario());
        entity.setStatusUsuario(dto.getStatusUsuario());

        return entity;
    }

    public static UsuarioResponseDto toResponseDto(Usuario entity) {
        if (entity == null) return null;

        UsuarioResponseDto dto = new UsuarioResponseDto();
        dto.setIdUsuario(entity.getId());
        dto.setEndereco(EnderecoMapper.toResponseDto(entity.getEndereco()));
        dto.setNome(entity.getNome());
        dto.setEmail(entity.getEmail());
        dto.setCelular(entity.getCelular());
        dto.setTelefone(entity.getTelefone());
        dto.setDataNascimento(entity.getDataNascimento());
        dto.setTipoUsuario(entity.getTipoUsuario());
        dto.setDataCadastro(entity.getDataCadastro());
        dto.setStatusUsuario(entity.getStatusUsuario());
        return dto;
    }

    public static List<UsuarioResponseDto> toResponseDto(List<Usuario> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(UsuarioMapper::toResponseDto).collect(Collectors.toList());
    }
}