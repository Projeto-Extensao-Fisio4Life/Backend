package projeto.fisio4life.fenix.Mapper;

import projeto.fisio4life.fenix.Dto.servicoContratadoDto.ServicoContratadoRequestDto;
import projeto.fisio4life.fenix.Dto.servicoContratadoDto.ServicoContratadoResponseDto;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Servico;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ServicoContratadoMapper {

    private ServicoContratadoMapper() {
    }

    public static ServicoContratado toEntity(ServicoContratadoRequestDto dto) {
        ServicoContratado entity = new ServicoContratado();
        Paciente paciente = new Paciente();
        paciente.setId(dto.getIdPaciente());
        entity.setPaciente(paciente);
        Servico servico = new Servico();
        servico.setId(dto.getIdServico());
        entity.setServico(servico);
        entity.setSessoesContratadas(dto.getSessoesContratadas());
        entity.setSessoesUtilizadas(0); // iniciar com 0
        entity.setDataHora(dto.getDataHora() != null ? dto.getDataHora() : LocalDateTime.now());
        entity.setStatusServico(StatusServicoContratadoEnum.fromString(dto.getStatusServico()));
        entity.setObservacao(dto.getObservacao());

        return entity;
    }

    public static ServicoContratadoResponseDto toResponseDto(ServicoContratado entity) {
        ServicoContratadoResponseDto dto = new ServicoContratadoResponseDto();
        dto.setIdServicoContratado(entity.getId());
        dto.setIdPaciente(entity.getPaciente().getId());
        dto.setIdServico(entity.getServico().getId());
        dto.setSessoesContratadas(entity.getSessoesContratadas());
        dto.setSessoesUtilizadas(entity.getSessoesUtilizadas());
        dto.setDataHora(entity.getDataHora());
        dto.setStatusServico(entity.getStatusServico());
        dto.setObservacao(entity.getObservacao());
        return dto;
    }

    public static List<ServicoContratadoResponseDto> toResponseDto(List<ServicoContratado> entities) {
        return entities.stream().map(ServicoContratadoMapper::toResponseDto).collect(Collectors.toList());
    }
}
