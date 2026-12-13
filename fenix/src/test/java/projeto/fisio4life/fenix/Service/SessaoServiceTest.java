package projeto.fisio4life.fenix.Service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Servico;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Entity.Sessao;
import projeto.fisio4life.fenix.Enum.RegraStatusEnum;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Enum.StatusSessaoEnum;
import projeto.fisio4life.fenix.Enum.TipoSessaoEnum;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.ServicoContratadoRepository;
import projeto.fisio4life.fenix.Repository.ServicoRepository;
import projeto.fisio4life.fenix.Repository.SessaoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class SessaoServiceTest {

    @Mock
    private SessaoRepository sessaoRepository;

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private ServicoContratadoRepository servicoContratadoRepository;

    @InjectMocks
    private SessaoService sessaoService;

    private Agendamento agendamentoPadrao;
    private Servico servicoPadrao;
    private ServicoContratado contratoPadrao;

    @BeforeEach
    void setUp() {
        Paciente paciente = new Paciente();
        paciente.setId(10);

        servicoPadrao = new Servico();
        servicoPadrao.setId(1);
        servicoPadrao.setStatusServico(RegraStatusEnum.ATIVO);
        servicoPadrao.setQuantidadeSessoes(10);

        contratoPadrao = new ServicoContratado();
        contratoPadrao.setId(1);
        contratoPadrao.setPaciente(paciente);
        contratoPadrao.setServico(servicoPadrao);
        contratoPadrao.setStatusServico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        contratoPadrao.setSessoesContratadas(10);
        contratoPadrao.setSessoesUtilizadas(0);

        agendamentoPadrao = new Agendamento();
        agendamentoPadrao.setId(1);
        agendamentoPadrao.setPaciente(paciente);
        agendamentoPadrao.setServicoContratado(contratoPadrao);
        agendamentoPadrao.setStatusAgendamento(RegraStatusEnum.ATIVO);
        agendamentoPadrao.setDataAgendamento(LocalDate.of(2026, 11, 25));
        agendamentoPadrao.setHoraInicio(LocalTime.of(14, 0));
        agendamentoPadrao.setHoraFim(LocalTime.of(15, 0));

        Mockito.lenient().when(agendamentoRepository.findById(1)).thenReturn(Optional.of(agendamentoPadrao));
        Mockito.lenient().when(servicoContratadoRepository.findByIdForUpdate(1)).thenReturn(Optional.of(contratoPadrao));
        Mockito.lenient().when(sessaoRepository.existeSessaoDoAgendamento(Mockito.eq(1), Mockito.any())).thenReturn(false);
    }

    private Sessao criarSessaoTeste() {
        Sessao sessao = new Sessao();
        sessao.setId(1);
        sessao.setAgendamento(agendamentoPadrao);
        sessao.setServicoContratado(contratoPadrao);
        sessao.setDataSessao(LocalDateTime.of(2026, 11, 25, 14, 0));
        sessao.setDescricao("Fisioterapia motora");
        sessao.setTipoSessao(TipoSessaoEnum.TRATAMENTO);
        sessao.setStatusSessao(StatusSessaoEnum.REALIZADA);
        sessao.setGeraCobranca(true);
        return sessao;
    }

    @Nested
    @DisplayName("Testes do método salvar e regras de negócio")
    class Salvar {

        @Test
        @DisplayName("Deve salvar sessão com sucesso e consumir uma sessão do contrato")
        void deveSalvarSessaoComSucesso() {
            Sessao sessao = criarSessaoTeste();
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            Sessao resultado = sessaoService.salvar(sessao);

            Assertions.assertNotNull(resultado);
            Assertions.assertEquals(StatusSessaoEnum.REALIZADA, resultado.getStatusSessao());
            Assertions.assertTrue(resultado.getGeraCobranca());
            Assertions.assertEquals(1, contratoPadrao.getSessoesUtilizadas());
            Assertions.assertEquals(StatusServicoContratadoEnum.EM_ANDAMENTO, contratoPadrao.getStatusServico());
            Mockito.verify(servicoContratadoRepository, Mockito.times(1)).save(contratoPadrao);
            Mockito.verify(sessaoRepository, Mockito.times(1)).save(sessao);
        }

        @Test
        @DisplayName("Deve alterar status do contrato para CONCLUIDO quando sessões utilizadas atingirem sessões contratadas")
        void deveConcluirContratoQuandoAtingirSessoesContratadas() {
            contratoPadrao.setSessoesContratadas(10);
            contratoPadrao.setSessoesUtilizadas(9);
            Sessao sessao = criarSessaoTeste();
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            sessaoService.salvar(sessao);

            Assertions.assertEquals(10, contratoPadrao.getSessoesUtilizadas());
            Assertions.assertEquals(StatusServicoContratadoEnum.CONCLUIDO, contratoPadrao.getStatusServico());
            Mockito.verify(servicoContratadoRepository, Mockito.times(1)).save(contratoPadrao);
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando agendamento não existir")
        void deveLancarNotFoundQuandoAgendamentoNaoExistir() {
            Sessao sessao = criarSessaoTeste();
            Mockito.when(agendamentoRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            Assertions.assertEquals("Agendamento não encontrado.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando serviço contratado não existir")
        void deveLancarNotFoundQuandoServicoContratadoNaoExistir() {
            Sessao sessao = criarSessaoTeste();
            Mockito.when(servicoContratadoRepository.findByIdForUpdate(1)).thenReturn(Optional.empty());

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            Assertions.assertEquals("Serviço Contratado não encontrado.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar BAD_REQUEST ao registrar sessão realizada para agendamento cancelado")
        void deveLancarBadRequestQuandoAgendamentoCancelado() {
            Sessao sessao = criarSessaoTeste();
            agendamentoPadrao.setStatusAgendamento(RegraStatusEnum.INATIVO);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            Assertions.assertEquals("Não é possível registrar sessão realizada para agendamento cancelado.", ex.getReason());
        }

        @Test
        @DisplayName("Deve permitir registrar falta em agendamento cancelado (cancelamento tardio)")
        void devePermitirFaltaEmAgendamentoCancelado() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.FALTA);
            sessao.setTipoSessao(null);
            sessao.setDescricao(null);
            sessao.setGeraCobranca(null);
            agendamentoPadrao.setStatusAgendamento(RegraStatusEnum.INATIVO);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            Sessao resultado = sessaoService.salvar(sessao);

            Assertions.assertEquals(StatusSessaoEnum.FALTA, resultado.getStatusSessao());
            Assertions.assertEquals(TipoSessaoEnum.TRATAMENTO, resultado.getTipoSessao());
            Assertions.assertEquals("Paciente não compareceu", resultado.getDescricao());
            Assertions.assertTrue(resultado.getGeraCobranca());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando contrato não estiver em andamento")
        void deveLancarConflictQuandoContratoNaoEmAndamento() {
            Sessao sessao = criarSessaoTeste();
            contratoPadrao.setStatusServico(StatusServicoContratadoEnum.CONCLUIDO);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("O serviço contratado não está em andamento.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando serviço não estiver ativo")
        void deveLancarConflictQuandoServicoInativo() {
            Sessao sessao = criarSessaoTeste();
            servicoPadrao.setStatusServico(RegraStatusEnum.INATIVO);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("O serviço não está ativo.", ex.getReason());
        }

        @Test
        @DisplayName("Deve derivar data da sessão a partir do agendamento")
        void deveDerivarDataSessaoDoAgendamento() {
            Sessao sessao = criarSessaoTeste();
            sessao.setDataSessao(LocalDateTime.of(2030, 1, 1, 8, 0));
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            Sessao resultado = sessaoService.salvar(sessao);

            Assertions.assertEquals(
                    LocalDateTime.of(2026, 11, 25, 14, 0),
                    resultado.getDataSessao());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando agendamento já possuir sessão")
        void deveLancarConflictQuandoAgendamentoJaPossuiSessao() {
            Sessao sessao = criarSessaoTeste();
            Mockito.when(sessaoRepository.existeSessaoDoAgendamento(1, null)).thenReturn(true);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("Este agendamento já possui uma sessão.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando contrato não possuir saldo de sessões")
        void deveLancarConflictQuandoAtingirLimiteSessoes() {
            Sessao sessao = criarSessaoTeste();
            contratoPadrao.setSessoesUtilizadas(10);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("O serviço contratado não possui saldo de sessões.", ex.getReason());
        }

        @Test
        @DisplayName("Deve cobrar falta quando geraCobranca é true")
        void deveCobrarFaltaQuandoSolicitado() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.FALTA);
            sessao.setGeraCobranca(true);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            sessaoService.salvar(sessao);

            Assertions.assertEquals(1, contratoPadrao.getSessoesUtilizadas());
        }

        @Test
        @DisplayName("Não deve cobrar falta quando geraCobranca é false")
        void naoDeveCobrarFaltaQuandoNaoSolicitado() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.FALTA);
            sessao.setGeraCobranca(false);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            sessaoService.salvar(sessao);

            Assertions.assertEquals(0, contratoPadrao.getSessoesUtilizadas());
        }

        @Test
        @DisplayName("Falta sem dados preenche tipo, descrição e cobrança padrão")
        void devePreencherDefaultsDeFalta() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.FALTA);
            sessao.setTipoSessao(null);
            sessao.setDescricao(null);
            sessao.setGeraCobranca(null);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            Sessao resultado = sessaoService.salvar(sessao);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(TipoSessaoEnum.TRATAMENTO, resultado.getTipoSessao()),
                    () -> Assertions.assertEquals("Paciente não compareceu", resultado.getDescricao()),
                    () -> Assertions.assertTrue(resultado.getGeraCobranca()),
                    () -> Assertions.assertEquals(1, contratoPadrao.getSessoesUtilizadas())
            );
        }

        @Test
        @DisplayName("Cancelamento com pelo menos 3h de antecedência não gera cobrança")
        void deveIsentarCancelamentoComAntecedencia() {
            agendamentoPadrao.setDataAgendamento(LocalDate.now().plusDays(2));
            agendamentoPadrao.setHoraInicio(LocalTime.of(10, 0));

            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.CANCELADA);
            sessao.setTipoSessao(null);
            sessao.setDescricao(null);
            sessao.setGeraCobranca(null);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            Sessao resultado = sessaoService.salvar(sessao);

            Assertions.assertAll(
                    () -> Assertions.assertFalse(resultado.getGeraCobranca()),
                    () -> Assertions.assertFalse(resultado.getPago()),
                    () -> Assertions.assertTrue(resultado.getDescricao().startsWith("Cancelada com")),
                    () -> Assertions.assertEquals(0, contratoPadrao.getSessoesUtilizadas())
            );
        }

        @Test
        @DisplayName("Cancelamento tardio gera cobrança por padrão")
        void deveCobrarCancelamentoTardio() {
            agendamentoPadrao.setDataAgendamento(LocalDate.now().minusDays(1));
            agendamentoPadrao.setHoraInicio(LocalTime.of(10, 0));

            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.CANCELADA);
            sessao.setTipoSessao(null);
            sessao.setDescricao(null);
            sessao.setGeraCobranca(null);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            Sessao resultado = sessaoService.salvar(sessao);

            Assertions.assertTrue(resultado.getGeraCobranca());
            Assertions.assertEquals(1, contratoPadrao.getSessoesUtilizadas());
        }

        @Test
        @DisplayName("Deve exigir descrição para sessão realizada")
        void deveExigirDescricaoParaSessaoRealizada() {
            Sessao sessao = criarSessaoTeste();
            sessao.setDescricao(null);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }

        @Test
        @DisplayName("Deve exigir tipo para sessão realizada")
        void deveExigirTipoParaSessaoRealizada() {
            Sessao sessao = criarSessaoTeste();
            sessao.setTipoSessao(null);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }

        @Test
        @DisplayName("Não deve aceitar sessão paga sem cobrança")
        void deveRejeitarPagoSemCobranca() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatusSessao(StatusSessaoEnum.FALTA);
            sessao.setGeraCobranca(false);
            sessao.setPago(true);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Testes de consulta e listagem")
    class Consultas {

        @Test
        @DisplayName("Deve buscar sessão por ID com sucesso")
        void deveBuscarPorIdComSucesso() {
            Sessao sessao = criarSessaoTeste();
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(sessao));

            Sessao resultado = sessaoService.buscarPorId(1);

            Assertions.assertEquals(1, resultado.getId());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando sessão não existir")
        void deveLancarNotFoundQuandoBuscarIdInexistente() {
            Mockito.when(sessaoRepository.findById(99)).thenReturn(Optional.empty());

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.buscarPorId(99));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }

        @Test
        @DisplayName("Deve listar todas as sessões")
        void deveListarTodos() {
            Mockito.when(sessaoRepository.findAll()).thenReturn(List.of(criarSessaoTeste()));

            Assertions.assertEquals(1, sessaoService.listarTodos().size());
        }

        @Test
        @DisplayName("Deve listar sessões filtrando por serviço")
        void deveListarPorServicoComSucesso() {
            Sessao s1 = criarSessaoTeste();
            Servico outroServico = new Servico();
            outroServico.setId(2);
            ServicoContratado outroContrato = new ServicoContratado();
            outroContrato.setServico(outroServico);
            Sessao s2 = criarSessaoTeste();
            s2.setServicoContratado(outroContrato);

            Mockito.when(servicoRepository.findById(1)).thenReturn(Optional.of(servicoPadrao));
            Mockito.when(sessaoRepository.findAll()).thenReturn(List.of(s1, s2));

            List<Sessao> resultado = sessaoService.listarPorServico(1);

            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao listar sessões de serviço inexistente")
        void deveLancarNotFoundAoListarPorServicoInexistente() {
            Mockito.when(servicoRepository.findById(99)).thenReturn(Optional.empty());

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.listarPorServico(99));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Testes de atualização e exclusão")
    class AtualizarExcluir {

        @Test
        @DisplayName("Deve atualizar sessão e devolver sessão do contrato quando deixar de gerar cobrança")
        void deveAtualizarSessaoEDevolverSessaoQuandoSemCobranca() {
            contratoPadrao.setSessoesUtilizadas(1);
            Sessao existente = criarSessaoTeste();
            existente.setGeraCobranca(true);

            Sessao novosDados = criarSessaoTeste();
            novosDados.setDescricao("Nova descrição");
            novosDados.setStatusSessao(StatusSessaoEnum.CANCELADA);
            novosDados.setGeraCobranca(false);

            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(sessaoRepository.save(existente)).thenReturn(existente);

            Sessao resultado = sessaoService.atualizar(1, novosDados);

            Assertions.assertAll(
                    () -> Assertions.assertEquals("Nova descrição", resultado.getDescricao()),
                    () -> Assertions.assertEquals(StatusSessaoEnum.CANCELADA, resultado.getStatusSessao()),
                    () -> Assertions.assertFalse(resultado.getGeraCobranca()),
                    () -> Assertions.assertEquals(0, contratoPadrao.getSessoesUtilizadas())
            );
        }

        @Test
        @DisplayName("Deve excluir sessão com sucesso")
        void deveExcluirSessaoComSucesso() {
            Sessao existente = criarSessaoTeste();
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(existente));

            Assertions.assertDoesNotThrow(() -> sessaoService.excluir(1));

            Mockito.verify(sessaoRepository, Mockito.times(1)).delete(existente);
        }

        @Test
        @DisplayName("Deve devolver o saldo do contrato ao excluir sessão que gerava cobrança")
        void deveDevolverSaldoAoExcluirSessaoCobrada() {
            contratoPadrao.setSessoesUtilizadas(1);
            Sessao existente = criarSessaoTeste();
            existente.setGeraCobranca(true);

            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(servicoContratadoRepository.findByIdForUpdate(1))
                    .thenReturn(Optional.of(contratoPadrao));

            sessaoService.excluir(1);

            Assertions.assertEquals(0, contratoPadrao.getSessoesUtilizadas());
            Mockito.verify(servicoContratadoRepository, Mockito.times(1)).save(contratoPadrao);
        }

        @Test
        @DisplayName("Deve lançar CONFLICT ao excluir sessão com registros relacionados")
        void deveLancarConflictAoExcluirComVinculos() {
            Sessao existente = criarSessaoTeste();
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.doThrow(DataIntegrityViolationException.class).when(sessaoRepository).delete(existente);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.excluir(1));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        }
    }
}