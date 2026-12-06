package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.evolucaoDto.EvolucaoRequestDto;
import projeto.fisio4life.fenix.Dto.evolucaoDto.EvolucaoResponseDto;
import projeto.fisio4life.fenix.Entity.Evolucao;
import projeto.fisio4life.fenix.Entity.Prontuario;
import projeto.fisio4life.fenix.Entity.Sessao;

public final class EvolucaoMapper {

    private EvolucaoMapper() {}

    public static Evolucao toEntity(EvolucaoRequestDto dto) {
        if (dto == null) return null;

        Evolucao entity = new Evolucao();

        if (dto.getIdSessao() != null) {
            Sessao ref = new Sessao();
            ref.setId(dto.getIdSessao());
            entity.setSessao(ref);
        }
        if (dto.getIdProntuario() != null) {
            Prontuario ref = new Prontuario();
            ref.setId(dto.getIdProntuario());
            entity.setProntuario(ref);
        }
        entity.setDataEvolucao(dto.getDataEvolucao());
        entity.setConduta(dto.getConduta());
        entity.setAvaliacao(dto.getAvaliacao());
        entity.setObservacao(dto.getObservacao());

        return entity;
    }

    public static EvolucaoResponseDto toResponseDto(Evolucao entity) {
        if (entity == null) return null;

        EvolucaoResponseDto dto = new EvolucaoResponseDto();
        dto.setIdEvolucao(entity.getIdEvolucao());
        if (entity.getSessao() != null) dto.setIdSessao(entity.getSessao().getId());
        if (entity.getProntuario() != null) dto.setIdProntuario(entity.getProntuario().getId());
        dto.setDataEvolucao(entity.getDataEvolucao());
        dto.setConduta(entity.getConduta());
        dto.setAvaliacao(entity.getAvaliacao());
        dto.setObservacao(entity.getObservacao());

        return dto;
    }

    public static List<EvolucaoResponseDto> toResponseDto(List<Evolucao> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(EvolucaoMapper::toResponseDto).collect(Collectors.toList());
    }
}
