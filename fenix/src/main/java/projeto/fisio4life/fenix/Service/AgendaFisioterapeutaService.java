package projeto.fisio4life.fenix.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaResponseDto.AgendamentoImpactado;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;
import projeto.fisio4life.fenix.Repository.AgendaFisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AgendaFisioterapeutaService {

    private final AgendaFisioterapeutaRepository repository;
    private final AgendamentoRepository agendamentoRepository;
    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final ClinicaRepository clinicaRepository;

    public AgendaFisioterapeutaService(AgendaFisioterapeutaRepository repository, AgendamentoRepository agendamentoRepository,
                                      FisioterapeutaRepository fisioterapeutaRepository, ClinicaRepository clinicaRepository) {
        this.repository = repository;
        this.agendamentoRepository = agendamentoRepository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.clinicaRepository = clinicaRepository;
    }

    @Transactional(readOnly = true)
    public List<AgendaFisioterapeuta> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public AgendaFisioterapeuta buscarPorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "AgendaFisioterapeuta não encontrada"));
    }

    private int horaParaMinutos(String hora) {
        String[] partes = hora.split(":");
        int h = Integer.parseInt(partes[0]);
        int m = Integer.parseInt(partes[1]);
        return h * 60 + m;
    }

    private boolean validoMinuto(String hora) {
        // Deve terminar em :00 ou :30
        String[] partes = hora.split(":");
        int m = Integer.parseInt(partes[1]);
        return m == 0 || m == 30;
    }

    private void validarExistenciaFisioterapeutaClinica(AgendaFisioterapeuta entidade) {
        Integer idFisio = Optional.ofNullable(entidade.getFisioterapeuta())
                .map(f -> f.getId_fisioterapeuta())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fisioterapeuta obrigatório"));
        Integer idClinica = Optional.ofNullable(entidade.getClinica())
                .map(c -> c.getId_clinica())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Clínica obrigatória"));

        // Valida existência
        if (!fisioterapeutaRepository.findById(idFisio).isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fisioterapeuta não encontrado");
        }
        if (!clinicaRepository.findById(idClinica).isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clínica não encontrada");
        }
    }

    private void validarHorarios(AgendaFisioterapeuta entidade) {
        String inicio = entidade.getHoraInicio();
        String fim = entidade.getHoraFim();
        if (horaParaMinutos(inicio) >= horaParaMinutos(fim)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hora início deve ser anterior à hora fim");
        }
        if (!validoMinuto(inicio) || !validoMinuto(fim)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hora início e fim devem terminar em :00 ou :30");
        }
    }

    private void validarConsistenciaTipo(AgendaFisioterapeuta entidade) {
        TipoRegraAgendaFisioterapeutaEnum tipo = entidade.getTipoRegra();
        Integer diaSemana = entidade.getDiaSemana();
        LocalDate dataAgenda = entidade.getDataAgenda();
        LocalDate hoje = LocalDate.now();

        switch (tipo) {
            case SEMANAL:
                if (diaSemana == null || diaSemana < 1 || diaSemana > 7) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Para SEMANAL, diaSemana deve estar entre 1 e 7");
                }
                if (dataAgenda != null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Para SEMANAL, dataAgenda deve ser nula");
                }
                break;
            case SUBSTITUIR, ADICIONAR, FECHAR:
                if (dataAgenda == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Para SUBSTITUIR, ADICIONAR e FECHAR, dataAgenda é obrigatória");
                }
                if (dataAgenda.isBefore(hoje)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dataAgenda deve ser hoje ou data futura");
                }
                if (diaSemana != null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Para SUBSTITUIR, ADICIONAR e FECHAR, diaSemana deve ser nulo");
                }
                break;
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de regra inválido");
        }
    }

    private void validarSobreposicaoEDeslocamento(AgendaFisioterapeuta entidade, Integer idAtual) {
        LocalDate dataManipulada = entidade.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL ? null : entidade.getDataAgenda();
        List<AgendaFisioterapeuta> agendamentosFisio = repository.findByFisioterapeutaId_fisioterapeuta(entidade.getFisioterapeuta().getId_fisioterapeuta());

        int novaHoraInicioMin = horaParaMinutos(entidade.getHoraInicio());
        int novaHoraFimMin = horaParaMinutos(entidade.getHoraFim());

        Integer idClinicaAtual = entidade.getClinica().getId_clinica();

        for (AgendaFisioterapeuta ag : agendamentosFisio) {
            if (idAtual != null && ag.getId_agenda_fisioterapeuta().equals(idAtual)) {
                continue; // Ignorar o próprio ao atualizar
            }

            // Valida regra de data
            // Se SEMANAL, checa diaSemana
            if (entidade.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL) {
                if (ag.getTipoRegra() != TipoRegraAgendaFisioterapeutaEnum.SEMANAL) {
                    continue;
                }
                if (!ag.getDiaSemana().equals(entidade.getDiaSemana())) {
                    continue;
                }
            } else {
                if (ag.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL) {
                    continue;
                }
                if (ag.getDataAgenda() == null || !ag.getDataAgenda().equals(dataManipulada)) {
                    continue;
                }
            }

            int horaInicioAg = horaParaMinutos(ag.getHoraInicio());
            int horaFimAg = horaParaMinutos(ag.getHoraFim());

            // Verifica sobreposição
            boolean overlap = (novaHoraInicioMin < horaFimAg) && (novaHoraFimMin > horaInicioAg);
            if (!overlap) {
                continue;
            }

            // Se for mesma clínica e overlap, é conflito
            if (ag.getClinica().getId_clinica().equals(idClinicaAtual)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Sobreposição de horários para fisioterapeuta na mesma clínica");
            }

            // Se clínicas diferentes, verifica intervalo mínimo de 60 min entre períodos no mesmo dia
            if (!ag.getClinica().getId_clinica().equals(idClinicaAtual) && dataManipulada != null) {
                if (Math.abs(horaInicioAg - novaHoraFimMin) < 60 && ag.getDataAgenda() != null && ag.getDataAgenda().equals(dataManipulada)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Intervalo mínimo de 60 minutos entre atendimentos em clínicas diferentes não respeitado");
                }
                if (Math.abs(novaHoraInicioMin - horaFimAg) < 60 && ag.getDataAgenda() != null && ag.getDataAgenda().equals(dataManipulada)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Intervalo mínimo de 60 minutos entre atendimentos em clínicas diferentes não respeitado");
                }
            }
        }
    }

    private void validarExcecaoAdicionar(AgendaFisioterapeuta entidade, Integer idAtual) {
        if (entidade.getTipoRegra() != TipoRegraAgendaFisioterapeutaEnum.ADICIONAR) {
            return; // Aplica só para ADICIONAR
        }
        Integer diaSemana = entidade.getDiaSemana();
        if (diaSemana == null) {
            // Para ADD, diaSemana não pode ser null pois se baseia na disponibilidade semanal
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Para ADICIONAR, diaSemana não pode ser nulo");
        }

        // Buscar regras SEMANAIS do fisioterapeuta para o dia da semana
        List<AgendaFisioterapeuta> regrasSemanais = repository.findByFisioterapeutaId_fisioterapeutaAndTipoRegraIn(
                entidade.getFisioterapeuta().getId_fisioterapeuta(), List.of(TipoRegraAgendaFisioterapeutaEnum.SEMANAL));

        int novaHoraInicioMin = horaParaMinutos(entidade.getHoraInicio());
        int novaHoraFimMin = horaParaMinutos(entidade.getHoraFim());

        for (AgendaFisioterapeuta ag : regrasSemanais) {
            if (idAtual != null && ag.getId_agenda_fisioterapeuta().equals(idAtual)) {
                continue; // Ignora ao atualizar
            }
            if (!ag.getDiaSemana().equals(diaSemana)) {
                continue;
            }
            int horaInicioAg = horaParaMinutos(ag.getHoraInicio());
            int horaFimAg = horaParaMinutos(ag.getHoraFim());

            boolean overlap = (novaHoraInicioMin < horaFimAg) && (novaHoraFimMin > horaInicioAg);
            if (overlap) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Regra ADICIONAR conflita com disponibilidade SEMANAL");
            }
        }
    }

    @Transactional
    public AgendaFisioterapeuta salvar(AgendaFisioterapeuta entidade) {
        validarExistenciaFisioterapeutaClinica(entidade);
        validarHorarios(entidade);
        validarConsistenciaTipo(entidade);
        validarSobreposicaoEDeslocamento(entidade, null);
        validarExcecaoAdicionar(entidade, null);
        return repository.save(entidade);
    }

    @Transactional
    public AgendaFisioterapeuta atualizar(Integer id, AgendaFisioterapeuta entidadeAtualizada) {
        repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "AgendaFisioterapeuta não encontrada para atualização"));
        validarExistenciaFisioterapeutaClinica(entidadeAtualizada);
        validarHorarios(entidadeAtualizada);
        validarConsistenciaTipo(entidadeAtualizada);
        validarSobreposicaoEDeslocamento(entidadeAtualizada, id);
        validarExcecaoAdicionar(entidadeAtualizada, id);
        entidadeAtualizada.setId_agenda_fisioterapeuta(id);
        return repository.save(entidadeAtualizada);
    }

    @Transactional
    public void deletar(Integer id) {
        AgendaFisioterapeuta entidadeExistente = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "AgendaFisioterapeuta não encontrada para exclusão"));
        repository.delete(entidadeExistente);
    }

    // manter verificarConflitos para consultas externas, se necessário
    public List<AgendamentoImpactado> verificarConflitos(AgendaFisioterapeuta entidade, Integer idAtual) {
        List<TipoRegraAgendaFisioterapeutaEnum> tipos = List.of(
                TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR,
                TipoRegraAgendaFisioterapeutaEnum.ADICIONAR,
                TipoRegraAgendaFisioterapeutaEnum.FECHAR);
        LocalDate hoje = LocalDate.now();

        List<Agendamento> agendamentosFuturos = agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
                entidade.getFisioterapeuta().getId_fisioterapeuta(), hoje);

        List<AgendamentoImpactado> alertas = new ArrayList<>();

        int novaHoraInicioMin = horaParaMinutos(entidade.getHoraInicio());
        int novaHoraFimMin = horaParaMinutos(entidade.getHoraFim());

        for (Agendamento agendamento : agendamentosFuturos) {
            LocalDate dataAgendamento = agendamento.getData_agendamento();

            boolean regraAplica = false;
            if (entidade.getTipoRegra() == TipoRegraAgendaFisioterapeutaEnum.SEMANAL) {
                if (entidade.getDiaSemana() != null) {
                    int diaSemanaAgendamento = (dataAgendamento.getDayOfWeek().getValue() % 7) + 1; // 1=Domingo ... 7=Sdo
                    if (diaSemanaAgendamento == entidade.getDiaSemana()) {
                        regraAplica = true;
                    }
                }
            } else {
                if (entidade.getDataAgenda() != null && entidade.getDataAgenda().equals(dataAgendamento)) {
                    regraAplica = true;
                }
            }

            if (!regraAplica) continue;

            int horaInicioAg = horaParaMinutos(agendamento.getHora_inicio().toString());
            int horaFimAg = horaParaMinutos(agendamento.getHora_fim().toString());

            boolean conflito = false;

            switch (entidade.getTipoRegra()) {
                case FECHAR -> {
                    conflito = (novaHoraInicioMin < horaFimAg) && (novaHoraFimMin > horaInicioAg);
                }
                case SEMANAL, SUBSTITUIR -> {
                    if (agendamento.getClinica().getId_clinica().equals(entidade.getClinica().getId_clinica())) {
                        conflito = horaInicioAg < novaHoraInicioMin || horaFimAg > novaHoraFimMin;
                    }
                }
                case ADICIONAR -> conflito = false;
            }

            if (conflito) {
                AgendamentoImpactado impacto = new AgendamentoImpactado();
                impacto.setIdAgendamento(agendamento.getId_agendamento());
                impacto.setData(dataAgendamento.toString());
                impacto.setHoraInicio(agendamento.getHora_inicio().toString());
                impacto.setHoraFim(agendamento.getHora_fim().toString());
                if (agendamento.getPaciente() != null) {
                    impacto.setNomePaciente(agendamento.getPaciente().getUsuario().getNome());
                } else {
                    impacto.setNomePaciente("Desconhecido");
                }
                alertas.add(impacto);
            }
        }
        return alertas;
    }
}
