package projeto.fisio4life.fenix.Dto.agendamentoDto;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Horário agendável (sessão de 60 min). Sempre possui pelo menos um profissional disponível.
 */
public class HorarioDisponivelDto {

    private LocalTime horaInicio;
    private List<ProfissionalDisponivelDto> profissionais = new ArrayList<>();

    public HorarioDisponivelDto() {}

    public HorarioDisponivelDto(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public List<ProfissionalDisponivelDto> getProfissionais() { return profissionais; }
    public void setProfissionais(List<ProfissionalDisponivelDto> profissionais) { this.profissionais = profissionais; }
}
