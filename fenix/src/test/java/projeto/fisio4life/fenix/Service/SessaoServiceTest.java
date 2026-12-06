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
        paciente.setId_paciente(10);

        agendamentoPadrao = new Agendamento();
        agendamentoPadrao.setId_agendamento(1);
        agendamentoPadrao.setPaciente(paciente);
        agendamentoPadrao.setStatus_agendamento(RegraStatusEnum.ATIVO);
        agendamentoPadrao.setData_agendamento(LocalDate.of(2026, 11, 25));

        servicoPadrao = new Servico();
        servicoPadrao.setId_servico(1);
        servicoPadrao.setStatus_servico(RegraStatusEnum.ATIVO);
        servicoPadrao.setQuantidade_sessoes(10);

        contratoPadrao = new ServicoContratado();
        contratoPadrao.setId_servico_contratado(1);
        contratoPadrao.setPaciente(paciente);
        contratoPadrao.setServico(servicoPadrao);
        contratoPadrao.setStatus_servico(StatusServicoContratadoEnum.EM_ANDAMENTO);
        contratoPadrao.setSessoes_contratadas(10);
        contratoPadrao.setSessoes_utilizadas(0);

        Mockito.lenient().when(agendamentoRepository.findById(1)).thenReturn(Optional.of(agendamentoPadrao));
        Mockito.lenient().when(servicoContratadoRepository.findByIdForUpdate(Mockito.any())).thenReturn(Optional.of(contratoPadrao));
        Mockito.lenient().when(sessaoRepository.existeSessaoDoAgendamento(Mockito.eq(1), Mockito.any())).thenReturn(false);
    }

    private Sessao criarSessaoTeste() {
        Sessao sessao = new Sessao();
        sessao.setId_sessao(1);
        sessao.setAgendamento(agendamentoPadrao);
        sessao.setServico_contratado(contratoPadrao);
        sessao.setData_sessao(LocalDateTime.of(2026, 11, 25, 14, 0));
        sessao.setDescricao("Fisioterapia motora");
        sessao.setTipo_sessao(TipoSessaoEnum.TRATAMENTO);
        sessao.setStatus_sessao(StatusSessaoEnum.REALIZADA);
        sessao.setGera_cobranca(true);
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
            Assertions.assertEquals(StatusSessaoEnum.REALIZADA, resultado.getStatus_sessao());
            Assertions.assertTrue(resultado.getGera_cobranca());
            Assertions.assertEquals(1, contratoPadrao.getSessoes_utilizadas());
            Mockito.verify(sessaoRepository, Mockito.times(1)).save(sessao);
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
            Mockito.when(servicoContratadoRepository.findByIdForUpdate(Mockito.any())).thenReturn(Optional.empty());

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            Assertions.assertEquals("Serviço Contratado não encontrado.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar BAD_REQUEST quando agendamento estiver cancelado")
        void deveLancarBadRequestQuandoAgendamentoCancelado() {
            Sessao sessao = criarSessaoTeste();
            agendamentoPadrao.setStatus_agendamento(RegraStatusEnum.INATIVO);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            Assertions.assertEquals("Não é possível registrar sessão para agendamento cancelado.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar BAD_REQUEST quando contrato não pertence ao paciente do agendamento")
        void deveLancarBadRequestQuandoContratoDeOutroPaciente() {
            Sessao sessao = criarSessaoTeste();
            Paciente outro = new Paciente();
            outro.setId_paciente(99);
            contratoPadrao.setPaciente(outro);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando contrato não estiver em andamento")
        void deveLancarConflictQuandoContratoNaoEmAndamento() {
            Sessao sessao = criarSessaoTeste();
            contratoPadrao.setStatus_servico(StatusServicoContratadoEnum.CONCLUIDO);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("O serviço contratado não está em andamento.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando serviço não estiver ativo")
        void deveLancarConflictQuandoServicoInativo() {
            Sessao sessao = criarSessaoTeste();
            servicoPadrao.setStatus_servico(RegraStatusEnum.INATIVO);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("O serviço não está ativo.", ex.getReason());
        }

        @Test
        @DisplayName("Deve lançar BAD_REQUEST quando data da sessão divergir da data do agendamento")
        void deveLancarBadRequestQuandoDataDiferenteDoAgendamento() {
            Sessao sessao = criarSessaoTeste();
            sessao.setData_sessao(LocalDateTime.of(2026, 11, 26, 14, 0));

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            Assertions.assertEquals("A data da sessão deve corresponder à data do agendamento.", ex.getReason());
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
            contratoPadrao.setSessoes_utilizadas(10);

            ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                    () -> sessaoService.salvar(sessao));

            Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            Assertions.assertEquals("O serviço contratado não possui saldo de sessões.", ex.getReason());
        }

        @Test
        @DisplayName("Deve cobrar falta quando gera_cobranca é true")
        void deveCobrarFaltaQuandoSolicitado() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatus_sessao(StatusSessaoEnum.FALTA);
            sessao.setGera_cobranca(true);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            sessaoService.salvar(sessao);

            Assertions.assertEquals(1, contratoPadrao.getSessoes_utilizadas());
        }

        @Test
        @DisplayName("Não deve cobrar falta quando gera_cobranca é false")
        void naoDeveCobrarFaltaQuandoNaoSolicitado() {
            Sessao sessao = criarSessaoTeste();
            sessao.setStatus_sessao(StatusSessaoEnum.FALTA);
            sessao.setGera_cobranca(false);
            Mockito.when(sessaoRepository.save(sessao)).thenReturn(sessao);

            sessaoService.salvar(sessao);

            Assertions.assertEquals(0, contratoPadrao.getSessoes_utilizadas());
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

            Assertions.assertEquals(1, resultado.getId_sessao());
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
            outroServico.setId_servico(2);
            ServicoContratado outroContrato = new ServicoContratado();
            outroContrato.setServico(outroServico);
            Sessao s2 = criarSessaoTeste();
            s2.setServico_contratado(outroContrato);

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
        @DisplayName("Deve atualizar sessão com sucesso")
        void deveAtualizarSessaoComSucesso() {
            Sessao existente = criarSessaoTeste();
            Sessao novosDados = criarSessaoTeste();
            novosDados.setDescricao("Nova descrição");
            novosDados.setStatus_sessao(StatusSessaoEnum.CANCELADA);
            novosDados.setGera_cobranca(false);
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(sessaoRepository.save(existente)).thenReturn(existente);
            Sessao resultado = sessaoService.atualizar(1, novosDados);
            Assertions.assertAll(
                    () -> Assertions.assertEquals("Nova descrição", resultado.getDescricao()),
                    () -> Assertions.assertEquals(StatusSessaoEnum.CANCELADA, resultado.getStatus_sessao()),
                    () -> Assertions.assertFalse(resultado.getGera_cobranca())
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
