package projeto.fisio4life.fenix.Controller;

import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projeto.fisio4life.fenix.Dto.agendamentoDto.AgendamentoRequestDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.AgendamentoResponseDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.DisponibilidadeDiaDto;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Mapper.AgendamentoMapper;
import projeto.fisio4life.fenix.Service.AgendamentoService;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AgendamentoResponseDto> salvar(@Valid @RequestBody AgendamentoRequestDto dto) {
        Agendamento entity = AgendamentoMapper.toEntity(dto);
        Agendamento salvo = service.salvar(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(AgendamentoMapper.toResponseDto(salvo));
    }

    @GetMapping
    public ResponseEntity<List<AgendamentoResponseDto>> listarTodos(
            @RequestParam(required = false) Integer idClinica,
            @RequestParam(required = false) Integer idFisioterapeuta,
            @RequestParam(required = false) Integer idPaciente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        List<Agendamento> entities = service.listarTodos(
                idClinica, idFisioterapeuta, idPaciente, dataInicio, dataFim);
        if (entities.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(AgendamentoMapper.toResponseDto(entities));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgendamentoResponseDto> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(AgendamentoMapper.toResponseDto(service.buscarPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgendamentoResponseDto> atualizar(@PathVariable Integer id, @Valid @RequestBody AgendamentoRequestDto dto) {
        Agendamento atualizado = service.atualizar(id, AgendamentoMapper.toEntity(dto));
        return ResponseEntity.ok(AgendamentoMapper.toResponseDto(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Integer id) {
        service.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disponibilidade")
    public ResponseEntity<List<DisponibilidadeDiaDto>> disponibilidade(
            @RequestParam Integer idClinica,
            @RequestParam(required = false) Integer idFisioterapeuta,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Integer idPaciente
    ) {
        List<DisponibilidadeDiaDto> lista =
                service.disponibilidade(idClinica, idFisioterapeuta, dataInicio, dataFim, idPaciente);
        if (lista.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(lista);
    }

}
