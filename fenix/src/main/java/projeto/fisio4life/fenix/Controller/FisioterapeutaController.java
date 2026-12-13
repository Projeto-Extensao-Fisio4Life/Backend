package projeto.fisio4life.fenix.Controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projeto.fisio4life.fenix.Dto.fisioterapeutaDto.FisioterapeutaRequestDto;
import projeto.fisio4life.fenix.Dto.fisioterapeutaDto.FisioterapeutaResponseDto;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Mapper.FisioterapeutaMapper;
import projeto.fisio4life.fenix.Service.FisioterapeutaService;

@RestController
@RequestMapping("/api/fisioterapeutas")
public class FisioterapeutaController {

    private final FisioterapeutaService service;

    public FisioterapeutaController(FisioterapeutaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FisioterapeutaResponseDto> salvar(@Valid @RequestBody FisioterapeutaRequestDto dto) {
        Fisioterapeuta salvo = service.salvar(FisioterapeutaMapper.toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(FisioterapeutaMapper.toResponseDto(salvo));
    }

    @GetMapping
    public ResponseEntity<List<FisioterapeutaResponseDto>> listarTodos(
            @RequestParam(required = false) Integer idClinica,
            @RequestParam(required = false) String nome) {
        List<Fisioterapeuta> entities = service.listarTodos(idClinica, nome);
        if (entities.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(FisioterapeutaMapper.toResponseDto(entities));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FisioterapeutaResponseDto> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(FisioterapeutaMapper.toResponseDto(service.buscarPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FisioterapeutaResponseDto> atualizar(@PathVariable Integer id, @Valid @RequestBody FisioterapeutaRequestDto dto) {
        Fisioterapeuta atualizado = service.atualizar(id, FisioterapeutaMapper.toEntity(dto));
        return ResponseEntity.ok(FisioterapeutaMapper.toResponseDto(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

}
