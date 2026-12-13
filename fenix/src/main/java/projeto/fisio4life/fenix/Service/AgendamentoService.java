package projeto.fisio4life.fenix.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Dto.agendamentoDto.DisponibilidadeDiaDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.HorarioDisponivelDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.ProfissionalDisponivelDto;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;
import projeto.fisio4life.fenix.Repository.AgendaFisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.BloqueioAgendaRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.PacienteRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

@Service
public class AgendamentoService {

    private static final int DURACAO_ATENDIMENTO_MINUTOS = 60;
    private static final int INTERVALO_INICIO_MINUTOS = 30;
    private static final int DESLOCAMENTO_MINUTOS = 60;
    private static final int MAX_DIAS_CONSULTA = 42;
    private static final LocalTime FIM_DO_DIA = LocalTime.of(23, 59, 59);

    private final AgendamentoRepository agendamentoRepository;
    private final BloqueioAgendaRepository bloqueioAgendaRepository;
    private final ClinicaRepository clinicaRepository;
    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final PacienteRepository pacienteRepository;
    private final AgendaFisioterapeutaRepository agendaFisioterapeutaRepository;
    private final EntityManager em;
    private final ServicoContratadoService servicoContratadoService;

    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                              BloqueioAgendaRepository bloqueioAgendaRepository,
                              ClinicaRepository clinicaRepository,
                              FisioterapeutaRepository fisioterapeutaRepository,
                              PacienteRepository pacienteRepository,
                              AgendaFisioterapeutaRepository agendaFisioterapeutaRepository,
                              EntityManager em,
                              ServicoContratadoService servicoContratadoService) {
        this.agendamentoRepository = agendamentoRepository;
        this.bloqueioAgendaRepository = bloqueioAgendaRepository;
        this.clinicaRepository = clinicaRepository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.pacienteRepository = pacienteRepository;
        this.agendaFisioterapeutaRepository = agendaFisioterapeutaRepository;
        this.em = em;
        this.servicoContratadoService = servicoContratadoService;
    }

    @Transactional
    public Agendamento salvar(Agendamento entity) {
        validar(entity, null, true);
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
        return listarTodos(null, null, null, null, null);
    }

    /**
     * Lista agendamentos aplicando filtros opcionais. Sem filtros, retorna todos (ordenados por
     * data/hora). É a base das telas de agenda do paciente, do fisioterapeuta e do dono.
     */
    @Transactional(readOnly = true)
    public List<Agendamento> listarTodos(Integer idClinica,
                                         Integer idFisioterapeuta,
                                         Integer idPaciente,
                                         LocalDate dataInicio,
                                         LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data final não pode ser anterior à data inicial.");
        }
        if (idClinica == null && idFisioterapeuta == null && idPaciente == null
                && dataInicio == null && dataFim == null) {
            return agendamentoRepository.findAll().stream()
                    .sorted(Comparator.comparing(Agendamento::getDataAgendamento)
                            .thenComparing(Agendamento::getHoraInicio))
                    .toList();
        }
        return agendamentoRepository.buscarComFiltros(
                idClinica, idFisioterapeuta, idPaciente, dataInicio, dataFim);
    }

    @Transactional
    public Agendamento atualizar(Integer id, Agendamento entity) {
        Agendamento existente = buscarPorId(id);
        boolean mudouHorario = horarioMudou(existente, entity);
        validar(entity, id, mudouHorario);
        existente.setDataAgendamento(entity.getDataAgendamento());
        existente.setHoraInicio(entity.getHoraInicio());
        existente.setHoraFim(entity.getHoraFim());
        existente.setStatusAgendamento(entity.getStatusAgendamento());
        existente.setObservacao(entity.getObservacao());
        existente.setClinica(entity.getClinica());
        existente.setFisioterapeuta(entity.getFisioterapeuta());
        existente.setPaciente(entity.getPaciente());
        existente.setServicoContratado(entity.getServicoContratado());
        return agendamentoRepository.save(existente);
    }

    @Transactional
    public void cancelar(Integer id) {
        Agendamento existente = buscarPorId(id);

        if (existente.getStatusAgendamento().equals(RegraStatusEnum.INATIVO)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Agendamento já está cancelado.");
        }

        existente.setStatusAgendamento(RegraStatusEnum.INATIVO);
        agendamentoRepository.save(existente);
    }

    private boolean horarioMudou(Agendamento existente, Agendamento novo) {
        if (novo == null) return false;
        boolean dataMudou = novo.getDataAgendamento() != null
                && !novo.getDataAgendamento().equals(existente.getDataAgendamento());
        boolean horaMudou = novo.getHoraInicio() != null
                && !novo.getHoraInicio().equals(existente.getHoraInicio());
        return dataMudou || horaMudou;
    }

    private void validar(Agendamento entity, Integer idAtual, boolean exigirFuturo) {
        if (entity.getClinica() == null || entity.getFisioterapeuta() == null
                || entity.getPaciente() == null || entity.getServicoContratado() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Clínica, fisioterapeuta, paciente e serviço contratado são obrigatórios.");
        }
        if (entity.getDataAgendamento() == null || entity.getHoraInicio() == null || entity.getHoraFim() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data e horários do agendamento são obrigatórios.");
        }

        // 1) contrato: carrega e bloqueia primeiro (ordem de lock: contrato -> clínica -> fisioterapeuta)
        ServicoContratado contrato = validarContrato(entity);

        // 2) clínica
        Clinica clinica = clinicaRepository.findById(entity.getClinica().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada."));
        if (em != null) {
            em.find(Clinica.class, clinica.getId(), LockModeType.PESSIMISTIC_WRITE);
        }

        // 3) fisioterapeuta
        Fisioterapeuta fisioterapeuta = fisioterapeutaRepository.findById(entity.getFisioterapeuta().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado."));
        if (em != null) {
            em.find(Fisioterapeuta.class, fisioterapeuta.getId(), LockModeType.PESSIMISTIC_WRITE);
        }

        // 4) paciente
        Paciente paciente = pacienteRepository.findById(entity.getPaciente().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));

        entity.setClinica(clinica);
        entity.setFisioterapeuta(fisioterapeuta);
        entity.setPaciente(paciente);
        entity.setServicoContratado(contrato);

        // regras temporais do slot (60 min, início em :00 ou :30, sem cruzar meia-noite)
        if (!entity.getHoraFim().isAfter(entity.getHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A hora final deve ser posterior à inicial.");
        }

        long minutes = Duration.between(entity.getHoraInicio(), entity.getHoraFim()).toMinutes();
        if (minutes != DURACAO_ATENDIMENTO_MINUTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duração do atendimento deve ser de 60 minutos.");
        }

        int minute = entity.getHoraInicio().getMinute();
        if (minute != 0 && minute != 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Início do agendamento deve ser em :00 ou :30.");
        }

        if (exigirFuturo && !slotNoFuturo(entity.getDataAgendamento(), entity.getHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível agendar para um horário que já passou.");
        }

        boolean disponivel = calcularDisponibilidade(
                clinica, fisioterapeuta, paciente,
                entity.getDataAgendamento(), entity.getHoraInicio(), entity.getHoraFim(), idAtual);
        if (!disponivel) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário indisponível para agendamento.");
        }
    }

    private ServicoContratado validarContrato(Agendamento entity) {
        ServicoContratado contrato = servicoContratadoService.buscarParaAtualizacao(
                entity.getServicoContratado().getId());

        if (contrato.getPaciente() == null
                || !contrato.getPaciente().getId().equals(entity.getPaciente().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O serviço contratado não pertence ao paciente informado.");
        }
        if (contrato.getStatusServico() != StatusServicoContratadoEnum.EM_ANDAMENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não está em andamento.");
        }
        if (contrato.getSessoesUtilizadas() >= contrato.getSessoesContratadas()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O serviço contratado não possui saldo de sessões.");
        }
        return contrato;
    }

    /**
     * Disponibilidade agrupada por data.
     *
     * <p>Um dia só aparece se possuir ao menos um horário agendável. Um horário só aparece se
     * possuir ao menos um profissional disponível (quando {@code idFisioterapeuta} é nulo, a
     * resposta lista todos os habilitados naquele horário).</p>
     */
    @Transactional(readOnly = true)
    public List<DisponibilidadeDiaDto> disponibilidade(Integer idClinica,
                                                       Integer idFisioterapeuta,
                                                       LocalDate dataInicio,
                                                       LocalDate dataFim,
                                                       Integer idPaciente) {
        validarPeriodo(dataInicio, dataFim);

        Clinica clinica = clinicaRepository.findById(idClinica)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada."));
        Paciente paciente = idPaciente == null
                ? null
                : pacienteRepository.findById(idPaciente).orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));

        List<Fisioterapeuta> fisioterapeutas;
        if (idFisioterapeuta != null) {
            Fisioterapeuta fisioterapeuta = fisioterapeutaRepository.findById(idFisioterapeuta)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado."));
            fisioterapeutas = List.of(fisioterapeuta);
        } else {
            fisioterapeutas = agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(idClinica);
        }
        if (fisioterapeutas.isEmpty()) {
            return List.of();
        }

        List<Integer> idsFisioterapeutas = fisioterapeutas.stream()
                .map(Fisioterapeuta::getId)
                .toList();

        Map<Integer, List<AgendaFisioterapeuta>> regrasPorFisioterapeuta = new HashMap<>();
        for (AgendaFisioterapeuta regra : agendaFisioterapeutaRepository.findByFisioterapeutaIds(idsFisioterapeutas)) {
            if (regra.getFisioterapeuta() == null) continue;
            regrasPorFisioterapeuta
                    .computeIfAbsent(regra.getFisioterapeuta().getId(), id -> new ArrayList<>())
                    .add(regra);
        }

        List<BloqueioAgenda> bloqueios = bloqueioAgendaRepository.findConflitantesNoPeriodo(
                idsFisioterapeutas,
                dataInicio.atStartOfDay(),
                dataFim.atTime(FIM_DO_DIA));
        List<Agendamento> agendamentosDoFisioterapeuta = agendamentoRepository
                .findByFisioterapeutaIdsAndDataBetween(idsFisioterapeutas, dataInicio, dataFim);
        List<Agendamento> agendamentosDaClinica = agendamentoRepository
                .findByClinicaIdAndDataBetween(idClinica, dataInicio, dataFim);

        Map<LocalDate, List<Agendamento>> agendamentosDaClinicaPorDia = new HashMap<>();
        for (Agendamento agendamento : agendamentosDaClinica) {
            agendamentosDaClinicaPorDia
                    .computeIfAbsent(agendamento.getDataAgendamento(), dia -> new ArrayList<>())
                    .add(agendamento);
        }

        Map<Integer, Map<LocalDate, List<Agendamento>>> agendamentosPorFisioEDia = new HashMap<>();
        for (Agendamento agendamento : agendamentosDoFisioterapeuta) {
            if (agendamento.getFisioterapeuta() == null) continue;
            agendamentosPorFisioEDia
                    .computeIfAbsent(agendamento.getFisioterapeuta().getId(), id -> new HashMap<>())
                    .computeIfAbsent(agendamento.getDataAgendamento(), dia -> new ArrayList<>())
                    .add(agendamento);
        }

        List<DisponibilidadeDiaDto> resultado = new ArrayList<>();

        for (LocalDate data = dataInicio; !data.isAfter(dataFim); data = data.plusDays(1)) {
            Map<LocalTime, List<ProfissionalDisponivelDto>> disponiveisPorHorario = new TreeMap<>();
            List<Agendamento> agendamentosDaClinicaDoDia =
                    agendamentosDaClinicaPorDia.getOrDefault(data, List.of());

            for (Fisioterapeuta fisioterapeuta : fisioterapeutas) {
                List<AgendaFisioterapeuta> regras = regrasPorFisioterapeuta
                        .getOrDefault(fisioterapeuta.getId(), List.of());
                List<Agendamento> agendamentosDoFisioDoDia = agendamentosPorFisioEDia
                        .getOrDefault(fisioterapeuta.getId(), Map.of())
                        .getOrDefault(data, List.of());

                for (LocalTime horaInicio : candidatosDoDia(regras, data, idClinica)) {
                    if (!slotNoFuturo(data, horaInicio)) continue;

                    LocalTime horaFim = horaInicio.plusMinutes(DURACAO_ATENDIMENTO_MINUTOS);
                    boolean disponivel = isSlotAvailable(
                            clinica, fisioterapeuta, paciente, data, horaInicio, horaFim, null,
                            regras, bloqueios, agendamentosDoFisioDoDia, agendamentosDaClinicaDoDia);
                    if (!disponivel) continue;

                    disponiveisPorHorario
                            .computeIfAbsent(horaInicio, hora -> new ArrayList<>())
                            .add(new ProfissionalDisponivelDto(
                                    fisioterapeuta.getId(), nomeDoProfissional(fisioterapeuta)));
                }
            }

            if (disponiveisPorHorario.isEmpty()) continue;

            DisponibilidadeDiaDto dia = new DisponibilidadeDiaDto(data);
            disponiveisPorHorario.forEach((horaInicio, profissionais) -> {
                profissionais.sort(Comparator.comparing(
                        p -> p.getNome() == null ? "" : p.getNome(),
                        String.CASE_INSENSITIVE_ORDER));
                HorarioDisponivelDto horario = new HorarioDisponivelDto(horaInicio);
                horario.setProfissionais(profissionais);
                dia.getHorarios().add(horario);
            });
            resultado.add(dia);
        }

        return resultado;
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "As datas de início e fim são obrigatórias.");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data final não pode ser anterior à data inicial.");
        }
        if (ChronoUnit.DAYS.between(dataInicio, dataFim) > MAX_DIAS_CONSULTA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O período máximo de consulta é de " + MAX_DIAS_CONSULTA + " dias.");
        }
    }

    private boolean slotNoFuturo(LocalDate data, LocalTime horaInicio) {
        return LocalDateTime.of(data, horaInicio).isAfter(LocalDateTime.now());
    }

    private String nomeDoProfissional(Fisioterapeuta fisioterapeuta) {
        return fisioterapeuta.getUsuario() == null ? null : fisioterapeuta.getUsuario().getNome();
    }

    /**
     * Gera os inícios de slot (:00/:30) cobertos pela grade do fisioterapeuta na data/clínica.
     * Nunca gera um slot que cruze a meia-noite.
     */
    private List<LocalTime> candidatosDoDia(List<AgendaFisioterapeuta> regras,
                                            LocalDate data,
                                            Integer idClinica) {
        int diaSemana = data.getDayOfWeek().getValue() % 7 + 1;
        boolean temSubstituicaoNaData = regras.stream().anyMatch(r ->
                r.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR
                        && data.equals(r.getDataAgenda()));

        Set<LocalTime> candidatos = new TreeSet<>();

        for (AgendaFisioterapeuta regra : regras) {
            if (regra.getClinica() == null || !idClinica.equals(regra.getClinica().getId())) continue;

            boolean aplicavel;
            if (temSubstituicaoNaData) {
                aplicavel = regra.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR
                        && data.equals(regra.getDataAgenda());
            } else {
                aplicavel = regra.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL
                        && regra.getDiaSemana() != null
                        && regra.getDiaSemana().equals(diaSemana);
            }
            if (!aplicavel) continue;

            LocalTime inicio = alinharInicio(regra.getHoraInicio());
            while (inicio != null && !inicio.isBefore(regra.getHoraInicio())) {
                LocalTime fim = inicio.plusMinutes(DURACAO_ATENDIMENTO_MINUTOS);
                // fim antes do início = cruzou a meia-noite; fim depois da janela = não cabe
                if (fim.isBefore(inicio) || fim.isAfter(regra.getHoraFim())) break;
                candidatos.add(inicio);

                LocalTime proximo = inicio.plusMinutes(INTERVALO_INICIO_MINUTOS);
                if (!proximo.isAfter(inicio)) break;
                inicio = proximo;
            }
        }

        return new ArrayList<>(candidatos);
    }

    private LocalTime alinharInicio(LocalTime hora) {
        LocalTime base = hora.withSecond(0).withNano(0);
        int resto = base.getMinute() % INTERVALO_INICIO_MINUTOS;
        return resto == 0 ? base : base.plusMinutes(INTERVALO_INICIO_MINUTOS - resto);
    }

    private boolean calcularDisponibilidade(Clinica clinica,
                                            Fisioterapeuta fisioterapeuta,
                                            Paciente paciente,
                                            LocalDate data,
                                            LocalTime horaInicio,
                                            LocalTime horaFim,
                                            Integer idAtual) {
        List<AgendaFisioterapeuta> regras = agendaFisioterapeutaRepository
                .findByFisioterapeutaId_fisioterapeuta(fisioterapeuta.getId());
        List<BloqueioAgenda> bloqueios = bloqueioAgendaRepository.findByFisioterapeutaIdAndPeriodo(
                fisioterapeuta.getId(),
                data.atStartOfDay(),
                data.atTime(FIM_DO_DIA));
        List<Agendamento> agendamentosDoFisioterapeuta = agendamentoRepository
                .findByFisioterapeutaIdsAndDataBetween(List.of(fisioterapeuta.getId()), data, data);
        List<Agendamento> agendamentosDaClinica = agendamentoRepository
                .findByClinicaIdAndDataBetween(clinica.getId(), data, data);

        return isSlotAvailable(clinica, fisioterapeuta, paciente, data, horaInicio, horaFim, idAtual,
                regras, bloqueios, agendamentosDoFisioterapeuta, agendamentosDaClinica);
    }

    private boolean isSlotAvailable(Clinica clinica,
                                    Fisioterapeuta fisioterapeuta,
                                    Paciente paciente,
                                    LocalDate data,
                                    LocalTime horaInicio,
                                    LocalTime horaFim,
                                    Integer idAtual,
                                    List<AgendaFisioterapeuta> regras,
                                    List<BloqueioAgenda> bloqueios,
                                    List<Agendamento> agendamentosDoFisioterapeuta,
                                    List<Agendamento> agendamentosDaClinica) {

        if (!slotCobertoPelaGrade(regras, data, clinica.getId(), horaInicio, horaFim)) {
            return false;
        }

        LocalDateTime dtInicio = LocalDateTime.of(data, horaInicio);
        LocalDateTime dtFim = LocalDateTime.of(data, horaFim);
        if (bloqueioConflitante(bloqueios, fisioterapeuta.getId(), clinica.getId(), dtInicio, dtFim)) {
            return false;
        }

        int sobreposicoesFisioterapeuta = 0;
        boolean existeAtendimentoIndividual = false;

        for (Agendamento agendamento : agendamentosDoFisioterapeuta) {
            if (idAtual != null && idAtual.equals(agendamento.getId())) continue;
            if (agendamento.getStatusAgendamento() == RegraStatusEnum.INATIVO) continue;
            if (!data.equals(agendamento.getDataAgendamento())) continue;

            boolean sobrepoe = horaInicio.isBefore(agendamento.getHoraFim())
                    && horaFim.isAfter(agendamento.getHoraInicio());

            if (sobrepoe) {
                sobreposicoesFisioterapeuta++;
                if (agendamento.getPaciente() != null
                        && Boolean.FALSE.equals(agendamento.getPaciente().getPermiteAtendimentoGrupo())) {
                    existeAtendimentoIndividual = true;
                }
            } else if (!mesmaClinica(agendamento, clinica)
                    && deslocamentoInsuficiente(agendamento, horaInicio, horaFim)) {
                return false;
            }
        }

        boolean pacienteExigeIndividual = paciente != null
                && Boolean.FALSE.equals(paciente.getPermiteAtendimentoGrupo());
        if (pacienteExigeIndividual || existeAtendimentoIndividual) {
            return sobreposicoesFisioterapeuta == 0;
        }

        int limiteFisioterapeuta = fisioterapeuta.getLimitePacientesSimultaneos() == null
                ? 1 : fisioterapeuta.getLimitePacientesSimultaneos();
        if (sobreposicoesFisioterapeuta >= limiteFisioterapeuta) {
            return false;
        }

        int limiteClinica = clinica.getCapacidadeSimultanea() == null
                ? 1 : clinica.getCapacidadeSimultanea();
        int sobreposicoesClinica = 0;
        for (Agendamento agendamento : agendamentosDaClinica) {
            if (idAtual != null && idAtual.equals(agendamento.getId())) continue;
            if (agendamento.getStatusAgendamento() == RegraStatusEnum.INATIVO) continue;
            if (!data.equals(agendamento.getDataAgendamento())) continue;
            if (!mesmaClinica(agendamento, clinica)) continue;
            if (horaInicio.isBefore(agendamento.getHoraFim()) && horaFim.isAfter(agendamento.getHoraInicio())) {
                sobreposicoesClinica++;
            }
        }

        return sobreposicoesClinica < limiteClinica;
    }

    private boolean slotCobertoPelaGrade(List<AgendaFisioterapeuta> regras,
                                          LocalDate data,
                                          Integer idClinica,
                                          LocalTime horaInicio,
                                          LocalTime horaFim) {
        int diaSemana = data.getDayOfWeek().getValue() % 7 + 1;
        boolean temSubstituicaoNaData = regras.stream().anyMatch(r ->
                r.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR
                        && data.equals(r.getDataAgenda()));

        for (AgendaFisioterapeuta regra : regras) {
            if (regra.getClinica() == null || !idClinica.equals(regra.getClinica().getId())) continue;

            boolean aplicavel;
            if (temSubstituicaoNaData) {
                aplicavel = regra.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR
                        && data.equals(regra.getDataAgenda());
            } else {
                aplicavel = regra.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL
                        && regra.getDiaSemana() != null
                        && regra.getDiaSemana().equals(diaSemana);
            }
            if (!aplicavel) continue;

            if (!horaInicio.isBefore(regra.getHoraInicio())
                    && !horaFim.isAfter(regra.getHoraFim())
                    && horaFim.isAfter(horaInicio)) {
                return true;
            }
        }
        return false;
    }

    private boolean bloqueioConflitante(List<BloqueioAgenda> bloqueios,
                                        Integer idFisioterapeuta,
                                        Integer idClinica,
                                        LocalDateTime inicio,
                                        LocalDateTime fim) {
        for (BloqueioAgenda bloqueio : bloqueios) {
            if (bloqueio.getFisioterapeuta() == null
                    || !idFisioterapeuta.equals(bloqueio.getFisioterapeuta().getId())) continue;
            if (bloqueio.getClinica() != null
                    && !idClinica.equals(bloqueio.getClinica().getId())) continue;
            if (bloqueio.getDataInicio() == null || bloqueio.getDataFim() == null) continue;
            if (bloqueio.getDataInicio().isBefore(fim) && bloqueio.getDataFim().isAfter(inicio)) {
                return true;
            }
        }
        return false;
    }

    private boolean mesmaClinica(Agendamento agendamento, Clinica clinica) {
        return agendamento.getClinica() != null
                && clinica.getId().equals(agendamento.getClinica().getId());
    }

    private boolean deslocamentoInsuficiente(Agendamento agendamento,
                                             LocalTime horaInicio,
                                             LocalTime horaFim) {
        if (agendamento.getHoraFim() == null || agendamento.getHoraInicio() == null) return false;

        if (agendamento.getHoraFim().isBefore(horaInicio)) {
            long intervalo = Duration.between(agendamento.getHoraFim(), horaInicio).toMinutes();
            return intervalo < DESLOCAMENTO_MINUTOS;
        }
        if (horaFim.isBefore(agendamento.getHoraInicio())) {
            long intervalo = Duration.between(horaFim, agendamento.getHoraInicio()).toMinutes();
            return intervalo < DESLOCAMENTO_MINUTOS;
        }
        return false;
    }
}
