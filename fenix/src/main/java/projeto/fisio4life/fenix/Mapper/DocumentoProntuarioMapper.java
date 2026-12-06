package projeto.fisio4life.fenix.Mapper;

import java.util.List;
import java.util.stream.Collectors;
import projeto.fisio4life.fenix.Dto.documentoProntuarioDto.DocumentoProntuarioRequestDto;
import projeto.fisio4life.fenix.Dto.documentoProntuarioDto.DocumentoProntuarioResponseDto;
import projeto.fisio4life.fenix.Entity.DocumentoProntuario;
import projeto.fisio4life.fenix.Entity.Prontuario;

public final class DocumentoProntuarioMapper {

    private DocumentoProntuarioMapper() {}

    public static DocumentoProntuario toEntity(DocumentoProntuarioRequestDto dto) {
        if (dto == null) return null;

        DocumentoProntuario entity = new DocumentoProntuario();

        if (dto.getIdProntuario() != null) {
            Prontuario ref = new Prontuario();
            ref.setId(dto.getIdProntuario());
            entity.setProntuario(ref);
        }
        entity.setNomeArquivo(dto.getNomeArquivo());
        entity.setTipoDocumento(dto.getTipoDocumento());
        entity.setS3Key(dto.getS3Key());
        entity.setUrlDocumento(dto.getUrlDocumento());
        entity.setDataUpload(dto.getDataUpload());

        return entity;
    }

    public static DocumentoProntuarioResponseDto toResponseDto(DocumentoProntuario entity) {
        if (entity == null) return null;

        DocumentoProntuarioResponseDto dto = new DocumentoProntuarioResponseDto();
        dto.setIdDocumento(entity.getId());
        if (entity.getProntuario() != null) dto.setIdProntuario(entity.getProntuario().getId());
        dto.setNomeArquivo(entity.getNomeArquivo());
        dto.setTipoDocumento(entity.getTipoDocumento());
        dto.setS3Key(entity.getS3Key());
        dto.setUrlDocumento(entity.getUrlDocumento());
        dto.setDataUpload(entity.getDataUpload());

        return dto;
    }

    public static List<DocumentoProntuarioResponseDto> toResponseDto(List<DocumentoProntuario> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(DocumentoProntuarioMapper::toResponseDto).collect(Collectors.toList());
    }
}
