package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.bloqueioAgenda.BloqueioAgendaRequestDto;
import projeto.fisio4life.fenix.Dto.bloqueioAgenda.BloqueioAgendaResponseDto;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;

public final class BloqueioAgendaMapper {

    private BloqueioAgendaMapper() {}

    public static BloqueioAgenda toEntity(BloqueioAgendaRequestDto dto) {
        if (dto == null) return null;

        BloqueioAgenda entity = new BloqueioAgenda();

        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId(dto.getIdFisioterapeuta());
        entity.setFisioterapeuta(fisioterapeuta);

        if (dto.getIdClinica() != null) {
            Clinica clinica = new Clinica();
            clinica.setId(dto.getIdClinica());
            entity.setClinica(clinica);
        } else {
            entity.setClinica(null);
        }

        entity.setDataInicio(dto.getDataInicio());
        entity.setDataFim(dto.getDataFim());
        entity.setDiaInteiro(dto.getDiaInteiro());
        entity.setTipoBloqueio(dto.getTipoBloqueio());

        return entity;
    }

    public static BloqueioAgendaResponseDto toResponseDto(BloqueioAgenda entity) {
        if (entity == null) return null;

        BloqueioAgendaResponseDto dto = new BloqueioAgendaResponseDto();

        dto.setIdBloqueio(entity.getId());
        dto.setIdFisioterapeuta(entity.getFisioterapeuta().getId());
        dto.setIdClinica(entity.getClinica() != null ? entity.getClinica().getId() : null);
        dto.setDataInicio(entity.getDataInicio());
        dto.setDataFim(entity.getDataFim());
        dto.setDiaInteiro(entity.getDiaInteiro());
        dto.setTipoBloqueio(entity.getTipoBloqueio());

        return dto;
    }

    public static List<BloqueioAgendaResponseDto> toResponseDto(List<BloqueioAgenda> entities) {
        return entities.stream()
                .map(BloqueioAgendaMapper::toResponseDto)
                .collect(Collectors.toList());
    }

}
