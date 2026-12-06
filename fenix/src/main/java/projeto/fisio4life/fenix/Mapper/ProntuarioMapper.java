package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.prontuarioDto.ProntuarioRequestDto;
import projeto.fisio4life.fenix.Dto.prontuarioDto.ProntuarioResponseDto;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Prontuario;

public final class ProntuarioMapper {

    private ProntuarioMapper() {}

    public static Prontuario toEntity(ProntuarioRequestDto dto) {
        if (dto == null) return null;

        Prontuario entity = new Prontuario();

        if (dto.getIdPaciente() != null) {
            Paciente ref = new Paciente();
            ref.setId(dto.getIdPaciente());
            entity.setPaciente(ref);
        }
        entity.setStatusProntuario(dto.getStatusProntuario());
        entity.setObservacaoInicial(dto.getObservacaoInicial());

        return entity;
    }

    public static ProntuarioResponseDto toResponseDto(Prontuario entity) {
        if (entity == null) return null;

        ProntuarioResponseDto dto = new ProntuarioResponseDto();
        dto.setIdProntuario(entity.getId());
        if (entity.getPaciente() != null) dto.setIdPaciente(entity.getPaciente().getId());
        dto.setDataAbertura(entity.getDataAbertura());
        dto.setStatusProntuario(entity.getStatusProntuario());
        dto.setObservacaoInicial(entity.getObservacaoInicial());

        return dto;
    }

    public static List<ProntuarioResponseDto> toResponseDto(List<Prontuario> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(ProntuarioMapper::toResponseDto).collect(Collectors.toList());
    }
}
