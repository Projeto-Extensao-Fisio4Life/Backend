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
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.ServicoContratadoRepository;
import projeto.fisio4life.fenix.Repository.ServicoRepository;
import projeto.fisio4life.fenix.Repository.SessaoRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessaoService {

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
        validar(entity, null);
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
        validar(entity, id);
        boolean consumiaAntes = Boolean.TRUE.equals(existente.getGeraCobranca());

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
        try {
            sessaoRepository.delete(existente);
            sessaoRepository.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir Sessao: existem registros relacionados.", ex);
        }
    }

    private void validar(Sessao entity, Integer idAtual) {
        if (entity.getTipoSessao() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo da sessão é obrigatório.");
        }
        if (entity.getAgendamento() == null || entity.getAgendamento().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Agendamento é obrigatório.");
        }
        Agendamento agendamento = agendamentoRepository.findById(entity.getAgendamento().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));
        entity.setAgendamento(agendamento);

        if (entity.getServicoContratado() == null || entity.getServicoContratado().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Serviço contratado é obrigatório.");
        }
        ServicoContratado sc = servicoContratadoRepository.findByIdForUpdate(entity.getServicoContratado().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço Contratado não encontrado."));
        entity.setServicoContratado(sc);

        if (agendamento.getStatusAgendamento().equals(RegraStatusEnum.INATIVO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível registrar sessão para agendamento cancelado.");
        }

        if (sc.getPaciente() == null || agendamento.getPaciente() == null
                || !sc.getPaciente().getId().equals(agendamento.getPaciente().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O serviço contratado não pertence ao paciente do agendamento.");
        }

        if (sc.getStatusServico() != StatusServicoContratadoEnum.EM_ANDAMENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não está em andamento.");
        }

        Servico servico = sc.getServico();
        if (servico == null || servico.getStatusServico() != RegraStatusEnum.ATIVO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço não está ativo.");
        }

        if (entity.getDataSessao() == null
                || !agendamento.getDataAgendamento().equals(entity.getDataSessao().toLocalDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data da sessão deve corresponder à data do agendamento.");
        }

        if (sessaoRepository.existeSessaoDoAgendamento(agendamento.getId(), idAtual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este agendamento já possui uma sessão.");
        }

        if (idAtual == null && sc.getSessoesUtilizadas() >= sc.getSessoesContratadas()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não possui saldo de sessões.");
        }
    }

    private boolean deveConsumirSessao(Sessao sessao) {
        StatusSessaoEnum status = sessao.getStatusSessao();
        if (status == null) return false;

        boolean cobrar = Boolean.TRUE.equals(sessao.getGeraCobranca());

        if (status == StatusSessaoEnum.REALIZADA) {
            sessao.setGeraCobranca(true);
            return true;
        }
        if (status == StatusSessaoEnum.FALTA) {
            return cobrar;
        }
        if (status == StatusSessaoEnum.CANCELADA) {
            if (cancelamentoComAntecedencia(sessao)) {
                sessao.setGeraCobranca(false);
                return false;
            }
            return cobrar;
        }
        return false;
    }

    private boolean cancelamentoComAntecedencia(Sessao sessao) {
        Agendamento agendamento = sessao.getAgendamento();
        if (agendamento == null || agendamento.getDataAgendamento() == null || agendamento.getHoraInicio() == null) {
            return false;
        }
        LocalDateTime inicio = LocalDateTime.of(agendamento.getDataAgendamento(), agendamento.getHoraInicio());
        return Duration.between(LocalDateTime.now(), inicio).toHours() >= 3;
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
