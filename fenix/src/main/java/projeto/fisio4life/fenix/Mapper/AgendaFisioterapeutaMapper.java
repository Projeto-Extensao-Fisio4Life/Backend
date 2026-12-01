package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaRequestDto;
import projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaResponseDto;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;

public final class AgendaFisioterapeutaMapper {

    private AgendaFisioterapeutaMapper() {}

    public static AgendaFisioterapeuta toEntity(AgendaFisioterapeutaRequestDto dto) {
        if (dto == null) return null;

        AgendaFisioterapeuta entity = new AgendaFisioterapeuta();

        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId_fisioterapeuta(dto.getIdFisioterapeuta());

        Clinica clinica = new Clinica();
        clinica.setId_clinica(dto.getIdClinica());

        entity.setFisioterapeuta(fisioterapeuta);
        entity.setClinica(clinica);
        entity.setDiaSemana(dto.getDiaSemana());
        entity.setTipoRegra(dto.getTipoRegra());
        entity.setDataAgenda(dto.getDataAgenda());
        entity.setHoraInicio(dto.getHoraInicio());
        entity.setHoraFim(dto.getHoraFim());

        return entity;
    }

    public static AgendaFisioterapeutaResponseDto toResponseDto(AgendaFisioterapeuta entity) {
        if (entity == null) return null;

        AgendaFisioterapeutaResponseDto dto = new AgendaFisioterapeutaResponseDto();

        dto.setIdAgendaFisioterapeuta(entity.getId_agenda_fisioterapeuta());
        dto.setIdFisioterapeuta(entity.getFisioterapeuta().getId_fisioterapeuta());
        dto.setIdClinica(entity.getClinica().getId_clinica());
        dto.setDiaSemana(entity.getDiaSemana());
        dto.setTipoRegra(entity.getTipoRegra());
        dto.setDataAgenda(entity.getDataAgenda());
        dto.setHoraInicio(entity.getHoraInicio());
        dto.setHoraFim(entity.getHoraFim());

        return dto;
    }

    public static List<AgendaFisioterapeutaResponseDto> toResponseDto(List<AgendaFisioterapeuta> entities) {
        return entities.stream()
                .map(AgendaFisioterapeutaMapper::toResponseDto)
                .collect(Collectors.toList());
    }
}
