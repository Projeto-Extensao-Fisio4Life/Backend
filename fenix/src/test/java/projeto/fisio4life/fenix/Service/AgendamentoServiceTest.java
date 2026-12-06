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
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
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
        clinica.setId_clinica(1);

        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId_fisioterapeuta(1);

        Paciente paciente = new Paciente();
        paciente.setId_paciente(1);
        paciente.setPermite_atendimento_grupo(false);

        contratoPadrao = new ServicoContratado();
        contratoPadrao.setId_servico_contratado(1);
        contratoPadrao.setPaciente(paciente);
        contratoPadrao.setStatus_servico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        contratoPadrao.setSessoes_contratadas(10);
        contratoPadrao.setSessoes_utilizadas(0);

        Mockito.lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(clinica));
        Mockito.lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(fisioterapeuta));
        Mockito.lenient().when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        Mockito.lenient().when(servicoContratadoService.buscarParaAtualizacao(Mockito.any())).thenReturn(contratoPadrao);

        Mockito.lenient().when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(Mockito.any()))
                .thenAnswer(inv -> {
                    Integer idFisio = inv.getArgument(0);
                    AgendaFisioterapeuta regra = new AgendaFisioterapeuta();
                    regra.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
                    // Segunda-feira (1=Domingo ... 7=Sábado)
                    regra.setDiaSemana(2);
                    regra.setHoraInicio(LocalTime.of(8, 0));
                    regra.setHoraFim(LocalTime.of(18, 0));
                    Clinica c = new Clinica();
                    c.setId_clinica(idFisio);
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
        clinica.setId_clinica(1);

        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId_fisioterapeuta(1);

        Paciente paciente = new Paciente();
        paciente.setId_paciente(1);
        paciente.setPermite_atendimento_grupo(false);

        Agendamento agendamento = new Agendamento();
        agendamento.setId_agendamento(1);
        agendamento.setClinica(clinica);
        agendamento.setFisioterapeuta(fisioterapeuta);
        agendamento.setPaciente(paciente);
        agendamento.setServico_contratado(contratoPadrao);
        agendamento.setData_agendamento(LocalDate.of(2026, 11, 23));
        agendamento.setHora_inicio(LocalTime.of(10, 0));
        agendamento.setHora_fim(LocalTime.of(11, 0));
        agendamento.setStatus_agendamento(RegraStatusEnum.ATIVO);

        return agendamento;
    }

    @Nested
    @DisplayName("Testes do método validar")
    class Validar {

        @Test
        @DisplayName("Deve exigir serviço contratado")
        void deveLancarExceptionQuandoServicoContratadoNulo() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setServico_contratado(null);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Serviço contratado é obrigatório.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar contrato de outro paciente")
        void deveLancarExceptionQuandoContratoDeOutroPaciente() {
            Agendamento agendamento = criarAgendamentoTeste();
            Paciente outro = new Paciente();
            outro.setId_paciente(99);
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
            contratoPadrao.setStatus_servico(StatusServicoContratadoEnum.CONCLUIDO);

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        }

        @Test
        @DisplayName("Deve validar contrato sem saldo")
        void deveLancarExceptionQuandoContratoSemSaldo() {
            Agendamento agendamento = criarAgendamentoTeste();
            contratoPadrao.setSessoes_utilizadas(10);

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
        @DisplayName("Deve validar hora_fim antes da hora_inicio")
        void deveLancarExceptionQuandoHoraFimAntesDaHoraInicio() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setHora_inicio(LocalTime.of(10, 0));
            agendamento.setHora_fim(LocalTime.of(9, 0));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("A hora final deve ser posterior à inicial.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar duração diferente de 60 minutos")
        void deveLancarExceptionQuandoDuracaoInvalida() {
            Agendamento agendamento = criarAgendamentoTeste();
            agendamento.setHora_fim(LocalTime.of(10, 30));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Duração do atendimento deve ser de 60 minutos.", exception.getReason());
        }

        @Test
        @DisplayName("Deve validar conflito de horário para o fisioterapeuta")
        void deveLancarExceptionQuandoTemConflitoDeHorario() {
            Agendamento agendamento = criarAgendamentoTeste();

            Agendamento existente = new Agendamento();
            existente.setId_agendamento(2);
            existente.setStatus_agendamento(RegraStatusEnum.ATIVO);
            existente.setData_agendamento(LocalDate.of(2026, 11, 23));
            existente.setHora_inicio(LocalTime.of(10, 0));
            existente.setHora_fim(LocalTime.of(11, 0));
            Clinica c = new Clinica();
            c.setId_clinica(1);
            existente.setClinica(c);
            Paciente p = new Paciente();
            p.setId_paciente(2);
            p.setPermite_atendimento_grupo(false);
            existente.setPaciente(p);

            Mockito.when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(Mockito.any(), Mockito.any()))
                    .thenReturn(List.of(existente));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.salvar(agendamento));

            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            Assertions.assertEquals("Horário indisponível para agendamento.", exception.getReason());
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

            Assertions.assertEquals(1, resultado.getId_agendamento());
            Assertions.assertEquals(agendamento.getClinica(), resultado.getClinica());
            Assertions.assertEquals(agendamento.getFisioterapeuta(), resultado.getFisioterapeuta());
            Assertions.assertEquals(agendamento.getPaciente(), resultado.getPaciente());
            Assertions.assertEquals(LocalDate.of(2026, 11, 23), resultado.getData_agendamento());
            Assertions.assertEquals(LocalTime.of(10, 0), resultado.getHora_inicio());
            Assertions.assertEquals(LocalTime.of(11, 0), resultado.getHora_fim());
            Assertions.assertEquals(RegraStatusEnum.ATIVO, resultado.getStatus_agendamento());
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

            Assertions.assertEquals(1, resultado.getId_agendamento());
            Assertions.assertEquals(LocalDate.of(2026, 11, 23), resultado.getData_agendamento());
            Assertions.assertEquals(RegraStatusEnum.ATIVO, resultado.getStatus_agendamento());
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
            novaClinica.setId_clinica(2);
            Fisioterapeuta novoFisio = new Fisioterapeuta();
            novoFisio.setId_fisioterapeuta(2);

            Agendamento entity = criarAgendamentoTeste();
            entity.setClinica(novaClinica);
            entity.setFisioterapeuta(novoFisio);
            entity.setData_agendamento(LocalDate.of(2026, 12, 10));
            entity.setHora_inicio(LocalTime.of(14, 0));
            entity.setHora_fim(LocalTime.of(15, 0));
            entity.setStatus_agendamento(RegraStatusEnum.INATIVO);
            entity.setObservacao("Observação atualizada");

            Mockito.when(agendamentoRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.when(clinicaRepository.findById(2)).thenReturn(Optional.of(novaClinica));
            Mockito.when(fisioterapeutaRepository.findById(2)).thenReturn(Optional.of(novoFisio));
            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.of(existente.getPaciente()));
            Mockito.when(agendamentoRepository.save(existente)).thenReturn(existente);

            // agenda para o fisioterapeuta 2 cobrindo quinta-feira 14:00-15:00
            AgendaFisioterapeuta regra = new AgendaFisioterapeuta();
            regra.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            regra.setDiaSemana(5); // quinta-feira
            regra.setHoraInicio(LocalTime.of(8, 0));
            regra.setHoraFim(LocalTime.of(18, 0));
            Clinica c2 = new Clinica();
            c2.setId_clinica(2);
            regra.setClinica(c2);
            Mockito.when(agendaFisioterapeutaRepository.findByFisioterapeutaId_fisioterapeuta(2)).thenReturn(List.of(regra));

            Agendamento resultado = agendamentoService.atualizar(id, entity);

            Assertions.assertNotNull(resultado);
            Assertions.assertAll(
                    () -> Assertions.assertEquals(2, resultado.getClinica().getId_clinica()),
                    () -> Assertions.assertEquals(2, resultado.getFisioterapeuta().getId_fisioterapeuta()),
                    () -> Assertions.assertEquals(LocalDate.of(2026, 12, 10), resultado.getData_agendamento()),
                    () -> Assertions.assertEquals(LocalTime.of(14, 0), resultado.getHora_inicio()),
                    () -> Assertions.assertEquals(LocalTime.of(15, 0), resultado.getHora_fim()),
                    () -> Assertions.assertEquals(RegraStatusEnum.INATIVO, resultado.getStatus_agendamento()),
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
            conflitante.setId_agendamento(2);
            conflitante.setStatus_agendamento(RegraStatusEnum.ATIVO);
            conflitante.setData_agendamento(novosDados.getData_agendamento());
            conflitante.setHora_inicio(LocalTime.of(10, 0));
            conflitante.setHora_fim(LocalTime.of(11, 0));
            Clinica c = new Clinica();
            c.setId_clinica(1);
            conflitante.setClinica(c);
            Paciente p = new Paciente();
            p.setId_paciente(2);
            p.setPermite_atendimento_grupo(false);
            conflitante.setPaciente(p);

            Mockito.when(agendamentoRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(Mockito.any(), Mockito.any()))
                    .thenReturn(List.of(conflitante));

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

            Assertions.assertEquals(RegraStatusEnum.INATIVO, existente.getStatus_agendamento());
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
            agendamento.setStatus_agendamento(RegraStatusEnum.INATIVO);
            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.of(agendamento));

            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> agendamentoService.cancelar(1));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("Agendamento já está cancelado.", exception.getReason());
        }
    }
}
