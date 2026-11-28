package projeto.fisio4life.fenix.Controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaRequestDto;
import projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaResponseDto;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Mapper.AgendaFisioterapeutaMapper;
import projeto.fisio4life.fenix.Service.AgendaFisioterapeutaService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/agenda-fisioterapeuta")
public class AgendaFisioterapeutaController {

    private final AgendaFisioterapeutaService service;

    public AgendaFisioterapeutaController(AgendaFisioterapeutaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AgendaFisioterapeutaResponseDto> salvar(@Valid @RequestBody AgendaFisioterapeutaRequestDto dto) {
        AgendaFisioterapeuta entidade = AgendaFisioterapeutaMapper.toEntity(dto);
        AgendaFisioterapeuta salvo = service.salvar(entidade);
        AgendaFisioterapeutaResponseDto responseDto = AgendaFisioterapeutaMapper.toResponseDto(salvo);
        responseDto.setAlertasAgendamento(service.verificarConflitos(salvo, null));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<AgendaFisioterapeutaResponseDto>> listarTodos() {
        List<AgendaFisioterapeuta> lista = service.listarTodos();
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        List<AgendaFisioterapeutaResponseDto> dtoList = lista.stream()
                .map(AgendaFisioterapeutaMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgendaFisioterapeutaResponseDto> buscarPorId(@PathVariable Integer id) {
        AgendaFisioterapeuta entidade = service.buscarPorId(id);
        AgendaFisioterapeutaResponseDto dto = AgendaFisioterapeutaMapper.toResponseDto(entidade);
        dto.setAlertasAgendamento(service.verificarConflitos(entidade, id));
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgendaFisioterapeutaResponseDto> atualizar(@PathVariable Integer id, @Valid @RequestBody AgendaFisioterapeutaRequestDto dto) {
        AgendaFisioterapeuta entidade = AgendaFisioterapeutaMapper.toEntity(dto);
        AgendaFisioterapeuta atualizado = service.atualizar(id, entidade);
        AgendaFisioterapeutaResponseDto responseDto = AgendaFisioterapeutaMapper.toResponseDto(atualizado);
        responseDto.setAlertasAgendamento(service.verificarConflitos(atualizado, id));
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

}
