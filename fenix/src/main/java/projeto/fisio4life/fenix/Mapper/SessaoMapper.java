package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.sessaoDto.SessaoRequestDto;
import projeto.fisio4life.fenix.Dto.sessaoDto.SessaoResponseDto;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Entity.Sessao;

public final class SessaoMapper {

    private SessaoMapper() {}

    public static Sessao toEntity(SessaoRequestDto dto) {
        if (dto == null) return null;

        Sessao entity = new Sessao();

        Agendamento agendamento = new Agendamento();
        agendamento.setId_agendamento(dto.getIdAgendamento());

        entity.setAgendamento(agendamento);

        ServicoContratado sc = new ServicoContratado();
        sc.setId_servico_contratado(dto.getIdServicoContratado());
        entity.setServico_contratado(sc);

        entity.setDescricao(dto.getDescricao());
        entity.setData_sessao(dto.getDataSessao());
        entity.setStatus_sessao(dto.getStatus_sessao());
        entity.setTipo_sessao(dto.getTipo_sessao());
        entity.setGera_cobranca(dto.getGera_cobranca());

        entity.setPago(dto.getPago() != null ? dto.getPago() : false);

        return entity;
    }

    public static SessaoResponseDto toResponseDto(Sessao entity) {
        if (entity == null) return null;

        SessaoResponseDto dto = new SessaoResponseDto();
        dto.setIdSessao(entity.getId_sessao());
        dto.setAgendamento(AgendamentoMapper.toResponseDto(entity.getAgendamento()));
        if (entity.getServico_contratado() != null) {
            dto.setIdServicoContratado(entity.getServico_contratado().getId_servico_contratado());
        }
        dto.setDescricao(entity.getDescricao());
        dto.setDataSessao(entity.getData_sessao());
        dto.setStatus_sessao(entity.getStatus_sessao());
        dto.setTipo_sessao(entity.getTipo_sessao());
        dto.setGera_cobranca(entity.getGera_cobranca());
        dto.setPago(entity.getPago());

        return dto;
    }

    public static List<SessaoResponseDto> toResponseDto(List<Sessao> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(SessaoMapper::toResponseDto).collect(Collectors.toList());
    }
}
