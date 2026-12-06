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
        paciente.setId_paciente(dto.getIdPaciente());
        entity.setPaciente(paciente);
        Servico servico = new Servico();
        servico.setId_servico(dto.getIdServico());
        entity.setServico(servico);
        entity.setSessoes_contratadas(dto.getSessoesContratadas());
        entity.setSessoes_utilizadas(0); // iniciar com 0
        entity.setData_hora(dto.getDataHora() != null ? dto.getDataHora() : LocalDateTime.now());
        entity.setStatus_servico(StatusServicoContratadoEnum.fromString(dto.getStatusServico()));
        entity.setObservacao(dto.getObservacao());

        return entity;
    }

    public static ServicoContratadoResponseDto toResponseDto(ServicoContratado entity) {
        ServicoContratadoResponseDto dto = new ServicoContratadoResponseDto();
        dto.setIdServicoContratado(entity.getId_servico_contratado());
        dto.setIdPaciente(entity.getPaciente().getId_paciente());
        dto.setIdServico(entity.getServico().getId_servico());
        dto.setSessoesContratadas(entity.getSessoes_contratadas());
        dto.setSessoesUtilizadas(entity.getSessoes_utilizadas());
        dto.setDataHora(entity.getData_hora());
        dto.setStatusServico(entity.getStatus_servico());
        dto.setObservacao(entity.getObservacao());
        return dto;
    }

    public static List<ServicoContratadoResponseDto> toResponseDto(List<ServicoContratado> entities) {
        return entities.stream().map(ServicoContratadoMapper::toResponseDto).collect(Collectors.toList());
    }
}
