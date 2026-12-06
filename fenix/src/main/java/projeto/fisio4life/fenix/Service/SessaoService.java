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
            consumirSessao(entity.getServico_contratado());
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
        boolean consumiaAntes = Boolean.TRUE.equals(existente.getGera_cobranca());

        existente.setData_sessao(entity.getData_sessao());
        existente.setDescricao(entity.getDescricao());
        existente.setTipo_sessao(entity.getTipo_sessao());
        existente.setAgendamento(entity.getAgendamento());
        existente.setServico_contratado(entity.getServico_contratado());
        existente.setStatus_sessao(entity.getStatus_sessao());
        existente.setGera_cobranca(entity.getGera_cobranca());
        existente.setPago(entity.getPago());

        boolean consomeAgora = deveConsumirSessao(existente);
        if (consomeAgora && !consumiaAntes) {
            consumirSessao(existente.getServico_contratado());
        } else if (!consomeAgora && consumiaAntes) {
            devolverSessao(existente.getServico_contratado());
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
        if (entity.getTipo_sessao() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo da sessão é obrigatório.");
        }
        if (entity.getAgendamento() == null || entity.getAgendamento().getId_agendamento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Agendamento é obrigatório.");
        }
        Agendamento agendamento = agendamentoRepository.findById(entity.getAgendamento().getId_agendamento())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));
        entity.setAgendamento(agendamento);

        if (entity.getServico_contratado() == null || entity.getServico_contratado().getId_servico_contratado() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Serviço contratado é obrigatório.");
        }
        ServicoContratado sc = servicoContratadoRepository.findByIdForUpdate(entity.getServico_contratado().getId_servico_contratado())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço Contratado não encontrado."));
        entity.setServico_contratado(sc);

        if (agendamento.getStatus_agendamento().equals(RegraStatusEnum.INATIVO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível registrar sessão para agendamento cancelado.");
        }

        if (sc.getPaciente() == null || agendamento.getPaciente() == null
                || !sc.getPaciente().getId_paciente().equals(agendamento.getPaciente().getId_paciente())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O serviço contratado não pertence ao paciente do agendamento.");
        }

        if (sc.getStatus_servico() != StatusServicoContratadoEnum.EM_ANDAMENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não está em andamento.");
        }

        Servico servico = sc.getServico();
        if (servico == null || servico.getStatus_servico() != RegraStatusEnum.ATIVO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço não está ativo.");
        }

        if (entity.getData_sessao() == null
                || !agendamento.getData_agendamento().equals(entity.getData_sessao().toLocalDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data da sessão deve corresponder à data do agendamento.");
        }

        if (sessaoRepository.existeSessaoDoAgendamento(agendamento.getId_agendamento(), idAtual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este agendamento já possui uma sessão.");
        }

        if (idAtual == null && sc.getSessoes_utilizadas() >= sc.getSessoes_contratadas()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não possui saldo de sessões.");
        }
    }

    private boolean deveConsumirSessao(Sessao sessao) {
        StatusSessaoEnum status = sessao.getStatus_sessao();
        if (status == null) return false;

        boolean cobrar = Boolean.TRUE.equals(sessao.getGera_cobranca());

        if (status == StatusSessaoEnum.REALIZADA) {
            sessao.setGera_cobranca(true);
            return true;
        }
        if (status == StatusSessaoEnum.FALTA) {
            return cobrar;
        }
        if (status == StatusSessaoEnum.CANCELADA) {
            if (cancelamentoComAntecedencia(sessao)) {
                sessao.setGera_cobranca(false);
                return false;
            }
            return cobrar;
        }
        return false;
    }

    private boolean cancelamentoComAntecedencia(Sessao sessao) {
        Agendamento agendamento = sessao.getAgendamento();
        if (agendamento == null || agendamento.getData_agendamento() == null || agendamento.getHora_inicio() == null) {
            return false;
        }
        LocalDateTime inicio = LocalDateTime.of(agendamento.getData_agendamento(), agendamento.getHora_inicio());
        return Duration.between(LocalDateTime.now(), inicio).toHours() >= 3;
    }

    private void consumirSessao(ServicoContratado sc) {
        if (sc == null) return;
        int utilizadas = sc.getSessoes_utilizadas() == null ? 0 : sc.getSessoes_utilizadas();
        sc.setSessoes_utilizadas(utilizadas + 1);
        if (sc.getSessoes_contratadas() != null && sc.getSessoes_utilizadas() >= sc.getSessoes_contratadas()) {
            sc.setStatus_servico(StatusServicoContratadoEnum.CONCLUIDO);
        }
        servicoContratadoRepository.save(sc);
    }

    private void devolverSessao(ServicoContratado sc) {
        if (sc == null) return;
        int utilizadas = sc.getSessoes_utilizadas() == null ? 0 : sc.getSessoes_utilizadas();
        sc.setSessoes_utilizadas(Math.max(0, utilizadas - 1));
        if (sc.getStatus_servico() == StatusServicoContratadoEnum.CONCLUIDO
                && sc.getSessoes_contratadas() != null
                && sc.getSessoes_utilizadas() < sc.getSessoes_contratadas()) {
            sc.setStatus_servico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        }
        servicoContratadoRepository.save(sc);
    }

    @Transactional(readOnly = true)
    public List<Sessao> listarPorServico(Integer idServico) {
        if (servicoRepository.findById(idServico).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado.");
        }
        return sessaoRepository.findAll().stream()
                .filter(s -> s.getServico_contratado() != null
                        && s.getServico_contratado().getServico() != null
                        && s.getServico_contratado().getServico().getId_servico().equals(idServico))
                .toList();
    }

}
