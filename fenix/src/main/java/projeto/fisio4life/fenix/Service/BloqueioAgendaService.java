package projeto.fisio4life.fenix.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Dto.bloqueioAgenda.BloqueioAgendaResponseDto.AgendamentoImpactado;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;
import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.BloqueioAgendaRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BloqueioAgendaService {

    private final BloqueioAgendaRepository repository;
    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final ClinicaRepository clinicaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public BloqueioAgendaService(BloqueioAgendaRepository repository, FisioterapeutaRepository fisioterapeutaRepository, ClinicaRepository clinicaRepository, AgendamentoRepository agendamentoRepository) {
        this.repository = repository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.clinicaRepository = clinicaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional(readOnly = true)
    public List<BloqueioAgenda> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public BloqueioAgenda buscarPorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado"));
    }

    private void validarExistenciaFisioterapeutaClinica(BloqueioAgenda entidade) {
        Integer idFisio = Optional.ofNullable(entidade.getFisioterapeuta()).map(f -> f.getId_fisioterapeuta())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fisioterapeuta obrigatório"));

        if (!fisioterapeutaRepository.findById(idFisio).isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado");
        }

        Integer idClinica = Optional.ofNullable(entidade.getClinica()).map(c -> c.getId_clinica()).orElse(null);
        if (idClinica != null && !clinicaRepository.findById(idClinica).isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada");
        }
    }

    private void validarDatas(BloqueioAgenda entidade) {
        if (entidade.getData_inicio() == null || entidade.getData_fim() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dataInicio e dataFim são obrigatórios");
        }
        if (!entidade.getData_fim().isAfter(entidade.getData_inicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dataFim deve ser posterior a dataInicio");
        }
    }

    @Transactional
    public BloqueioAgenda salvar(BloqueioAgenda entidade) {
        // Regra FERIAS: bloqueio é global
        if (entidade.getTipo_bloqueio() == TipoBloqueioEnum.FERIAS) {
            entidade.setClinica(null);
        }

        // Regra dia_inteiro: normaliza horários antes da validação
        if (Boolean.TRUE.equals(entidade.getDia_inteiro())) {
            if (entidade.getData_inicio() != null && entidade.getData_fim() != null) {
                entidade.setData_inicio(entidade.getData_inicio().toLocalDate().atStartOfDay());
                entidade.setData_fim(entidade.getData_fim().toLocalDate().atTime(23, 59, 59));
            }
        }

        validarExistenciaFisioterapeutaClinica(entidade);
        validarDatas(entidade);

        Integer idClinica = entidade.getClinica() != null ? entidade.getClinica().getId_clinica() : null;

        boolean conflito = repository.existeConflito(entidade.getFisioterapeuta().getId_fisioterapeuta(), idClinica,
                entidade.getData_inicio(), entidade.getData_fim(), null);
        if (conflito) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bloqueio sobreposto existente para este fisioterapeuta no mesmo escopo");
        }

        return repository.save(entidade);
    }

    @Transactional
    public BloqueioAgenda atualizar(Integer id, BloqueioAgenda entidadeAtualizada) {
        repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado para atualização"));

        // Regra FERIAS: bloqueio é global
        if (entidadeAtualizada.getTipo_bloqueio() == TipoBloqueioEnum.FERIAS) {
            entidadeAtualizada.setClinica(null);
        }

        // Regra dia_inteiro: normaliza horários antes da validação
        if (Boolean.TRUE.equals(entidadeAtualizada.getDia_inteiro())) {
            if (entidadeAtualizada.getData_inicio() != null && entidadeAtualizada.getData_fim() != null) {
                entidadeAtualizada.setData_inicio(entidadeAtualizada.getData_inicio().toLocalDate().atStartOfDay());
                entidadeAtualizada.setData_fim(entidadeAtualizada.getData_fim().toLocalDate().atTime(23, 59, 59));
            }
        }

        validarExistenciaFisioterapeutaClinica(entidadeAtualizada);
        validarDatas(entidadeAtualizada);

        Integer idClinica = entidadeAtualizada.getClinica() != null ? entidadeAtualizada.getClinica().getId_clinica() : null;

        boolean conflito = repository.existeConflito(entidadeAtualizada.getFisioterapeuta().getId_fisioterapeuta(), idClinica,
                entidadeAtualizada.getData_inicio(), entidadeAtualizada.getData_fim(), id);
        if (conflito) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bloqueio sobreposto existente para este fisioterapeuta no mesmo escopo");
        }

        entidadeAtualizada.setId_bloqueio(id);
        return repository.save(entidadeAtualizada);
    }

    @Transactional
    public void deletar(Integer id) {
        BloqueioAgenda existente = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado para exclusão"));
        repository.delete(existente);
    }

    // Verificar agendamentos futuros confirmados impactados (não cancela, apenas alerta)
    public List<AgendamentoImpactado> verificarConflitos(BloqueioAgenda entidade) {
        LocalDateTime inicio = entidade.getData_inicio();
        LocalDateTime fim = entidade.getData_fim();

        List<Agendamento> agendamentosFuturos = agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
                entidade.getFisioterapeuta().getId_fisioterapeuta(), inicio.toLocalDate());

        List<AgendamentoImpactado> alertas = new ArrayList<>();

        Integer idClinicaBloqueio = entidade.getClinica() != null ? entidade.getClinica().getId_clinica() : null;

        for (Agendamento ag : agendamentosFuturos) {
            // se o bloqueio tem clinica específica, considerar apenas agendamentos nessa clinica
            if (idClinicaBloqueio != null) {
                if (ag.getClinica() == null || !ag.getClinica().getId_clinica().equals(idClinicaBloqueio)) {
                    continue;
                }
            }

            LocalDateTime agStart = LocalDateTime.of(ag.getData_agendamento(), ag.getHora_inicio());
            LocalDateTime agEnd = LocalDateTime.of(ag.getData_agendamento(), ag.getHora_fim());

            boolean overlap = agStart.isBefore(fim) && agEnd.isAfter(inicio);
            if (!overlap) continue;

            AgendamentoImpactado impacto = new AgendamentoImpactado();
            impacto.setIdAgendamento(ag.getId_agendamento());
            impacto.setData(ag.getData_agendamento().toString());
            impacto.setHoraInicio(ag.getHora_inicio().toString());
            impacto.setHoraFim(ag.getHora_fim().toString());
            if (ag.getPaciente() != null && ag.getPaciente().getUsuario() != null) {
                impacto.setNomePaciente(ag.getPaciente().getUsuario().getNome());
            } else {
                impacto.setNomePaciente("Desconhecido");
            }
            alertas.add(impacto);
        }

        return alertas;
    }

}
