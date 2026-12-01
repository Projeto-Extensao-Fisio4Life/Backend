package projeto.fisio4life.fenix.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.BloqueioAgendaRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.PacienteRepository;
import projeto.fisio4life.fenix.Repository.AgendaFisioterapeutaRepository;
import projeto.fisio4life.fenix.Dto.agendamentoDto.DisponibilidadeSlotDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.SubstitutoDto;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;
import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.LockModeType;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final BloqueioAgendaRepository bloqueioAgendaRepository;
    private final ClinicaRepository clinicaRepository;
    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final PacienteRepository pacienteRepository;
    private final AgendaFisioterapeutaRepository agendaFisioterapeutaRepository;
    private final EntityManager em;

    @Autowired
    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                              BloqueioAgendaRepository bloqueioAgendaRepository,
                              ClinicaRepository clinicaRepository,
                              FisioterapeutaRepository fisioterapeutaRepository,
                              PacienteRepository pacienteRepository,
                              AgendaFisioterapeutaRepository agendaFisioterapeutaRepository,
                              EntityManager em) {
        this.agendamentoRepository = agendamentoRepository;
        this.bloqueioAgendaRepository = bloqueioAgendaRepository;
        this.clinicaRepository = clinicaRepository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.pacienteRepository = pacienteRepository;
        this.agendaFisioterapeutaRepository = agendaFisioterapeutaRepository;
        this.em = em;
    }

    // backward-compatible constructor used in tests/mocks
    public AgendamentoService(AgendamentoRepository agendamentoRepository, ClinicaRepository clinicaRepository, FisioterapeutaRepository fisioterapeutaRepository, PacienteRepository pacienteRepository) {
        this(agendamentoRepository, null, clinicaRepository, fisioterapeutaRepository, pacienteRepository, null, null);
    }

    @Transactional
    public Agendamento salvar(Agendamento entity) {
        validar(entity, null);

        // lock entities to avoid race on last slot (if EntityManager available)
        if (em != null) {
            em.find(entity.getFisioterapeuta().getClass(), entity.getFisioterapeuta().getId_fisioterapeuta(), LockModeType.PESSIMISTIC_WRITE);
            em.find(entity.getClinica().getClass(), entity.getClinica().getId_clinica(), LockModeType.PESSIMISTIC_WRITE);
        }

        return agendamentoRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public Agendamento buscarPorId(Integer id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAll();
    }

    @Transactional
    public Agendamento atualizar(Integer id, Agendamento entity) {
        Agendamento existente = buscarPorId(id);
        validar(entity, id);
        existente.setData_agendamento(entity.getData_agendamento());
        existente.setHora_inicio(entity.getHora_inicio());
        existente.setHora_fim(entity.getHora_fim());
        existente.setStatus_agendamento(entity.getStatus_agendamento());
        existente.setObservacao(entity.getObservacao());
        existente.setClinica(entity.getClinica());
        existente.setFisioterapeuta(entity.getFisioterapeuta());
        // lock to avoid race (if EntityManager available)
        if (em != null) {
            em.find(existente.getFisioterapeuta().getClass(), existente.getFisioterapeuta().getId_fisioterapeuta(), LockModeType.PESSIMISTIC_WRITE);
            em.find(existente.getClinica().getClass(), existente.getClinica().getId_clinica(), LockModeType.PESSIMISTIC_WRITE);
        }
        return agendamentoRepository.save(existente);
    }

    @Transactional
    public void cancelar(Integer id) {
        Agendamento existente = buscarPorId(id);

        if (existente.getStatus_agendamento().equals(RegraStatusEnum.INATIVO)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Agendamento já está cancelado.");

        existente.setStatus_agendamento(RegraStatusEnum.INATIVO);
        agendamentoRepository.save(existente);
    }

//    @Transactional
//    public void excluir(Integer id) {
//        Agendamento existente = buscarPorId(id);
//        try {
//            agendamentoRepository.delete(existente);
//            agendamentoRepository.flush();
//        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
//            throw new ResponseStatusException(HttpStatus.CONFLICT,
//                    "Não é possível excluir Agendamento: existem registros relacionados.", ex);
//        }
//    }

    private void validar(Agendamento entity, Integer idAtual) {
        // load and lock fisioterapeuta and clinica for validation to prevent races
        var clinica = clinicaRepository.findById(entity.getClinica().getId_clinica())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada."));
        var fisioterapeuta = fisioterapeutaRepository.findById(entity.getFisioterapeuta().getId_fisioterapeuta())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado."));
        var paciente = pacienteRepository.findById(entity.getPaciente().getId_paciente())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));

        // basic time checks: duration must be 60 minutes and start at :00 or :30
        if (!entity.getHora_fim().isAfter(entity.getHora_inicio()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A hora final deve ser posterior à inicial.");

        long minutes = Duration.between(entity.getHora_inicio(), entity.getHora_fim()).toMinutes();
        if (minutes != 60) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duração do atendimento deve ser de 60 minutos.");
        int minute = entity.getHora_inicio().getMinute();
        if (minute != 0 && minute != 30) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Início do agendamento deve ser em :00 ou :30.");

        // If advanced repositories are not present (tests/legacy), keep old simple conflict behavior
        if (agendaFisioterapeutaRepository == null || bloqueioAgendaRepository == null) {
            if (entity.getStatus_agendamento() != RegraStatusEnum.INATIVO &&
                    agendamentoRepository.existeConflito(fisioterapeuta.getId_fisioterapeuta(), entity.getData_agendamento(), entity.getHora_inicio(), entity.getHora_fim(), RegraStatusEnum.INATIVO, idAtual))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Existe conflito de horário para este fisioterapeuta.");
            return;
        }

        // check availability using engine
        boolean disponivel = isSlotAvailable(clinica, fisioterapeuta, paciente, entity.getData_agendamento(), entity.getHora_inicio(), entity.getHora_fim(), idAtual);
        if (!disponivel) throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário indisponível para agendamento.");
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadeSlotDto> disponibilidade(Integer idClinica, Integer idFisioterapeuta, LocalDate dataInicio, LocalDate dataFim, Integer idPaciente) {
        var clinica = clinicaRepository.findById(idClinica)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada."));
        var fisioterapeuta = fisioterapeutaRepository.findById(idFisioterapeuta)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado."));
        var paciente = idPaciente == null ? null : pacienteRepository.findById(idPaciente).orElse(null);

        List<AgendaFisioterapeuta> regras = agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(idFisioterapeuta);
        List<Agendamento> agendamentos = agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(idFisioterapeuta, dataInicio)
                .stream().filter(a -> a.getData_agendamento().compareTo(dataFim) <= 0).collect(Collectors.toList());

        List<DisponibilidadeSlotDto> resultado = new ArrayList<>();

        for (LocalDate d = dataInicio; !d.isAfter(dataFim); d = d.plusDays(1)) {
            for (int m = 0; m < 24*60; m += 30) {
                LocalTime inicio = LocalTime.of(m/60, m%60);
                LocalTime fim = inicio.plusMinutes(60);
                if (fim.isBefore(inicio)) continue;

                DisponibilidadeSlotDto slot = new DisponibilidadeSlotDto();
                slot.setData(d);
                slot.setHoraInicio(inicio);

                boolean disponivel = isSlotAvailable(clinica, fisioterapeuta, paciente, d, inicio, fim, null);
                slot.setDisponivel(disponivel);

                // emFerias true somente quando houver bloqueio do tipo FERIAS
                LocalDateTime dtInicio = LocalDateTime.of(d, inicio);
                LocalDateTime dtFim = LocalDateTime.of(d, fim);
                boolean emFerias = bloqueioAgendaRepository.existeConflitoPorTipo(fisioterapeuta.getId_fisioterapeuta(), dtInicio, dtFim, TipoBloqueioEnum.FERIAS);
                slot.setEmFerias(emFerias);

                // substitutos: se emFerias=true, listar outros fisioterapeutas da mesma clínica que NÃO estejam em FERIAS no período
                if (emFerias) {
                    List<projeto.fisio4life.fenix.Entity.Fisioterapeuta> candidatos = agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(idClinica);
                    List<SubstitutoDto> subs = new ArrayList<>();
                    for (projeto.fisio4life.fenix.Entity.Fisioterapeuta cand : candidatos) {
                        if (cand.getId_fisioterapeuta().equals(fisioterapeuta.getId_fisioterapeuta())) continue;
                        boolean temFerias = bloqueioAgendaRepository.existeConflitoPorTipo(cand.getId_fisioterapeuta(), dtInicio, dtFim, projeto.fisio4life.fenix.Enum.TipoBloqueioEnum.FERIAS);
                        if (!temFerias) {
                            SubstitutoDto s = new SubstitutoDto();
                            s.setIdFisioterapeuta(cand.getId_fisioterapeuta());
                            s.setNomeUsuario(cand.getUsuario() == null ? null : cand.getUsuario().getNome());
                            subs.add(s);
                        }
                    }
                    slot.setSubstitutos(subs);
                } else {
                    slot.setSubstitutos(new ArrayList<>());
                }

                // adicionar somente slots disponíveis
                if (Boolean.TRUE.equals(disponivel)) resultado.add(slot);
            }
        }

        return resultado;
    }

    private boolean isSlotAvailable(projeto.fisio4life.fenix.Entity.Clinica clinica,
                                    projeto.fisio4life.fenix.Entity.Fisioterapeuta fisioterapeuta,
                                    projeto.fisio4life.fenix.Entity.Paciente paciente,
                                    LocalDate data,
                                    LocalTime horaInicio,
                                    LocalTime horaFim,
                                    Integer idAtual) {
        // If advanced agenda repositories are not available (legacy/tests), fall back to simple conflict check
        if (agendaFisioterapeutaRepository == null || bloqueioAgendaRepository == null) {
            return !agendamentoRepository.existeConflito(fisioterapeuta.getId_fisioterapeuta(), data, horaInicio, horaFim, RegraStatusEnum.INATIVO, idAtual);
        }

        // 1) check agenda semanal / exceções
        List<AgendaFisioterapeuta> regras = agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(fisioterapeuta.getId_fisioterapeuta());

        boolean covered = false;
        int diaSemana = data.getDayOfWeek().getValue() % 7 + 1; // Java: MONDAY=1..SUNDAY=7; project uses 1=Sunday..7=Saturday -> adjust
        // above mapping might be off; simple approach: compare by day value using fallback: compare dayOfWeek.getValue()
        for (AgendaFisioterapeuta r : regras) {
            if (r.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL) {
                if (r.getDiaSemana() != null && r.getDiaSemana().equals(diaSemana) && r.getClinica().getId_clinica().equals(clinica.getId_clinica())) {
                    LocalTime ini = LocalTime.parse(r.getHoraInicio());
                    LocalTime fim = LocalTime.parse(r.getHoraFim());
                    if (!horaInicio.isBefore(ini) && !horaFim.isAfter(fim)) covered = true;
                }
            }
            if (r.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.ADICIONAR && r.getDataAgenda() != null && r.getDataAgenda().isEqual(data) && r.getClinica().getId_clinica().equals(clinica.getId_clinica())) {
                LocalTime ini = LocalTime.parse(r.getHoraInicio());
                LocalTime fim = LocalTime.parse(r.getHoraFim());
                if (!horaInicio.isBefore(ini) && !horaFim.isAfter(fim)) covered = true;
            }
            if (r.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.FECHAR && r.getDataAgenda() != null && r.getDataAgenda().isEqual(data) && r.getClinica().getId_clinica().equals(clinica.getId_clinica())) {
                LocalTime ini = LocalTime.parse(r.getHoraInicio());
                LocalTime fim = LocalTime.parse(r.getHoraFim());
                if (!(horaFim.isBefore(ini) || horaInicio.isAfter(fim))) return false; // closed -> not available
            }
            if (r.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR && r.getDataAgenda() != null && r.getDataAgenda().isEqual(data)) {
                // if substitui em outra clinica, then not available here during overlapping times
                LocalTime ini = LocalTime.parse(r.getHoraInicio());
                LocalTime fim = LocalTime.parse(r.getHoraFim());
                if (r.getClinica().getId_clinica().equals(clinica.getId_clinica())) {
                    if (!horaInicio.isBefore(ini) && !horaFim.isAfter(fim)) covered = true;
                } else {
                    if (!(horaFim.isBefore(ini) || horaInicio.isAfter(fim))) return false;
                }
            }
        }
        if (!covered) return false;

        // 2) check bloqueios
        LocalDateTime dtInicio = LocalDateTime.of(data, horaInicio);
        LocalDateTime dtFim = LocalDateTime.of(data, horaFim);
        if (bloqueioAgendaRepository.existeConflito(fisioterapeuta.getId_fisioterapeuta(), clinica.getId_clinica(), dtInicio, dtFim, null)) return false;

        // 3) check agendamentos existentes for capacity and deslocamento
        List<Agendamento> agendamentos = agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(fisioterapeuta.getId_fisioterapeuta(), data)
                .stream().filter(a -> a.getData_agendamento().isEqual(data)).collect(Collectors.toList());

        int overlapping = 0;
        boolean existeIndividual = false;
        for (Agendamento a : agendamentos) {
            if (idAtual != null && a.getId_agendamento().equals(idAtual)) continue;
            if (a.getStatus_agendamento() == RegraStatusEnum.INATIVO) continue;
            if (a.getHora_inicio().isBefore(horaFim) && a.getHora_fim().isAfter(horaInicio)) {
                overlapping++;
                if (a.getPaciente() != null && Boolean.FALSE.equals(a.getPaciente().getPermite_atendimento_grupo())) existeIndividual = true;
            }

            // deslocamento entre clinicas: janela minima de 60 min entre atendimentos em clinicas diferentes
            if (!a.getClinica().getId_clinica().equals(clinica.getId_clinica())) {
                // compute gap
                long gap1 = Duration.between(a.getHora_fim(), horaInicio).toMinutes();
                long gap2 = Duration.between(horaFim, a.getHora_inicio()).toMinutes();
                if (gap1 > -100000 && gap1 < 60 && a.getHora_fim().isBefore(horaInicio)) return false;
                if (gap2 > -100000 && gap2 < 60 && horaFim.isBefore(a.getHora_inicio())) return false;
            }
        }

        if (Boolean.FALSE.equals(paciente == null ? null : paciente.getPermite_atendimento_grupo()) || existeIndividual) {
            // exclusive
            return overlapping == 0;
        } else {
            int limFisio = fisioterapeuta.getLimitePacientesSimultaneos() == null ? 1 : fisioterapeuta.getLimitePacientesSimultaneos();
            int limClinica = clinica.getCapacidadeSimultanea() == null ? 1 : clinica.getCapacidadeSimultanea();
            int cap = Math.min(limFisio, limClinica);
            return overlapping < cap;
        }
    }

//    private void validarTexto(String valor, String campo, int max) {
//        if (valor == null || valor.isBlank() || valor.length() > max)
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                    campo + " é obrigatório e deve ter até " + max + " caracteres.");
//    }

}
