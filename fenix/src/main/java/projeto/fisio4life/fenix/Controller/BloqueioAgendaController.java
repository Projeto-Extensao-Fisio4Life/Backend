package projeto.fisio4life.fenix.Controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import projeto.fisio4life.fenix.Dto.bloqueioAgenda.BloqueioAgendaRequestDto;
import projeto.fisio4life.fenix.Dto.bloqueioAgenda.BloqueioAgendaResponseDto;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;
import projeto.fisio4life.fenix.Mapper.BloqueioAgendaMapper;
import projeto.fisio4life.fenix.Service.BloqueioAgendaService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bloqueio-agenda")
public class BloqueioAgendaController {

    private final BloqueioAgendaService service;

    public BloqueioAgendaController(BloqueioAgendaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BloqueioAgendaResponseDto> salvar(@Valid @RequestBody BloqueioAgendaRequestDto dto) {
        BloqueioAgenda entidade = BloqueioAgendaMapper.toEntity(dto);
        BloqueioAgenda salvo = service.salvar(entidade);
        BloqueioAgendaResponseDto responseDto = BloqueioAgendaMapper.toResponseDto(salvo);
        responseDto.setAlertasAgendamento(service.verificarConflitos(salvo));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<BloqueioAgendaResponseDto>> listarTodos() {
        List<BloqueioAgenda> lista = service.listarTodos();
        if (lista.isEmpty()) return ResponseEntity.noContent().build();
        List<BloqueioAgendaResponseDto> dtoList = lista.stream().map(BloqueioAgendaMapper::toResponseDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/fisioterapeuta/{idFisioterapeuta}")
    public ResponseEntity<List<BloqueioAgendaResponseDto>> listarPorFisioterapeuta(
            @PathVariable Integer idFisioterapeuta,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        List<BloqueioAgenda> lista = service.listarPorFisioterapeuta(idFisioterapeuta, dataInicio, dataFim);
        if (lista.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(BloqueioAgendaMapper.toResponseDto(lista));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BloqueioAgendaResponseDto> buscarPorId(@PathVariable Integer id) {
        BloqueioAgenda entidade = service.buscarPorId(id);
        BloqueioAgendaResponseDto dto = BloqueioAgendaMapper.toResponseDto(entidade);
        dto.setAlertasAgendamento(service.verificarConflitos(entidade));
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BloqueioAgendaResponseDto> atualizar(@PathVariable Integer id, @Valid @RequestBody BloqueioAgendaRequestDto dto) {
        BloqueioAgenda entidade = BloqueioAgendaMapper.toEntity(dto);
        BloqueioAgenda atualizado = service.atualizar(id, entidade);
        BloqueioAgendaResponseDto responseDto = BloqueioAgendaMapper.toResponseDto(atualizado);
        responseDto.setAlertasAgendamento(service.verificarConflitos(atualizado));
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

}
