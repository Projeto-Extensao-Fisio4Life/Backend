package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.escalaRespostasDto.EscalaRespostasRequestDto;
import projeto.fisio4life.fenix.Dto.escalaRespostasDto.EscalaRespostasResponseDto;
import projeto.fisio4life.fenix.Entity.EscalaPerguntas;
import projeto.fisio4life.fenix.Entity.EscalaProntuario;
import projeto.fisio4life.fenix.Entity.EscalaRespostas;

public final class EscalaRespostasMapper {

    private EscalaRespostasMapper() {}

    public static EscalaRespostas toEntity(EscalaRespostasRequestDto dto) {
        if (dto == null) return null;

        EscalaRespostas entity = new EscalaRespostas();

        if (dto.getIdEscalaProntuario() != null) {
            EscalaProntuario ref = new EscalaProntuario();
            ref.setId(dto.getIdEscalaProntuario());
            entity.setEscalaProntuario(ref);
        }
        if (dto.getIdEscalaPerguntas() != null) {
            EscalaPerguntas ref = new EscalaPerguntas();
            ref.setId(dto.getIdEscalaPerguntas());
            entity.setEscalaPerguntas(ref);
        }
        entity.setValorResposta(dto.getValorResposta());

        return entity;
    }

    public static EscalaRespostasResponseDto toResponseDto(EscalaRespostas entity) {
        if (entity == null) return null;

        EscalaRespostasResponseDto dto = new EscalaRespostasResponseDto();
        dto.setIdEscalaRespostas(entity.getId());
        if (entity.getEscalaProntuario() != null) dto.setIdEscalaProntuario(entity.getEscalaProntuario().getId());
        if (entity.getEscalaPerguntas() != null) dto.setIdEscalaPerguntas(entity.getEscalaPerguntas().getId());
        dto.setValorResposta(entity.getValorResposta());

        return dto;
    }

    public static List<EscalaRespostasResponseDto> toResponseDto(List<EscalaRespostas> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(EscalaRespostasMapper::toResponseDto).collect(Collectors.toList());
    }
}
