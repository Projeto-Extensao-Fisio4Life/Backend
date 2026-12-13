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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

    private static final LocalDate DATA_MINIMA = LocalDate.of(1900, 1, 1);
    private static final LocalDate DATA_MAXIMA = LocalDate.of(2999, 12, 31);
    private static final LocalTime FIM_DO_DIA = LocalTime.of(23, 59, 59);

    @Transactional(readOnly = true)
    public List<BloqueioAgenda> listarPorFisioterapeuta(Integer idFisioterapeuta) {
        return listarPorFisioterapeuta(idFisioterapeuta, null, null);
    }

    @Transactional(readOnly = true)
    public List<BloqueioAgenda> listarPorFisioterapeuta(Integer idFisioterapeuta,
                                                        LocalDate dataInicio,
                                                        LocalDate dataFim) {
        if (dataInicio == null && dataFim == null) {
            return bloqueioAgendaRepository.findByFisioterapeutaId(idFisioterapeuta);
        }
        LocalDate inicio = dataInicio != null ? dataInicio : DATA_MINIMA;
        LocalDate fim = dataFim != null ? dataFim : DATA_MAXIMA;
        if (fim.isBefore(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data final não pode ser anterior à data inicial.");
        }
        return bloqueioAgendaRepository.findByFisioterapeutaIdAndPeriodo(
                idFisioterapeuta,
                inicio.atStartOfDay(),
                fim.atTime(FIM_DO_DIA));
    }

    @Transactional(readOnly = true)
    public BloqueioAgenda buscarPorId(Integer id) {
        return bloqueioAgendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado"));
    }

    private void validarFisioterapeutaEClinica(BloqueioAgenda entidade) {
        if (entidade.getFisioterapeuta() == null || entidade.getFisioterapeuta().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fisioterapeuta é obrigatório");
        }
        Integer idFisio = entidade.getFisioterapeuta().getId();
        if (fisioterapeutaRepository.findById(idFisio).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado");
        }

        if (entidade.getClinica() != null) {
            Integer idClinica = entidade.getClinica().getId();
            if (clinicaRepository.findById(idClinica).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada");
            }
        }
    }

    private void prepararEValidar(BloqueioAgenda entidade, Integer idAtual) {
        if (entidade.getTipoBloqueio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipoBloqueio é obrigatório");
        }
        if (entidade.getDataInicio() == null || entidade.getDataFim() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "dataInicio e dataFim são obrigatórias");
        }

        if (entidade.getTipoBloqueio() == TipoBloqueioEnum.FERIAS) {
            entidade.setClinica(null);
        }

        // FOLGA e FERIAS são sempre de dia inteiro; COMPROMISSO pode ser parcial.
        if (entidade.getTipoBloqueio() == TipoBloqueioEnum.FOLGA
                || entidade.getTipoBloqueio() == TipoBloqueioEnum.FERIAS) {
            entidade.setDiaInteiro(true);
        }

        if (Boolean.TRUE.equals(entidade.getDiaInteiro())) {
            entidade.setDataInicio(entidade.getDataInicio().toLocalDate().atStartOfDay());
            entidade.setDataFim(entidade.getDataFim().toLocalDate().atTime(23, 59, 59));
        } else if (!entidade.getDataInicio().isBefore(entidade.getDataFim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para bloqueio parcial (diaInteiro = false), dataInicio deve ser anterior a dataFim");
        }

        validarFisioterapeutaEClinica(entidade);

        if (!entidade.getDataFim().isAfter(entidade.getDataInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dataFim deve ser posterior a dataInicio");
        }
        Integer idClinica = entidade.getClinica() != null ? entidade.getClinica().getId() : null;
        boolean conflito = bloqueioAgendaRepository.existeConflito(
                entidade.getFisioterapeuta().getId(),
                idClinica,
                entidade.getDataInicio(),
                entidade.getDataFim(),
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
        entidadeAtualizada.setId(id);
        return bloqueioAgendaRepository.save(entidadeAtualizada);
    }

    @Transactional
    public void deletar(Integer id) {
        BloqueioAgenda existente = bloqueioAgendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BloqueioAgenda não encontrado para exclusão"));
        bloqueioAgendaRepository.delete(existente);
    }

    public List<AgendamentoImpactado> verificarConflitos(BloqueioAgenda entidade) {
        LocalDateTime inicio = entidade.getDataInicio();
        LocalDateTime fim = entidade.getDataFim();

        List<Agendamento> agendamentosFuturos = agendamentoRepository
                .findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
                        entidade.getFisioterapeuta().getId(), inicio.toLocalDate());

        List<AgendamentoImpactado> alertas = new ArrayList<>();
        Integer idClinicaBloqueio = entidade.getClinica() != null ? entidade.getClinica().getId() : null;

        for (Agendamento ag : agendamentosFuturos) {
            if (idClinicaBloqueio != null && !ag.getClinica().getId().equals(idClinicaBloqueio)) {
                continue;
            }

            LocalDateTime agStart = LocalDateTime.of(ag.getDataAgendamento(), ag.getHoraInicio());
            LocalDateTime agEnd = LocalDateTime.of(ag.getDataAgendamento(), ag.getHoraFim());

            if (agStart.isBefore(fim) && agEnd.isAfter(inicio)) {
                AgendamentoImpactado impacto = new AgendamentoImpactado();
                impacto.setIdAgendamento(ag.getId());
                impacto.setData(ag.getDataAgendamento().toString());
                impacto.setHoraInicio(ag.getHoraInicio());
                impacto.setHoraFim(ag.getHoraFim());
                impacto.setNomePaciente(ag.getPaciente().getUsuario().getNome());
                alertas.add(impacto);
            }
        }

        return alertas;
    }

}
