package projeto.fisio4life.fenix.Dto.sessaoDto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import projeto.fisio4life.fenix.Enum.StatusSessaoEnum;
import projeto.fisio4life.fenix.Enum.TipoSessaoEnum;

import java.time.LocalDateTime;

/**
 * Registro do desfecho de um agendamento.
 *
 * <p>Somente {@code idAgendamento} e {@code statusSessao} são obrigatórios. Os demais campos
 * são derivados do agendamento ou preenchidos pelo backend quando omitidos:</p>
 * <ul>
 *   <li>{@code dataSessao} e {@code idServicoContratado} vêm do agendamento;</li>
 *   <li>{@code REALIZADA} exige {@code tipoSessao} e {@code descricao};</li>
 *   <li>{@code FALTA}/{@code CANCELADA} recebem textos padrão e {@code geraCobranca} calculado.</li>
 * </ul>
 */
public class SessaoRequestDto {

    @NotNull
    private Integer idAgendamento;

    private Integer idServicoContratado;

    private LocalDateTime dataSessao;

    @Size(max = 255)
    private String descricao;

    @NotNull
    private StatusSessaoEnum statusSessao;

    private TipoSessaoEnum tipoSessao;

    private Boolean geraCobranca;

    private Boolean pago;

    public SessaoRequestDto() {}

    public Integer getIdAgendamento() { return idAgendamento; }
    public void setIdAgendamento(Integer valor) { this.idAgendamento = valor; }

    public Integer getIdServicoContratado() { return idServicoContratado; }
    @JsonAlias("id_servico_contratado")
    public void setIdServicoContratado(Integer idServicoContratado) { this.idServicoContratado = idServicoContratado; }

    public Boolean getPago() { return pago; }
    public void setPago(Boolean pago) { this.pago = pago; }

    public LocalDateTime getDataSessao() { return dataSessao; }
    @JsonAlias("data_sessao")
    public void setDataSessao(LocalDateTime valor) { this.dataSessao = valor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String valor) { this.descricao = valor; }

    public StatusSessaoEnum getStatusSessao() { return statusSessao; }
    @JsonAlias("status_sessao")
    public void setStatusSessao(StatusSessaoEnum statusSessao) { this.statusSessao = statusSessao; }

    public TipoSessaoEnum getTipoSessao() { return tipoSessao; }
    @JsonAlias("tipo_sessao")
    public void setTipoSessao(TipoSessaoEnum tipoSessao) { this.tipoSessao = tipoSessao; }

    public Boolean getGeraCobranca() { return geraCobranca; }
    @JsonAlias("gera_cobranca")
    public void setGeraCobranca(Boolean geraCobranca) { this.geraCobranca = geraCobranca; }
}
