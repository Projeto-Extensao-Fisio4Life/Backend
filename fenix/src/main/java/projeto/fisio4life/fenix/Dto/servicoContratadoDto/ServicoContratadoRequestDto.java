package projeto.fisio4life.fenix.Dto.servicoContratadoDto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ServicoContratadoRequestDto {

    @NotNull
    private Integer idPaciente;

    @NotNull
    private Integer idServico;

    @Min(1)
    private Integer sessoesContratadas;

    private LocalDateTime dataHora;

    private String observacao;

    private String statusServico; // Texto exato deve ser validado no service

    public ServicoContratadoRequestDto() {}

    public Integer getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Integer idPaciente) {
        this.idPaciente = idPaciente;
    }

    public Integer getIdServico() {
        return idServico;
    }

    public void setIdServico(Integer idServico) {
        this.idServico = idServico;
    }

    public Integer getSessoesContratadas() {
        return sessoesContratadas;
    }

    public void setSessoesContratadas(Integer sessoesContratadas) {
        this.sessoesContratadas = sessoesContratadas;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getStatusServico() {
        return statusServico;
    }

    public void setStatusServico(String statusServico) {
        this.statusServico = statusServico;
    }
}
