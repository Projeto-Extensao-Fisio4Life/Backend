package projeto.fisio4life.fenix.Dto.agendamentoDto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class DisponibilidadeSlotDto {

    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private Boolean disponivel;
    private Boolean emFerias;
    private List<SubstitutoDto> substitutos;

    public DisponibilidadeSlotDto() {}

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }

    public Boolean getDisponivel() { return disponivel; }
    public void setDisponivel(Boolean disponivel) { this.disponivel = disponivel; }

    public Boolean getEmFerias() { return emFerias; }
    public void setEmFerias(Boolean emFerias) { this.emFerias = emFerias; }

    public List<SubstitutoDto> getSubstitutos() { return substitutos; }
    public void setSubstitutos(List<SubstitutoDto> substitutos) { this.substitutos = substitutos; }
}
