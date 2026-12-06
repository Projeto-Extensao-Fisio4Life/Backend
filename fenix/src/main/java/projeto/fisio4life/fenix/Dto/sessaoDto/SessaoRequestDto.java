package projeto.fisio4life.fenix.Dto.sessaoDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import projeto.fisio4life.fenix.Enum.StatusSessaoEnum;
import projeto.fisio4life.fenix.Enum.TipoSessaoEnum;

import java.time.LocalDateTime;

public class SessaoRequestDto {

    @NotNull
    private Integer idAgendamento;

    @NotNull
    private Integer idServicoContratado;

    @NotNull
    private LocalDateTime dataSessao;

    @NotBlank
    @Size(max = 255)
    private String descricao;

    @NotNull
    private StatusSessaoEnum status_sessao;

    @NotNull
    private TipoSessaoEnum tipo_sessao;

    private Boolean gera_cobranca;
    private Boolean pago;

    public SessaoRequestDto() {}

    public Integer getIdAgendamento() { return idAgendamento; }
    public void setIdAgendamento(Integer valor) { this.idAgendamento = valor; }

    public Integer getIdServicoContratado() { return idServicoContratado; }
    public void setIdServicoContratado(Integer idServicoContratado) { this.idServicoContratado = idServicoContratado; }

    public Boolean getPago() { return pago; }
    public void setPago(Boolean pago) { this.pago = pago; }

    public LocalDateTime getDataSessao() { return dataSessao; }
    public void setDataSessao(LocalDateTime valor) { this.dataSessao = valor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String valor) { this.descricao = valor; }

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
