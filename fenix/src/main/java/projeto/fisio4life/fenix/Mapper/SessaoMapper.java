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
        agendamento.setId(dto.getIdAgendamento());

        entity.setAgendamento(agendamento);

        ServicoContratado sc = new ServicoContratado();
        sc.setId(dto.getIdServicoContratado());
        entity.setServicoContratado(sc);

        entity.setDescricao(dto.getDescricao());
        entity.setDataSessao(dto.getDataSessao());
        entity.setStatusSessao(dto.getStatus_sessao());
        entity.setTipoSessao(dto.getTipo_sessao());
        entity.setGeraCobranca(dto.getGera_cobranca());

        entity.setPago(dto.getPago() != null ? dto.getPago() : false);

        return entity;
    }

    public static SessaoResponseDto toResponseDto(Sessao entity) {
        if (entity == null) return null;

        SessaoResponseDto dto = new SessaoResponseDto();
        dto.setIdSessao(entity.getId());
        dto.setAgendamento(AgendamentoMapper.toResponseDto(entity.getAgendamento()));
        if (entity.getServicoContratado() != null) {
            dto.setIdServicoContratado(entity.getServicoContratado().getId());
        }
        dto.setDescricao(entity.getDescricao());
        dto.setDataSessao(entity.getDataSessao());
        dto.setStatus_sessao(entity.getStatusSessao());
        dto.setTipo_sessao(entity.getTipoSessao());
        dto.setGera_cobranca(entity.getGeraCobranca());
        dto.setPago(entity.getPago());

        return dto;
    }

    public static List<SessaoResponseDto> toResponseDto(List<Sessao> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(SessaoMapper::toResponseDto).collect(Collectors.toList());
    }
}
