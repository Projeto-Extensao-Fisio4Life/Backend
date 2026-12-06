package projeto.fisio4life.fenix.Dto.sessaoDto;

import projeto.fisio4life.fenix.Dto.agendamentoDto.AgendamentoResponseDto;
import projeto.fisio4life.fenix.Enum.StatusSessaoEnum;
import projeto.fisio4life.fenix.Enum.TipoSessaoEnum;

import java.time.LocalDateTime;

public class SessaoResponseDto {

    private Integer idSessao;

    private AgendamentoResponseDto agendamento;

    private Integer idServicoContratado;

    private Boolean pago;

    private LocalDateTime dataSessao;

    private String descricao;

    private StatusSessaoEnum status_sessao;

    private TipoSessaoEnum tipo_sessao;

    private Boolean gera_cobranca;

    public SessaoResponseDto() {}

    public Integer getIdSessao() {
        return idSessao;
    }

    public void setIdSessao(Integer idSessao) {
        this.idSessao = idSessao;
    }

    public AgendamentoResponseDto getAgendamento() {
        return agendamento;
    }

    public void setAgendamento(AgendamentoResponseDto agendamento) {
        this.agendamento = agendamento;
    }

    public Integer getIdServicoContratado() { return idServicoContratado; }
    public void setIdServicoContratado(Integer idServicoContratado) { this.idServicoContratado = idServicoContratado; }

    public Boolean getPago() { return pago; }
    public void setPago(Boolean pago) { this.pago = pago; }

    public LocalDateTime getDataSessao() {
        return dataSessao;
    }

    public void setDataSessao(LocalDateTime dataSessao) {
        this.dataSessao = dataSessao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusSessaoEnum getStatus_sessao() {
        return status_sessao;
    }

    public void setStatus_sessao(StatusSessaoEnum status_sessao) {
        this.status_sessao = status_sessao;
    }

    public TipoSessaoEnum getTipo_sessao() {
        return tipo_sessao;
    }

    public void setTipo_sessao(TipoSessaoEnum tipo_sessao) {
        this.tipo_sessao = tipo_sessao;
    }

    public Boolean getGera_cobranca() {
        return gera_cobranca;
    }

    public void setGera_cobranca(Boolean gera_cobranca) {
        this.gera_cobranca = gera_cobranca;
    }
}
