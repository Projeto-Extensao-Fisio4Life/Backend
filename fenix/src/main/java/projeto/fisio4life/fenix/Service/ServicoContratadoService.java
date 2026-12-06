package projeto.fisio4life.fenix.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Servico;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Repository.PacienteRepository;
import projeto.fisio4life.fenix.Repository.ServicoContratadoRepository;
import projeto.fisio4life.fenix.Repository.ServicoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServicoContratadoService {
    private final ServicoContratadoRepository repository;
    private final ServicoRepository servicoRepository;
    private final PacienteRepository pacienteRepository;

    public ServicoContratadoService(ServicoContratadoRepository repository, ServicoRepository servicoRepository, PacienteRepository pacienteRepository) {
        this.repository = repository;
        this.servicoRepository = servicoRepository;
        this.pacienteRepository = pacienteRepository;
    }

    public List<ServicoContratado> listarPorPaciente(Integer idPaciente) {
        return repository.findByPacienteId_pacienteOrderByDataHoraDesc(idPaciente);
    }

    public ServicoContratado buscarPorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço Contratado não encontrado."));
    }

    /**
     * Carrega o contrato aplicando PESSIMISTIC_WRITE para evitar corrida no consumo de saldo.
     * Deve ser chamado dentro de uma transação.
     */
    @Transactional
    public ServicoContratado buscarParaAtualizacao(Integer id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço Contratado não encontrado."));
    }

    @Transactional
    public ServicoContratado salvar(ServicoContratado servicoContratado) {
        Servico servico = resolverServico(servicoContratado);
        Paciente paciente = resolverPaciente(servicoContratado);
        servicoContratado.setServico(servico);
        servicoContratado.setPaciente(paciente);

        if (servicoContratado.getSessoesContratadas() == null) {
            servicoContratado.setSessoesContratadas(servico.getQuantidadeSessoes());
        }
        servicoContratado.setSessoesUtilizadas(0);
        if (servicoContratado.getDataHora() == null) {
            servicoContratado.setDataHora(LocalDateTime.now());
        }
        servicoContratado.setStatusServico(StatusServicoContratadoEnum.EM_ANDAMENTO);

        validar(servicoContratado);
        return repository.save(servicoContratado);
    }

    @Transactional
    public ServicoContratado atualizar(Integer id, ServicoContratado servicoContratado) {
        ServicoContratado existente = buscarPorId(id);
        if (servicoContratado.getSessoesUtilizadas() > servicoContratado.getSessoesContratadas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sessoes utilizadas não pode ser maior que sessões contratadas.");
        }
        existente.setSessoesContratadas(servicoContratado.getSessoesContratadas());
        existente.setObservacao(servicoContratado.getObservacao());
        existente.setStatusServico(servicoContratado.getStatusServico());
        return existente;
    }

    private Servico resolverServico(ServicoContratado sc) {
        if (sc.getServico() == null || sc.getServico().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Serviço do catálogo é obrigatório.");
        }
        return servicoRepository.findById(sc.getServico().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço do catálogo não encontrado."));
    }

    private Paciente resolverPaciente(ServicoContratado sc) {
        if (sc.getPaciente() == null || sc.getPaciente().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paciente é obrigatório.");
        }
        return pacienteRepository.findById(sc.getPaciente().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));
    }

    private void validar(ServicoContratado sc) {
        if (sc.getSessoesContratadas() == null || sc.getSessoesContratadas() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sessoes contratadas deve ser >= 1.");
        }
    }
}
