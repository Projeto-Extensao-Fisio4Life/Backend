package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.pacienteDto.PacienteRequestDto;
import projeto.fisio4life.fenix.Dto.pacienteDto.PacienteResponseDto;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Usuario;

public final class PacienteMapper {

    private PacienteMapper() {}

    public static Paciente toEntity(PacienteRequestDto dto) {
        if (dto == null) return null;

        Paciente entity = new Paciente();

        entity.setUsuario(UsuarioMapper.toEntity(dto.getUsuario()));
        entity.setCpf(dto.getCpf());
        entity.setPermiteAtendimentoGrupo(dto.getPermiteAtendimentoGrupo());

        return entity;
    }

    public static PacienteResponseDto toResponseDto(Paciente entity) {
        if (entity == null) return null;

        PacienteResponseDto dto = new PacienteResponseDto();
        dto.setIdPaciente(entity.getId());
        dto.setUsuario(UsuarioMapper.toResponseDto(entity.getUsuario()));
        if (entity.getFisioterapeutaResponsavel() != null) {
            dto.setIdFisioterapeutaResponsavel(entity.getFisioterapeutaResponsavel().getId());
            if (entity.getFisioterapeutaResponsavel().getUsuario() != null) {
                dto.setNomeFisioterapeutaResponsavel(
                        entity.getFisioterapeutaResponsavel().getUsuario().getNome());
            }
        }
        dto.setCpf(entity.getCpf());
        dto.setPermiteAtendimentoGrupo(entity.getPermiteAtendimentoGrupo());

        return dto;
    }

    public static List<PacienteResponseDto> toResponseDto(List<Paciente> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(PacienteMapper::toResponseDto).collect(Collectors.toList());
    }
}
