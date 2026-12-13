package projeto.fisio4life.fenix.Dto.agendamentoDto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Disponibilidade de um dia, já agrupada.
 * Um dia só é devolvido quando possui pelo menos um horário agendável.
 */
public class DisponibilidadeDiaDto {

    private LocalDate data;
    private List<HorarioDisponivelDto> horarios = new ArrayList<>();

    public DisponibilidadeDiaDto() {}

    public DisponibilidadeDiaDto(LocalDate data) {
        this.data = data;
    }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public List<HorarioDisponivelDto> getHorarios() { return horarios; }
    public void setHorarios(List<HorarioDisponivelDto> horarios) { this.horarios = horarios; }
}
