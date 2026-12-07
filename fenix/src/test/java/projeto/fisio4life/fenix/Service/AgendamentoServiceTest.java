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
import projeto.fisio4life.fenix.Dto.agendamentoDto.DisponibilidadeSlotDto;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Entity.Usuario;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;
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

    @BeforeEach
    void setUp() {
        Clinica clinica = new Clinica();
        clinica.setId(1);
        clinica.setCapacidadeSimultanea(1);

        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId(1);
        fisioterapeuta.setLimitePacientesSimultaneos(1);

        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setPermiteAtendimentoGrupo(false);

        contratoPadrao = new ServicoContratado();
        contratoPadrao.setId(1);
        contratoPadrao.setPaciente(paciente);
        contratoPadrao.setStatusServico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        contratoPadrao.setSessoesContratadas(10);
        contratoPadrao.setSessoesUtilizadas(0);

        Mockito.lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(clinica));
        Mockito.lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(fisioterapeuta));
        Mockito.lenient().when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        Mockito.lenient().when(servicoContratadoService.buscarParaAtualizacao(Mockito.any())).thenReturn(contratoPadrao);

        Mockito.lenient().when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(Mockito.any()))
                .thenAnswer(inv -> {
                    Integer idFisio = inv.getArgument(0);
                    AgendaFisioterapeuta regra = new AgendaFisioterapeuta();
                    regra.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
                    // 2026-11-23 é segunda-feira -> diaSemana = 2 (1=Domingo ... 7=Sábado)
                    regra.setDiaSemana(2);
                    regra.setHoraInicio(LocalTime.of(8, 0));
                    regra.setHoraFim(LocalTime.of(18, 0));
                    Clinica c = new Clinica();
                    c.setId(idFisio);
                    c.setCapacidadeSimultanea(1);
                    regra.setClinica(c);
                    return List.of(regra);
                });

        Mockito.lenient().when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(Mockito.any(), Mockito.any()))
                .thenReturn(List.of());

        Mockito.lenient().when(bloqueioAgendaRepository.existeConflito(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(false);
    }

    public Agendamento criarAgendamentoTeste() {
        Clinica clinica = new Clinica();
        clinica.setId(1);
        clinica.setCapacidadeSimultanea(1);

        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId(1);
        fisioterapeuta.setLimitePacientesSimultaneos(1);

        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setPermiteAtendimentoGrupo(false);

        Agendamento agendamento = new Agendamento();
        agendamento.setId(1);
        agendamento.setClinica(clinica);
        agendamento.setFisioterapeuta(fisioterapeuta);
        agendamento.setPaciente(paciente);
        agendamento.setServicoContratado(contratoPadrao);
        agendamento.setDataAgendamento(LocalDate.of(2026, 11, 23));
        agendamento.setHoraInicio(LocalTime.of(10, 0));
        agendamento.setHoraFim(LocalTime.of(11, 0));
        agendamento.setStatusAgendamento(RegraStatusEnum.ATIVO);

        return agendamento;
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
        @DisplayName("Deve validar conflito de horário para o fisioterapeuta")
        void deveLancarExceptionQuandoTemConflitoDeHorario() {
            Agendamento agendamento = criarAgendamentoTeste();

            Agendamento existente = new Agendamento();
            existente.setId(2);
            existente.setStatusAgendamento(RegraStatusEnum.ATIVO);
            existente.setDataAgendamento(LocalDate.of(2026, 11, 23));
            existente.setHoraInicio(LocalTime.of(10, 0));
            existente.setHoraFim(LocalTime.of(11, 0));
            Clinica c = new Clinica();
            c.setId(1);
            existente.setClinica(c);
            Paciente p = new Paciente();
            p.setId(2);
            p.setPermiteAtendimentoGrupo(false);
            existente.setPaciente(p);

            Mockito.doReturn(List.of(existente))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(1, LocalDate.of(2026, 11, 23));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            Assertions.assertEquals("Horário indisponível para agendamento.", exception.getReason());
        }

        @Test
        @DisplayName("Deve rejeitar horário quando houver bloqueio na agenda")
        void deveLancarExceptionQuandoHouverBloqueioAgenda() {
            Agendamento agendamento = criarAgendamentoTeste();
            Mockito.when(bloqueioAgendaRepository.existeConflito(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenReturn(true);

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
            anteriorEmOutraClinica.setDataAgendamento(LocalDate.of(2026, 11, 23));
            anteriorEmOutraClinica.setHoraInicio(LocalTime.of(10, 0));
            anteriorEmOutraClinica.setHoraFim(LocalTime.of(11, 0));
            Clinica outraClinica = new Clinica();
            outraClinica.setId(2);
            anteriorEmOutraClinica.setClinica(outraClinica);

            Mockito.doReturn(List.of(anteriorEmOutraClinica))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(1, LocalDate.of(2026, 11, 23));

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
            existenteEmGrupo.setDataAgendamento(LocalDate.of(2026, 11, 23));
            existenteEmGrupo.setHoraInicio(LocalTime.of(10, 0));
            existenteEmGrupo.setHoraFim(LocalTime.of(11, 0));
            existenteEmGrupo.setClinica(agendamento.getClinica());

            Paciente outroEmGrupo = new Paciente();
            outroEmGrupo.setId(2);
            outroEmGrupo.setPermiteAtendimentoGrupo(true);
            existenteEmGrupo.setPaciente(outroEmGrupo);

            Mockito.doReturn(List.of(existenteEmGrupo))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(1, LocalDate.of(2026, 11, 23));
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
            Assertions.assertEquals(agendamento.getClinica(), resultado.getClinica());
            Assertions.assertEquals(agendamento.getFisioterapeuta(), resultado.getFisioterapeuta());
            Assertions.assertEquals(agendamento.getPaciente(), resultado.getPaciente());
            Assertions.assertEquals(LocalDate.of(2026, 11, 23), resultado.getDataAgendamento());
            Assertions.assertEquals(LocalTime.of(10, 0), resultado.getHoraInicio());
            Assertions.assertEquals(LocalTime.of(11, 0), resultado.getHoraFim());
            Assertions.assertEquals(RegraStatusEnum.ATIVO, resultado.getStatusAgendamento());
        }
    }

    @Nested
    @DisplayName("Testes do método disponibilidade")
    class Disponibilidade {

        @Test
        @DisplayName("Deve listar slots disponíveis e indicar substitutos quando em férias")
        void deveListarSlotsComSubstitutosQuandoEmFerias() {
            LocalDate data = LocalDate.of(2026, 11, 23);

            AgendaFisioterapeuta substituicao = new AgendaFisioterapeuta();
            substituicao.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            substituicao.setDataAgenda(data);
            substituicao.setHoraInicio(LocalTime.of(9, 0));
            substituicao.setHoraFim(LocalTime.of(10, 30));
            Clinica clinica1 = new Clinica();
            clinica1.setId(1);
            clinica1.setCapacidadeSimultanea(1);
            substituicao.setClinica(clinica1);

            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(1))
                    .thenReturn(List.of(substituicao));
            Mockito.when(bloqueioAgendaRepository.existeConflitoPorTipo(
                            Mockito.eq(1), Mockito.any(), Mockito.any(), Mockito.eq(TipoBloqueioEnum.FERIAS)))
                    .thenReturn(true);

            Fisioterapeuta substituto = new Fisioterapeuta();
            substituto.setId(2);
            Usuario usuarioSub = new Usuario();
            usuarioSub.setNome("Dra. Substituta");
            substituto.setUsuario(usuarioSub);

            Mockito.when(agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(1))
                    .thenReturn(List.of(substituto));
            Mockito.when(bloqueioAgendaRepository.existeConflitoPorTipo(
                            Mockito.eq(2), Mockito.any(), Mockito.any(), Mockito.eq(TipoBloqueioEnum.FERIAS)))
                    .thenReturn(false);

            List<DisponibilidadeSlotDto> slots = agendamentoService.disponibilidade(1, 1, data, data, null);

            Assertions.assertEquals(2, slots.size());
            Assertions.assertTrue(Boolean.TRUE.equals(slots.get(0).getEmFerias()));
            Assertions.assertEquals(1, slots.get(0).getSubstitutos().size());
            Assertions.assertEquals(2, slots.get(0).getSubstitutos().get(0).getIdFisioterapeuta());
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
            Assertions.assertEquals(LocalDate.of(2026, 11, 23), resultado.getDataAgendamento());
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
    }

    @Nested
    @DisplayName("Testes do método atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar todos os campos permitidos do agendamento com sucesso")
        void deveAtualizarAgendamentoComSucesso() {
            Integer id = 1;
            Agendamento existente = criarAgendamentoTeste();

            Clinica novaClinica = new Clinica();
            novaClinica.setId(2);
            novaClinica.setCapacidadeSimultanea(1);

            Fisioterapeuta novoFisio = new Fisioterapeuta();
            novoFisio.setId(2);
            novoFisio.setLimitePacientesSimultaneos(1);

            Agendamento entity = criarAgendamentoTeste();
            entity.setClinica(novaClinica);
            entity.setFisioterapeuta(novoFisio);
            entity.setDataAgendamento(LocalDate.of(2026, 12, 10));
            entity.setHoraInicio(LocalTime.of(14, 0));
            entity.setHoraFim(LocalTime.of(15, 0));
            entity.setStatusAgendamento(RegraStatusEnum.INATIVO);
            entity.setObservacao("Observação atualizada");

            Mockito.when(agendamentoRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.when(clinicaRepository.findById(2)).thenReturn(Optional.of(novaClinica));
            Mockito.when(fisioterapeutaRepository.findById(2)).thenReturn(Optional.of(novoFisio));
            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.of(existente.getPaciente()));
            Mockito.when(agendamentoRepository.save(existente)).thenReturn(existente);

            AgendaFisioterapeuta regra = new AgendaFisioterapeuta();
            regra.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            regra.setDiaSemana(5);
            regra.setHoraInicio(LocalTime.of(8, 0));
            regra.setHoraFim(LocalTime.of(18, 0));
            regra.setClinica(novaClinica);
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(2)).thenReturn(List.of(regra));

            Agendamento resultado = agendamentoService.atualizar(id, entity);

            Assertions.assertNotNull(resultado);
            Assertions.assertAll(
                    () -> Assertions.assertEquals(2, resultado.getClinica().getId()),
                    () -> Assertions.assertEquals(2, resultado.getFisioterapeuta().getId()),
                    () -> Assertions.assertEquals(LocalDate.of(2026, 12, 10), resultado.getDataAgendamento()),
                    () -> Assertions.assertEquals(LocalTime.of(14, 0), resultado.getHoraInicio()),
                    () -> Assertions.assertEquals(LocalTime.of(15, 0), resultado.getHoraFim()),
                    () -> Assertions.assertEquals(RegraStatusEnum.INATIVO, resultado.getStatusAgendamento()),
                    () -> Assertions.assertEquals("Observação atualizada", resultado.getObservacao())
            );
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
            Agendamento existente = criarAgendamentoTeste();
            Agendamento novosDados = criarAgendamentoTeste();

            Agendamento conflitante = new Agendamento();
            conflitante.setId(2);
            conflitante.setStatusAgendamento(RegraStatusEnum.ATIVO);
            conflitante.setDataAgendamento(novosDados.getDataAgendamento());
            conflitante.setHoraInicio(LocalTime.of(10, 0));
            conflitante.setHoraFim(LocalTime.of(11, 0));
            Clinica c = new Clinica();
            c.setId(1);
            conflitante.setClinica(c);
            Paciente p = new Paciente();
            p.setId(2);
            p.setPermiteAtendimentoGrupo(false);
            conflitante.setPaciente(p);

            Mockito.when(agendamentoRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.doReturn(List.of(conflitante))
                    .when(agendamentoRepository)
                    .findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(1, novosDados.getDataAgendamento());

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