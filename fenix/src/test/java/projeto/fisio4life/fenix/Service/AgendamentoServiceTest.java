package projeto.fisio4life.fenix.Service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Dto.agendamentoDto.DisponibilidadeDiaDto;
import projeto.fisio4life.fenix.Dto.agendamentoDto.HorarioDisponivelDto;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.BloqueioAgenda;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Entity.Usuario;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;
import projeto.fisio4life.fenix.Repository.AgendaFisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.BloqueioAgendaRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.PacienteRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    private static final LocalDate SEGUNDA_FUTURA = LocalDate.of(2027, 1, 4);

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private BloqueioAgendaRepository bloqueioAgendaRepository;

    @Mock
    private ClinicaRepository clinicaRepository;

    @Mock
    private FisioterapeutaRepository fisioterapeutaRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private AgendaFisioterapeutaRepository agendaFisioterapeutaRepository;

    @Mock
    private EntityManager em;

    @Mock
    private ServicoContratadoService servicoContratadoService;

    @InjectMocks
    private AgendamentoService agendamentoService;

    private ServicoContratado contratoPadrao;
    private Clinica clinicaPadrao;
    private Fisioterapeuta fisioterapeutaPadrao;
    private Paciente pacientePadrao;

    @BeforeEach
    void setUp() {
        clinicaPadrao = new Clinica();
        clinicaPadrao.setId(1);
        clinicaPadrao.setCapacidadeSimultanea(1);

        fisioterapeutaPadrao = new Fisioterapeuta();
        fisioterapeutaPadrao.setId(1);
        fisioterapeutaPadrao.setLimitePacientesSimultaneos(1);
        Usuario usuario = new Usuario();
        usuario.setNome("Dra. Titular");
        fisioterapeutaPadrao.setUsuario(usuario);

        pacientePadrao = new Paciente();
        pacientePadrao.setId(1);
        pacientePadrao.setPermiteAtendimentoGrupo(false);

        contratoPadrao = new ServicoContratado();
        contratoPadrao.setId(1);
        contratoPadrao.setPaciente(pacientePadrao);
        contratoPadrao.setStatusServico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        contratoPadrao.setSessoesContratadas(10);
        contratoPadrao.setSessoesUtilizadas(0);

        Mockito.lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(clinicaPadrao));
        Mockito.lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(fisioterapeutaPadrao));
        Mockito.lenient().when(pacienteRepository.findById(1)).thenReturn(Optional.of(pacientePadrao));
        Mockito.lenient().when(servicoContratadoService.buscarParaAtualizacao(Mockito.any())).thenReturn(contratoPadrao);

        AgendaFisioterapeuta regraSegunda = regraSemanal(clinicaPadrao, fisioterapeutaPadrao, 2,
                LocalTime.of(8, 0), LocalTime.of(18, 0));
        Mockito.lenient().when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(Mockito.any()))
                .thenReturn(List.of(regraSegunda));
        Mockito.lenient().when(agendaFisioterapeutaRepository.findByFisioterapeutaIds(Mockito.any()))
                .thenReturn(List.of(regraSegunda));
        Mockito.lenient().when(agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(Mockito.any()))
                .thenReturn(List.of(fisioterapeutaPadrao));

        Mockito.lenient().when(bloqueioAgendaRepository.findByFisioterapeutaIdAndPeriodo(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(List.of());
        Mockito.lenient().when(bloqueioAgendaRepository.findConflitantesNoPeriodo(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(List.of());

        Mockito.lenient().when(agendamentoRepository.findByFisioterapeutaIdsAndDataBetween(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(List.of());
        Mockito.lenient().when(agendamentoRepository.findByClinicaIdAndDataBetween(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(List.of());
    }

    private AgendaFisioterapeuta regraSemanal(Clinica clinica,
                                              Fisioterapeuta fisioterapeuta,
                                              int diaSemana,
                                              LocalTime inicio,
                                              LocalTime fim) {
        AgendaFisioterapeuta regra = new AgendaFisioterapeuta();
        regra.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
        regra.setDiaSemana(diaSemana);
        regra.setHoraInicio(inicio);
        regra.setHoraFim(fim);
        regra.setClinica(clinica);
        regra.setFisioterapeuta(fisioterapeuta);
        return regra;
    }

    private Agendamento criarAgendamentoTeste() {
        Agendamento agendamento = new Agendamento();
        agendamento.setId(1);
        agendamento.setClinica(clinicaPadrao);
        agendamento.setFisioterapeuta(fisioterapeutaPadrao);
        agendamento.setPaciente(pacientePadrao);
        agendamento.setServicoContratado(contratoPadrao);
        agendamento.setDataAgendamento(SEGUNDA_FUTURA);
        agendamento.setHoraInicio(LocalTime.of(10, 0));
        agendamento.setHoraFim(LocalTime.of(11, 0));
        agendamento.setStatusAgendamento(RegraStatusEnum.ATIVO);
        return agendamento;
    }

    private Clinica clinica(Integer id) {
        Clinica clinica = new Clinica();
        clinica.setId(id);
        clinica.setCapacidadeSimultanea(1);
        return clinica;
    }

    @Nested
    @DisplayName("Testes do método validar")
    class Validar {

        @Test
        @DisplayName("Deve validar contrato de outro paciente")
        void deveLancarExceptionQuandoContratoDeOutroPaciente() {
            Agendamento agendamento = criarAgendamentoTeste();
            Paciente outro = new Paciente();
            outro.setId(99);
            contratoPadrao.setPaciente(outro);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("O serviço contratado não pertence ao paciente informado.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar contrato não em andamento")
        void deveLancarExceptionQuandoContratoNaoEmAndamento() {
            Agendamento agendamento = criarAgendamentoTeste();
            contratoPadrao.setStatusServico(StatusServicoContratadoEnum.CONCLUIDO);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        }

        @Test
        @DisplayName("Deve validar contrato sem saldo")
        void deveLancarExceptionQuandoContratoSemSaldo() {
            Agendamento agendamento = criarAgendamentoTeste();
            contratoPadrao.setSessoesUtilizadas(10);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        }

        @Test
        @DisplayName("Deve validar clinica não encontrada")
        void deveLancarExceptionQuandoClinicaNaoEncontrada() {
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Clínica não encontrada.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar fisioterapeuta não encontrado")
        void deveLancarExceptionQuandoFisioterapeutaNaoEncontrado() {
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Fisioterapeuta não encontrado.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar paciente não encontrado")
        void deveLancarExceptionQuandoPacienteNaoEncontrado() {
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Paciente não encontrado.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar horaFim antes da horaInicio")
        void deveLancarExceptionQuandoHoraFimAntesDaHoraInicio() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setHoraInicio(LocalTime.of(10, 0));
            agendamento.setHoraFim(LocalTime.of(9, 0));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("A hora final deve ser posterior à inicial.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar duração diferente de 60 minutos")
        void deveLancarExceptionQuandoDuracaoInvalida() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setHoraFim(LocalTime.of(10, 30));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Duração do atendimento deve ser de 60 minutos.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar início fora de :00 ou :30")
        void deveLancarExceptionQuandoMinutoInicialInvalido() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setHoraInicio(LocalTime.of(10, 15));
            agendamento.setHoraFim(LocalTime.of(11, 15));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Início do agendamento deve ser em :00 ou :30.", exception.getReason());
        }

        @Test
        @DisplayName("Deve rejeitar agendamento em horário passado")
        void deveLancarExceptionQuandoHorarioNoPassado() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setDataAgendamento(LocalDate.now().minusDays(1));
            agendamento.setHoraInicio(LocalTime.of(10, 0));
            agendamento.setHoraFim(LocalTime.of(11, 0));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Não é possível agendar para um horário que já passou.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar conflito de horário para o fisioterapeuta")
        void deveLancarExceptionQuandoTemConflitoDeHorario() {
            Agendamento agendamento = criarAgendamentoTeste();

            Agendamento existente = new Agendamento();
            existente.setId(2);
            existente.setStatusAgendamento(RegraStatusEnum.ATIVO);
            existente.setDataAgendamento(SEGUNDA_FUTURA);
            existente.setHoraInicio(LocalTime.of(10, 0));
            existente.setHoraFim(LocalTime.of(11, 0));
            existente.setClinica(clinicaPadrao);
            Paciente p = new Paciente();
            p.setId(2);
            p.setPermiteAtendimentoGrupo(false);
            existente.setPaciente(p);

            Mockito.doReturn(List.of(existente))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaIdsAndDataBetween(List.of(1), SEGUNDA_FUTURA, SEGUNDA_FUTURA);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            Assertions.assertEquals("Horário indisponível para agendamento.", exception.getReason());
        }

        @Test
        @DisplayName("Deve rejeitar horário quando houver bloqueio na agenda")
        void deveLancarExceptionQuandoHouverBloqueioAgenda() {
            Agendamento agendamento = criarAgendamentoTeste();

            BloqueioAgenda bloqueio = new BloqueioAgenda();
            bloqueio.setFisioterapeuta(fisioterapeutaPadrao);
            bloqueio.setDataInicio(SEGUNDA_FUTURA.atStartOfDay());
            bloqueio.setDataFim(SEGUNDA_FUTURA.atTime(23, 59, 59));

            Mockito.when(bloqueioAgendaRepository.findByFisioterapeutaIdAndPeriodo(Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(List.of(bloqueio));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        }

        @Test
        @DisplayName("Deve rejeitar agendamento em outra clínica com menos de 60 minutos de deslocamento")
        void deveLancarExceptionQuandoDeslocamentoInsuficienteEntreClinicas() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setHoraInicio(LocalTime.of(11, 30));
            agendamento.setHoraFim(LocalTime.of(12, 30));

            Agendamento anteriorEmOutraClinica = new Agendamento();
            anteriorEmOutraClinica.setId(2);
            anteriorEmOutraClinica.setStatusAgendamento(RegraStatusEnum.ATIVO);
            anteriorEmOutraClinica.setDataAgendamento(SEGUNDA_FUTURA);
            anteriorEmOutraClinica.setHoraInicio(LocalTime.of(10, 0));
            anteriorEmOutraClinica.setHoraFim(LocalTime.of(11, 0));
            anteriorEmOutraClinica.setClinica(clinica(2));
            Paciente p = new Paciente();
            p.setId(3);
            p.setPermiteAtendimentoGrupo(true);
            anteriorEmOutraClinica.setPaciente(p);

            Mockito.doReturn(List.of(anteriorEmOutraClinica))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaIdsAndDataBetween(List.of(1), SEGUNDA_FUTURA, SEGUNDA_FUTURA);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        }

        @Test
        @DisplayName("Deve permitir agendamento simultâneo quando paciente e capacidade permitirem")
        void devePermitirAtendimentoEmGrupoDentroDaCapacidade() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.getPaciente().setPermiteAtendimentoGrupo(true);
            agendamento.getFisioterapeuta().setLimitePacientesSimultaneos(2);
            agendamento.getClinica().setCapacidadeSimultanea(2);
            contratoPadrao.setPaciente(agendamento.getPaciente());

            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.of(agendamento.getClinica()));
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(agendamento.getFisioterapeuta()));
            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.of(agendamento.getPaciente()));

            Agendamento existenteEmGrupo = new Agendamento();
            existenteEmGrupo.setId(2);
            existenteEmGrupo.setStatusAgendamento(RegraStatusEnum.ATIVO);
            existenteEmGrupo.setDataAgendamento(SEGUNDA_FUTURA);
            existenteEmGrupo.setHoraInicio(LocalTime.of(10, 0));
            existenteEmGrupo.setHoraFim(LocalTime.of(11, 0));
            existenteEmGrupo.setClinica(agendamento.getClinica());

            Paciente outroEmGrupo = new Paciente();
            outroEmGrupo.setId(2);
            outroEmGrupo.setPermiteAtendimentoGrupo(true);
            existenteEmGrupo.setPaciente(outroEmGrupo);

            Mockito.doReturn(List.of(existenteEmGrupo))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaIdsAndDataBetween(List.of(1), SEGUNDA_FUTURA, SEGUNDA_FUTURA);
            Mockito.doReturn(List.of(existenteEmGrupo))
                    .when(agendamentoRepository)
                    .findByClinicaIdAndDataBetween(1, SEGUNDA_FUTURA, SEGUNDA_FUTURA);
            Mockito.when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);

            Agendamento salvo = agendamentoService.salvar(agendamento);
            Assertions.assertNotNull(salvo);
        }
    }

    @Nested
    @DisplayName("Testes do método salvar")
    class Salvar {

        @Test
        @DisplayName("Deve salvar o agendamento corretamente")
        void deveSalvarOAgendamentoCorretamente() {
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);

            Agendamento resultado = agendamentoService.salvar(agendamento);

            Assertions.assertEquals(1, resultado.getId());
            Assertions.assertEquals(SEGUNDA_FUTURA, resultado.getDataAgendamento());
            Assertions.assertEquals(LocalTime.of(10, 0), resultado.getHoraInicio());
            Assertions.assertEquals(LocalTime.of(11, 0), resultado.getHoraFim());
            Assertions.assertEquals(RegraStatusEnum.ATIVO, resultado.getStatusAgendamento());
        }
    }

    @Nested
    @DisplayName("Testes do método disponibilidade")
    class Disponibilidade {

        @Test
        @DisplayName("Deve retornar horários agrupados por dia para um fisioterapeuta")
        void deveRetornarHorariosAgrupadosPorDia() {
            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, 1, SEGUNDA_FUTURA, SEGUNDA_FUTURA, null);

            Assertions.assertEquals(1, dias.size());
            DisponibilidadeDiaDto dia = dias.get(0);
            Assertions.assertEquals(SEGUNDA_FUTURA, dia.getData());
            Assertions.assertEquals(LocalTime.of(8, 0), dia.getHorarios().get(0).getHoraInicio());
            Assertions.assertEquals(LocalTime.of(17, 0),
                    dia.getHorarios().get(dia.getHorarios().size() - 1).getHoraInicio());
            Assertions.assertEquals(1, dia.getHorarios().get(0).getProfissionais().size());
            Assertions.assertEquals(1, dia.getHorarios().get(0).getProfissionais().get(0).getIdFisioterapeuta());
        }

        @Test
        @DisplayName("Deve listar todos os fisioterapeutas habilitados quando idFisioterapeuta é omitido")
        void deveListarProfissionaisDisponiveisQuandoSemFisioterapeuta() {
            Fisioterapeuta segundo = new Fisioterapeuta();
            segundo.setId(2);
            segundo.setLimitePacientesSimultaneos(1);
            Usuario u = new Usuario();
            u.setNome("Dr. Segundo");
            segundo.setUsuario(u);

            Mockito.when(agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(1))
                    .thenReturn(List.of(fisioterapeutaPadrao, segundo));
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaIds(Mockito.any()))
                    .thenReturn(List.of(
                            regraSemanal(clinicaPadrao, fisioterapeutaPadrao, 2, LocalTime.of(8, 0), LocalTime.of(10, 0)),
                            regraSemanal(clinicaPadrao, segundo, 2, LocalTime.of(8, 0), LocalTime.of(10, 0))));

            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, null, SEGUNDA_FUTURA, SEGUNDA_FUTURA, null);

            Assertions.assertEquals(1, dias.size());
            Assertions.assertEquals(3, dias.get(0).getHorarios().size());
            dias.get(0).getHorarios().forEach(h ->
                    Assertions.assertEquals(2, h.getProfissionais().size()));
        }

        @Test
        @DisplayName("Horário só aparece se houver ao menos um profissional disponível")
        void deveOcultarHorarioSemProfissional() {
            Fisioterapeuta semGrade = new Fisioterapeuta();
            semGrade.setId(2);
            semGrade.setLimitePacientesSimultaneos(1);
            Usuario u = new Usuario();
            u.setNome("Dr. Sem Grade");
            semGrade.setUsuario(u);

            Mockito.when(agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(1))
                    .thenReturn(List.of(fisioterapeutaPadrao, semGrade));
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaIds(Mockito.any()))
                    .thenReturn(List.of(
                            regraSemanal(clinicaPadrao, fisioterapeutaPadrao, 2, LocalTime.of(8, 0), LocalTime.of(10, 0))));

            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, null, SEGUNDA_FUTURA, SEGUNDA_FUTURA, null);

            Assertions.assertEquals(1, dias.size());
            dias.get(0).getHorarios().forEach(h ->
                    Assertions.assertEquals(1, h.getProfissionais().size()));
        }

        @Test
        @DisplayName("Deve ocultar horários bloqueados")
        void deveOcultarHorariosBloqueados() {
            BloqueioAgenda bloqueio = new BloqueioAgenda();
            bloqueio.setFisioterapeuta(fisioterapeutaPadrao);
            bloqueio.setDataInicio(SEGUNDA_FUTURA.atTime(9, 0));
            bloqueio.setDataFim(SEGUNDA_FUTURA.atTime(10, 30));

            Mockito.when(bloqueioAgendaRepository.findConflitantesNoPeriodo(Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(List.of(bloqueio));

            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, 1, SEGUNDA_FUTURA, SEGUNDA_FUTURA, null);

            Assertions.assertEquals(1, dias.size());
            List<LocalTime> horarios = dias.get(0).getHorarios().stream()
                    .map(h -> h.getHoraInicio()).toList();
            Assertions.assertFalse(horarios.contains(LocalTime.of(9, 0)));
            Assertions.assertFalse(horarios.contains(LocalTime.of(9, 30)));
            Assertions.assertTrue(horarios.contains(LocalTime.of(10, 30)));
        }

        @Test
        @DisplayName("Nunca deve gerar slot que cruze a meia-noite")
        void naoDeveGerarSlotQueCruzeMeiaNoite() {
            AgendaFisioterapeuta regraNoturna = regraSemanal(clinicaPadrao, fisioterapeutaPadrao, 2,
                    LocalTime.of(23, 30), LocalTime.of(23, 59));
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaIds(Mockito.any()))
                    .thenReturn(List.of(regraNoturna));

            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, 1, SEGUNDA_FUTURA, SEGUNDA_FUTURA, null);

            Assertions.assertTrue(dias.isEmpty());
        }

        @Test
        @DisplayName("Deve parar de gerar slots quando a sessão não couber antes da meia-noite")
        void devePararDeGerarSlotsNaMeiaNoite() {
            AgendaFisioterapeuta regraNoturna = regraSemanal(clinicaPadrao, fisioterapeutaPadrao, 2,
                    LocalTime.of(22, 0), LocalTime.of(23, 59));
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaIds(Mockito.any()))
                    .thenReturn(List.of(regraNoturna));

            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, 1, SEGUNDA_FUTURA, SEGUNDA_FUTURA, null);

            Assertions.assertEquals(1, dias.size());
            List<LocalTime> horarios = dias.get(0).getHorarios().stream()
                    .map(HorarioDisponivelDto::getHoraInicio)
                    .toList();
            Assertions.assertEquals(
                    List.of(LocalTime.of(22, 0), LocalTime.of(22, 30)),
                    horarios);
        }

        @Test
        @DisplayName("Deve retornar vazio quando todos os horários já passaram")
        void deveRetornarVazioQuandoHorariosPassados() {
            LocalDate ontem = LocalDate.now().minusDays(1);

            List<DisponibilidadeDiaDto> dias = agendamentoService.disponibilidade(
                    1, 1, ontem, ontem, null);

            Assertions.assertTrue(dias.isEmpty());
        }

        @Test
        @DisplayName("Deve rejeitar período maior que 42 dias")
        void deveRejeitarPeriodoMaiorQue42Dias() {
            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.disponibilidade(
                            1, 1, SEGUNDA_FUTURA, SEGUNDA_FUTURA.plusDays(43), null));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Testes do método buscarPorId")
    class BuscarPorId {

        @Test
        @DisplayName("Deve buscar agendamento por id")
        void deveBuscarAgendamentoPorId() {
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.of(agendamento));

            Agendamento resultado = agendamentoService.buscarPorId(1);

            Assertions.assertEquals(1, resultado.getId());
            Assertions.assertEquals(SEGUNDA_FUTURA, resultado.getDataAgendamento());
            Assertions.assertEquals(RegraStatusEnum.ATIVO, resultado.getStatusAgendamento());
        }

        @Test
        @DisplayName("Deve validar agendamento inexistente")
        void deveLancarExceptionQuandoAgendamentoNaoEncontrado() {
            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.buscarPorId(1));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Agendamento não encontrado.", exception.getReason());
        }
    }

    @Nested
    @DisplayName("Testes do método listarTodos")
    class ListarTodos {

        @Test
        @DisplayName("Deve listar todos os agendamentos")
        void deveListarTodosOsAgendamentos() {
            Mockito.when(agendamentoRepository.findAll()).thenReturn(List.of(criarAgendamentoTeste()));

            List<Agendamento> resultado = agendamentoService.listarTodos();

            Assertions.assertNotNull(resultado);
            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia")
        void deveRetornarListaVazia() {
            Mockito.when(agendamentoRepository.findAll()).thenReturn(List.of());

            List<Agendamento> resultado = agendamentoService.listarTodos();

            Assertions.assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve aplicar filtros de clínica, fisioterapeuta, paciente e período")
        void deveAplicarFiltrosNaListagem() {
            LocalDate inicio = LocalDate.of(2027, 1, 4);
            LocalDate fim = LocalDate.of(2027, 1, 10);
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(agendamentoRepository.buscarComFiltros(1, 1, 1, inicio, fim))
                    .thenReturn(List.of(agendamento));

            List<Agendamento> resultado = agendamentoService.listarTodos(1, 1, 1, inicio, fim);

            Assertions.assertEquals(1, resultado.size());
            Mockito.verify(agendamentoRepository).buscarComFiltros(1, 1, 1, inicio, fim);
        }

        @Test
        @DisplayName("Deve rejeitar período com data final anterior à inicial")
        void deveRejeitarPeriodoInvertido() {
            LocalDate inicio = LocalDate.of(2027, 1, 10);
            LocalDate fim = LocalDate.of(2027, 1, 4);

            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> agendamentoService.listarTodos(null, null, null, inicio, fim));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Testes do método atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar todos os campos permitidos do agendamento com sucesso")
        void deveAtualizarAgendamentoComSucesso() {
            Integer id = 1;
            LocalDate novaData = LocalDate.of(2027, 1, 7); // quinta-feira
            Agendamento existente = criarAgendamentoTeste();

            Clinica novaClinica = clinica(2);
            Fisioterapeuta novoFisio = new Fisioterapeuta();
            novoFisio.setId(2);
            novoFisio.setLimitePacientesSimultaneos(1);

            Agendamento entity = criarAgendamentoTeste();
            entity.setClinica(novaClinica);
            entity.setFisioterapeuta(novoFisio);
            entity.setDataAgendamento(novaData);
            entity.setHoraInicio(LocalTime.of(14, 0));
            entity.setHoraFim(LocalTime.of(15, 0));
            entity.setStatusAgendamento(RegraStatusEnum.INATIVO);
            entity.setObservacao("Observação atualizada");

            Mockito.when(agendamentoRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.when(clinicaRepository.findById(2)).thenReturn(Optional.of(novaClinica));
            Mockito.when(fisioterapeutaRepository.findById(2)).thenReturn(Optional.of(novoFisio));
            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.of(existente.getPaciente()));
            Mockito.when(agendamentoRepository.save(existente)).thenReturn(existente);

            AgendaFisioterapeuta regra = regraSemanal(novaClinica, novoFisio, 5,
                    LocalTime.of(8, 0), LocalTime.of(18, 0));
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(2))
                    .thenReturn(List.of(regra));

            Agendamento resultado = agendamentoService.atualizar(id, entity);

            Assertions.assertNotNull(resultado);
            Assertions.assertAll(
                    () -> Assertions.assertEquals(2, resultado.getClinica().getId()),
                    () -> Assertions.assertEquals(2, resultado.getFisioterapeuta().getId()),
                    () -> Assertions.assertEquals(novaData, resultado.getDataAgendamento()),
                    () -> Assertions.assertEquals(LocalTime.of(14, 0), resultado.getHoraInicio()),
                    () -> Assertions.assertEquals(LocalTime.of(15, 0), resultado.getHoraFim()),
                    () -> Assertions.assertEquals(RegraStatusEnum.INATIVO, resultado.getStatusAgendamento()),
                    () -> Assertions.assertEquals("Observação atualizada", resultado.getObservacao())
            );
        }

        @Test
        @DisplayName("Deve permitir editar agendamento passado sem alterar o horário")
        void devePermitirEditarAgendamentoPassadoSemMudarHorario() {
            Agendamento existente = criarAgendamentoTeste();
            existente.setDataAgendamento(LocalDate.of(2026, 11, 23));

            Agendamento entity = criarAgendamentoTeste();
            entity.setDataAgendamento(LocalDate.of(2026, 11, 23));
            entity.setObservacao("Ajuste de observação");

            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(agendamentoRepository.save(existente)).thenReturn(existente);

            Agendamento resultado = agendamentoService.atualizar(1, entity);

            Assertions.assertEquals("Ajuste de observação", resultado.getObservacao());
        }

        @Test
        @DisplayName("Deve rejeitar reagendamento para horário passado")
        void deveRejeitarReagendamentoParaHorarioPassado() {
            Agendamento existente = criarAgendamentoTeste();

            Agendamento entity = criarAgendamentoTeste();
            entity.setDataAgendamento(LocalDate.of(2026, 11, 23));

            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.of(existente));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.atualizar(1, entity));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Não é possível agendar para um horário que já passou.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar agendamento inexistente")
        void deveLancarExceptionQuandoAgendamentoNaoEncontrado() {
            Mockito.when(agendamentoRepository.findById(99)).thenReturn(Optional.empty());

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.atualizar(99, criarAgendamentoTeste()));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Agendamento não encontrado.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar quando houver conflito de horário")
        void deveLancarExceptionQuandoHouverConflitoAoAtualizar() {
            Integer id = 1;
            LocalDate dataPassada = LocalDate.of(2026, 11, 23);
            Agendamento existente = criarAgendamentoTeste();
            existente.setDataAgendamento(dataPassada);

            Agendamento novosDados = criarAgendamentoTeste();
            novosDados.setDataAgendamento(dataPassada);

            Agendamento conflitante = new Agendamento();
            conflitante.setId(2);
            conflitante.setStatusAgendamento(RegraStatusEnum.ATIVO);
            conflitante.setDataAgendamento(dataPassada);
            conflitante.setHoraInicio(LocalTime.of(10, 0));
            conflitante.setHoraFim(LocalTime.of(11, 0));
            conflitante.setClinica(clinicaPadrao);
            Paciente p = new Paciente();
            p.setId(2);
            p.setPermiteAtendimentoGrupo(false);
            conflitante.setPaciente(p);

            Mockito.when(agendamentoRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.doReturn(List.of(conflitante))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaIdsAndDataBetween(List.of(1), dataPassada, dataPassada);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.atualizar(id, novosDados));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            Assertions.assertEquals("Horário indisponível para agendamento.", exception.getReason());
        }
    }

    @Nested
    @DisplayName("Testes do método cancelar")
    class Cancelar {

        @Test
        @DisplayName("Deve cancelar agendamento alterando status para INATIVO")
        void deveCancelarAgendamentoComSucesso() {
            Agendamento existente = criarAgendamentoTeste();
            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.of(existente));

            agendamentoService.cancelar(1);

            Assertions.assertEquals(RegraStatusEnum.INATIVO, existente.getStatusAgendamento());
            Mockito.verify(agendamentoRepository, Mockito.times(1)).save(existente);
        }

        @Test
        @DisplayName("Deve validar agendamento inexistente ao tentar cancelar")
        void deveLancarExceptionQuandoCancelarIdInexistente() {
            Mockito.when(agendamentoRepository.findById(99)).thenReturn(Optional.empty());

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.cancelar(99));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        }

        @Test
        @DisplayName("Deve validar agendamento já cancelado")
        void deveLancarExceptionQuandoAgendamentoJaCancelado() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setStatusAgendamento(RegraStatusEnum.INATIVO);
            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.of(agendamento));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.cancelar(1));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Agendamento já está cancelado.", exception.getReason());
        }
    }
}
