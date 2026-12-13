package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.agendamentoDto.AgendamentoRequestDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.AgendamentoResponseDto;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.ServicoContratado;

public final class AgendamentoMapper {

    private AgendamentoMapper() {}

    public static Agendamento toEntity(AgendamentoRequestDto dto) {
        if (dto == null) return null;

        Agendamento entity = new Agendamento();

        if (dto.getIdClinica() != null) {
            Clinica ref = new Clinica();
            ref.setId(dto.getIdClinica());
            entity.setClinica(ref);
        }
        if (dto.getIdFisioterapeuta() != null) {
            Fisioterapeuta ref = new Fisioterapeuta();
            ref.setId(dto.getIdFisioterapeuta());
            entity.setFisioterapeuta(ref);
        }
        if (dto.getIdPaciente() != null) {
            Paciente ref = new Paciente();
            ref.setId(dto.getIdPaciente());
            entity.setPaciente(ref);
        }
        if (dto.getIdServicoContratado() != null) {
            ServicoContratado ref = new ServicoContratado();
            ref.setId(dto.getIdServicoContratado());
            entity.setServicoContratado(ref);
        }
        entity.setDataAgendamento(dto.getDataAgendamento());
        entity.setHoraInicio(dto.getHoraInicio());
        entity.setHoraFim(dto.getHoraFim());
        entity.setStatusAgendamento(dto.getStatusAgendamento());
        entity.setObservacao(dto.getObservacao());

        return entity;
    }

    public static AgendamentoResponseDto toResponseDto(Agendamento entity) {
        if (entity == null) return null;

        AgendamentoResponseDto dto = new AgendamentoResponseDto();
        dto.setIdAgendamento(entity.getId());
        if (entity.getClinica() != null) dto.setIdClinica(entity.getClinica().getId());
        if (entity.getFisioterapeuta() != null) dto.setIdFisioterapeuta(entity.getFisioterapeuta().getId());
        if (entity.getPaciente() != null) dto.setIdPaciente(entity.getPaciente().getId());
        if (entity.getServicoContratado() != null) dto.setIdServicoContratado(entity.getServicoContratado().getId());

        if (entity.getClinica() != null) dto.setNomeClinica(entity.getClinica().getNome());
        if (entity.getFisioterapeuta() != null && entity.getFisioterapeuta().getUsuario() != null) {
            dto.setNomeFisioterapeuta(entity.getFisioterapeuta().getUsuario().getNome());
        }
        if (entity.getPaciente() != null && entity.getPaciente().getUsuario() != null) {
            dto.setNomePaciente(entity.getPaciente().getUsuario().getNome());
        }

        dto.setDataAgendamento(entity.getDataAgendamento());
        dto.setHoraInicio(entity.getHoraInicio());
        dto.setHoraFim(entity.getHoraFim());
        dto.setStatusAgendamento(entity.getStatusAgendamento());
        dto.setObservacao(entity.getObservacao());

        return dto;
    }

    public static List<AgendamentoResponseDto> toResponseDto(List<Agendamento> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(AgendamentoMapper::toResponseDto).collect(Collectors.toList());
    }
}

