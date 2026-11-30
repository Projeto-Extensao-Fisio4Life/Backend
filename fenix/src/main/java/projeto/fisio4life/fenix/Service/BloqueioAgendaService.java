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

    private final BloqueioAgendaRepository bloqueioAgendaRepository;
    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final ClinicaRepository clinicaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public BloqueioAgendaService(BloqueioAgendaRepository bloqueioAgendaRepository, FisioterapeutaRepository fisioterapeutaRepository, ClinicaRepository clinicaRepository, AgendamentoRepository agendamentoRepository) {
        this.bloqueioAgendaRepository = bloqueioAgendaRepository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.clinicaRepository = clinicaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional(readOnly = true)
    public List<BloqueioAgenda> listarTodos() {
        return bloqueioAgendaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<BloqueioAgenda> listarPorFisioterapeuta(Integer idFisioterapeuta) {
        return bloqueioAgendaRepository.findByFisioterapeutaId(idFisioterapeuta);
    }

    @Transactional(readOnly = true)
    public BloqueioAgenda buscarPorId(Integer id) {
        return bloqueioAgendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado"));
    }

    private void validarFisioterapeutaEClinica(BloqueioAgenda entidade) {
        Integer idFisio = entidade.getFisioterapeuta().getId_fisioterapeuta();
        if (fisioterapeutaRepository.findById(idFisio).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado");
        }

        if (entidade.getClinica() != null) {
            Integer idClinica = entidade.getClinica().getId_clinica();
            if (clinicaRepository.findById(idClinica).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada");
            }
        }
    }

    private void prepararEValidar(BloqueioAgenda entidade, Integer idAtual) {
        if (entidade.getTipo_bloqueio() == TipoBloqueioEnum.FERIAS) {
            entidade.setClinica(null);
        }

        if (Boolean.TRUE.equals(entidade.getDia_inteiro())) {
            entidade.setData_inicio(entidade.getData_inicio().toLocalDate().atStartOfDay());
            entidade.setData_fim(entidade.getData_fim().toLocalDate().atTime(23, 59, 59));
        }

        validarFisioterapeutaEClinica(entidade);

        if (!entidade.getData_fim().isAfter(entidade.getData_inicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dataFim deve ser posterior a dataInicio");
        }

        Integer idClinica = entidade.getClinica() != null ? entidade.getClinica().getId_clinica() : null;
        boolean conflito = bloqueioAgendaRepository.existeConflito(
                entidade.getFisioterapeuta().getId_fisioterapeuta(),
                idClinica,
                entidade.getData_inicio(),
                entidade.getData_fim(),
                idAtual
        );
        if (conflito) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bloqueio sobreposto existente para este fisioterapeuta no mesmo escopo");
        }
    }

    @Transactional
    public BloqueioAgenda salvar(BloqueioAgenda entidade) {
        prepararEValidar(entidade, null);
        return bloqueioAgendaRepository.save(entidade);
    }

    @Transactional
    public BloqueioAgenda atualizar(Integer id, BloqueioAgenda entidadeAtualizada) {
        bloqueioAgendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado para atualização"));

        prepararEValidar(entidadeAtualizada, id);
        entidadeAtualizada.setId_bloqueio(id);
        return bloqueioAgendaRepository.save(entidadeAtualizada);
    }

    @Transactional
    public void deletar(Integer id) {
        BloqueioAgenda existente = bloqueioAgendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado para exclusão"));
        bloqueioAgendaRepository.delete(existente);
    }

    public List<AgendamentoImpactado> verificarConflitos(BloqueioAgenda entidade) {
        LocalDateTime inicio = entidade.getData_inicio();
        LocalDateTime fim = entidade.getData_fim();

        List<Agendamento> agendamentosFuturos = agendamentoRepository
                .findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
                        entidade.getFisioterapeuta().getId_fisioterapeuta(), inicio.toLocalDate());

        List<AgendamentoImpactado> alertas = new ArrayList<>();
        Integer idClinicaBloqueio = entidade.getClinica() != null ? entidade.getClinica().getId_clinica() : null;

        for (Agendamento ag : agendamentosFuturos) {
            if (idClinicaBloqueio != null && !ag.getClinica().getId_clinica().equals(idClinicaBloqueio)) {
                continue;
            }

            LocalDateTime agStart = LocalDateTime.of(ag.getData_agendamento(), ag.getHora_inicio());
            LocalDateTime agEnd = LocalDateTime.of(ag.getData_agendamento(), ag.getHora_fim());

            if (agStart.isBefore(fim) && agEnd.isAfter(inicio)) {
                AgendamentoImpactado impacto = new AgendamentoImpactado();
                impacto.setIdAgendamento(ag.getId_agendamento());
                impacto.setData(ag.getData_agendamento().toString());
                impacto.setHoraInicio(ag.getHora_inicio().toString());
                impacto.setHoraFim(ag.getHora_fim().toString());
                impacto.setNomePaciente(ag.getPaciente().getUsuario().getNome());
                alertas.add(impacto);
            }
        }

        return alertas;
    }

}
