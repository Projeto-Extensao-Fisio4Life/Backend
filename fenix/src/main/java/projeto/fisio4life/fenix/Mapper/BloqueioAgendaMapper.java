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
        fisioterapeuta.setId_fisioterapeuta(dto.getIdFisioterapeuta());
        entity.setFisioterapeuta(fisioterapeuta);

        if (dto.getIdClinica() != null) {
            Clinica clinica = new Clinica();
            clinica.setId_clinica(dto.getIdClinica());
            entity.setClinica(clinica);
        } else {
            entity.setClinica(null);
        }

        entity.setData_inicio(dto.getDataInicio());
        entity.setData_fim(dto.getDataFim());
        entity.setDia_inteiro(dto.getDiaInteiro());
        entity.setTipo_bloqueio(dto.getTipoBloqueio());

        return entity;
    }

    public static BloqueioAgendaResponseDto toResponseDto(BloqueioAgenda entity) {
        if (entity == null) return null;

        BloqueioAgendaResponseDto dto = new BloqueioAgendaResponseDto();

        dto.setIdBloqueio(entity.getId_bloqueio());
        dto.setIdFisioterapeuta(entity.getFisioterapeuta().getId_fisioterapeuta());
        dto.setIdClinica(entity.getClinica() != null ? entity.getClinica().getId_clinica() : null);
        dto.setDataInicio(entity.getData_inicio());
        dto.setDataFim(entity.getData_fim());
        dto.setDiaInteiro(entity.getDia_inteiro());
        dto.setTipoBloqueio(entity.getTipo_bloqueio());

        return dto;
    }

    public static List<BloqueioAgendaResponseDto> toResponseDto(List<BloqueioAgenda> entities) {
        return entities.stream()
                .map(BloqueioAgendaMapper::toResponseDto)
                .collect(Collectors.toList());
    }

}
