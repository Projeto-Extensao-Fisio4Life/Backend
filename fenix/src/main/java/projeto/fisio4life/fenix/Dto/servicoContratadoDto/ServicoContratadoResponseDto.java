package projeto.fisio4life.fenix.Dto.servicoContratadoDto;

import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;

import java.time.LocalDateTime;

public class ServicoContratadoResponseDto {

    private Integer idServicoContratado;
    private Integer idPaciente;
    private Integer idServico;
    private Integer sessoesContratadas;
    private Integer sessoesUtilizadas;
    private LocalDateTime dataHora;
    private StatusServicoContratadoEnum statusServico;
    private String observacao;

    public ServicoContratadoResponseDto() {}

    public Integer getIdServicoContratado() {
        return idServicoContratado;
    }

    public void setIdServicoContratado(Integer idServicoContratado) {
        this.idServicoContratado = idServicoContratado;
    }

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

    public Integer getSessoesUtilizadas() {
        return sessoesUtilizadas;
    }

    public void setSessoesUtilizadas(Integer sessoesUtilizadas) {
        this.sessoesUtilizadas = sessoesUtilizadas;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public StatusServicoContratadoEnum getStatusServico() {
        return statusServico;
    }

    public void setStatusServico(StatusServicoContratadoEnum statusServico) {
        this.statusServico = statusServico;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
