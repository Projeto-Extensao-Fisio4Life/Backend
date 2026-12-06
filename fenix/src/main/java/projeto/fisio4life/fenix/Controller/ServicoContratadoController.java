package projeto.fisio4life.fenix.Controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projeto.fisio4life.fenix.Dto.servicoContratadoDto.ServicoContratadoRequestDto;
import projeto.fisio4life.fenix.Dto.servicoContratadoDto.ServicoContratadoResponseDto;
import projeto.fisio4life.fenix.Mapper.ServicoContratadoMapper;
import projeto.fisio4life.fenix.Service.ServicoContratadoService;

import java.util.List;

@RestController
@RequestMapping("/api/servicos-contratados")
public class ServicoContratadoController {

    private final ServicoContratadoService service;

    public ServicoContratadoController(ServicoContratadoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ServicoContratadoResponseDto> salvar(@Valid @RequestBody ServicoContratadoRequestDto dto) {
        return ResponseEntity.ok(ServicoContratadoMapper.toResponseDto(service.salvar(ServicoContratadoMapper.toEntity(dto))));
    }

    @GetMapping
    public ResponseEntity<List<ServicoContratadoResponseDto>> listarPorPaciente(
            @RequestParam Integer pacienteId
    ) {
        return ResponseEntity.ok(ServicoContratadoMapper.toResponseDto(service.listarPorPaciente(pacienteId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicoContratadoResponseDto> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(ServicoContratadoMapper.toResponseDto(service.buscarPorId(id)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ServicoContratadoResponseDto> atualizar(@PathVariable Integer id,
        @RequestBody ServicoContratadoRequestDto dto) {
        return ResponseEntity.ok(ServicoContratadoMapper.toResponseDto(service.atualizar(id, ServicoContratadoMapper.toEntity(dto))));
    }
}
