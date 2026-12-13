package projeto.fisio4life.fenix.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Servico;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Entity.Sessao;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Enum.StatusSessaoEnum;
import projeto.fisio4life.fenix.Enum.TipoSessaoEnum;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.ServicoContratadoRepository;
import projeto.fisio4life.fenix.Repository.ServicoRepository;
import projeto.fisio4life.fenix.Repository.SessaoRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessaoService {

    private static final int HORAS_ANTECEDENCIA_CANCELAMENTO = 3;
    private static final String DESCRICAO_FALTA = "Paciente não compareceu";

    private final SessaoRepository sessaoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final ServicoRepository servicoRepository;
    private final ServicoContratadoRepository servicoContratadoRepository;

    public SessaoService(SessaoRepository sessaoRepository, AgendamentoRepository agendamentoRepository,
                         ServicoRepository servicoRepository, ServicoContratadoRepository servicoContratadoRepository) {
        this.sessaoRepository = sessaoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.servicoRepository = servicoRepository;
        this.servicoContratadoRepository = servicoContratadoRepository;
    }

    @Transactional
    public Sessao salvar(Sessao entity) {
        prepararEValidar(entity, null);
        if (deveConsumirSessao(entity)) {
            consumirSessao(entity.getServicoContratado());
        }
        return sessaoRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public Sessao buscarPorId(Integer id) {
        return sessaoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Sessao não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Sessao> listarTodos() {
        return sessaoRepository.findAll();
    }

    @Transactional
    public Sessao atualizar(Integer id, Sessao entity) {
        Sessao existente = buscarPorId(id);
        boolean consumiaAntes = Boolean.TRUE.equals(existente.getGeraCobranca());
        prepararEValidar(entity, id);

        existente.setDataSessao(entity.getDataSessao());
        existente.setDescricao(entity.getDescricao());
        existente.setTipoSessao(entity.getTipoSessao());
        existente.setAgendamento(entity.getAgendamento());
        existente.setServicoContratado(entity.getServicoContratado());
        existente.setStatusSessao(entity.getStatusSessao());
        existente.setGeraCobranca(entity.getGeraCobranca());
        existente.setPago(entity.getPago());

        boolean consomeAgora = deveConsumirSessao(existente);
        if (consomeAgora && !consumiaAntes) {
            consumirSessao(existente.getServicoContratado());
        } else if (!consomeAgora && consumiaAntes) {
            devolverSessao(existente.getServicoContratado());
        }

        return sessaoRepository.save(existente);
    }

    @Transactional
    public void excluir(Integer id) {
        Sessao existente = buscarPorId(id);

        if (Boolean.TRUE.equals(existente.getGeraCobranca()) && existente.getServicoContratado() != null) {
            ServicoContratado sc = servicoContratadoRepository
                    .findByIdForUpdate(existente.getServicoContratado().getId())
                    .orElse(existente.getServicoContratado());
            devolverSessao(sc);
        }

        try {
            sessaoRepository.delete(existente);
            sessaoRepository.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir Sessao: existem registros relacionados.", ex);
        }
    }

    private void prepararEValidar(Sessao entity, Integer idAtual) {
        if (entity.getStatusSessao() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O status da sessão é obrigatório.");
        }

        Agendamento agendamento = agendamentoRepository.findById(entity.getAgendamento().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));
        entity.setAgendamento(agendamento);

        ServicoContratado sc = servicoContratadoRepository.findByIdForUpdate(agendamento.getServicoContratado().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço Contratado não encontrado."));
        entity.setServicoContratado(sc);

        // Cancelamento/falta tardios podem ser registrados mesmo com o agendamento já cancelado,
        // porque é justamente isso que permite cobrar o cancelamento tardio. Sessão realizada não.
        if (agendamento.getStatusAgendamento() == RegraStatusEnum.INATIVO
                && entity.getStatusSessao() == StatusSessaoEnum.REALIZADA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível registrar sessão realizada para agendamento cancelado.");
        }

        if (sc.getStatusServico() != StatusServicoContratadoEnum.EM_ANDAMENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não está em andamento.");
        }

        Servico servico = sc.getServico();
        if (servico == null || servico.getStatusServico() != RegraStatusEnum.ATIVO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço não está ativo.");
        }

        // data_sessao e fk_servico_contratado são derivados do agendamento; o payload não os define.
        entity.setDataSessao(LocalDateTime.of(agendamento.getDataAgendamento(), agendamento.getHoraInicio()));

        if (sessaoRepository.existeSessaoDoAgendamento(agendamento.getId(), idAtual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este agendamento já possui uma sessão.");
        }

        aplicarDefaults(entity);

        if (idAtual == null && deveConsumirSessao(entity)
                && sc.getSessoesUtilizadas() >= sc.getSessoesContratadas()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não possui saldo de sessões.");
        }
    }

    /**
     * Completa os campos que o fisioterapeuta não precisa digitar, garantindo que todas as
     * colunas NOT NULL de {@code sessao} sejam persistidas.
     */
    private void aplicarDefaults(Sessao entity) {
        StatusSessaoEnum status = entity.getStatusSessao();

        if (status == StatusSessaoEnum.REALIZADA) {
            if (entity.getTipoSessao() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "O tipo da sessão é obrigatório para sessões realizadas.");
            }
            if (textoVazio(entity.getDescricao())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "A descrição é obrigatória para sessões realizadas.");
            }
            entity.setGeraCobranca(true);
        } else if (status == StatusSessaoEnum.FALTA) {
            if (entity.getTipoSessao() == null) {
                entity.setTipoSessao(TipoSessaoEnum.TRATAMENTO);
            }
            if (textoVazio(entity.getDescricao())) {
                entity.setDescricao(DESCRICAO_FALTA);
            }
            if (entity.getGeraCobranca() == null) {
                entity.setGeraCobranca(true);
            }
        } else if (status == StatusSessaoEnum.CANCELADA) {
            if (entity.getTipoSessao() == null) {
                entity.setTipoSessao(TipoSessaoEnum.TRATAMENTO);
            }
            if (entity.getGeraCobranca() == null) {
                entity.setGeraCobranca(!cancelamentoComAntecedencia(entity));
            }
            if (textoVazio(entity.getDescricao())) {
                entity.setDescricao(descricaoCancelamento(entity));
            }
        }

        if (Boolean.TRUE.equals(entity.getPago()) && !Boolean.TRUE.equals(entity.getGeraCobranca())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Uma sessão sem cobrança não pode estar paga.");
        }
        if (entity.getPago() == null) {
            entity.setPago(false);
        }
    }

    private boolean textoVazio(String texto) {
        return texto == null || texto.isBlank();
    }

    private boolean deveConsumirSessao(Sessao sessao) {
        return Boolean.TRUE.equals(sessao.getGeraCobranca());
    }

    private LocalDateTime inicioDoAgendamento(Sessao sessao) {
        Agendamento agendamento = sessao.getAgendamento();
        if (agendamento == null || agendamento.getDataAgendamento() == null || agendamento.getHoraInicio() == null) {
            return null;
        }
        return LocalDateTime.of(agendamento.getDataAgendamento(), agendamento.getHoraInicio());
    }

    private boolean cancelamentoComAntecedencia(Sessao sessao) {
        LocalDateTime inicio = inicioDoAgendamento(sessao);
        if (inicio == null) {
            return false;
        }
        Duration antecedencia = Duration.between(LocalDateTime.now(), inicio);
        return antecedencia.compareTo(Duration.ofHours(HORAS_ANTECEDENCIA_CANCELAMENTO)) >= 0;
    }

    private String descricaoCancelamento(Sessao sessao) {
        LocalDateTime inicio = inicioDoAgendamento(sessao);
        if (inicio == null) {
            return "Sessão cancelada";
        }
        long horas = Duration.between(LocalDateTime.now(), inicio).toHours();
        if (horas < 0) {
            return "Sessão cancelada após o horário marcado";
        }
        return "Cancelada com " + horas + "h de antecedência";
    }

    private void consumirSessao(ServicoContratado sc) {
        if (sc == null) return;
        int utilizadas = sc.getSessoesUtilizadas() == null ? 0 : sc.getSessoesUtilizadas();
        sc.setSessoesUtilizadas(utilizadas + 1);
        if (sc.getSessoesContratadas() != null && sc.getSessoesUtilizadas() >= sc.getSessoesContratadas()) {
            sc.setStatusServico(StatusServicoContratadoEnum.CONCLUIDO);
        }
        servicoContratadoRepository.save(sc);
    }

    private void devolverSessao(ServicoContratado sc) {
        if (sc == null) return;
        int utilizadas = sc.getSessoesUtilizadas() == null ? 0 : sc.getSessoesUtilizadas();
        sc.setSessoesUtilizadas(Math.max(0, utilizadas - 1));
        if (sc.getStatusServico() == StatusServicoContratadoEnum.CONCLUIDO
                && sc.getSessoesContratadas() != null
                && sc.getSessoesUtilizadas() < sc.getSessoesContratadas()) {
            sc.setStatusServico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        }
        servicoContratadoRepository.save(sc);
    }

    @Transactional(readOnly = true)
    public List<Sessao> listarPorServico(Integer idServico) {
        if (servicoRepository.findById(idServico).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado.");
        }
        return sessaoRepository.findAll().stream()
                .filter(s -> s.getServicoContratado() != null
                        && s.getServicoContratado().getServico() != null
                        && s.getServicoContratado().getServico().getId().equals(idServico))
                .toList();
    }

}
