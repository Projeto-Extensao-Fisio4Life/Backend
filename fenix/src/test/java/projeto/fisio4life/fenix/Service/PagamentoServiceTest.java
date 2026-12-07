package projeto.fisio4life.fenix.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import projeto.fisio4life.fenix.Entity.Pagamento;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Servico;

import projeto.fisio4life.fenix.Repository.PacienteRepository;
import projeto.fisio4life.fenix.Repository.PagamentoRepository;
import projeto.fisio4life.fenix.Repository.ServicoRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes unitários - PagamentoService")
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private PagamentoService pagamentoService;

    private Pagamento pagamento;

    @BeforeEach
    void setUp() {
        pagamento = criarPagamentoSemAssociacoes();
    }

    private Pagamento criarPagamentoSemAssociacoes() {

        Pagamento pagamento = new Pagamento();

        pagamento.setPaciente(null);
        pagamento.setServico(null);
        pagamento.setValor(BigDecimal.ZERO);
        pagamento.setFormaPagamento("PIX");
        pagamento.setStatusPagamento((byte) 1);
        pagamento.setDataConcluida(LocalDateTime.of(2026, 11, 29, 0, 0));

        return pagamento;
    }

    private void verificarStatus(
            ResponseStatusException exception,
            HttpStatus status) {

        assertEquals(status, exception.getStatusCode());
    }

    // =====================================================
    // SALVAR
    // =====================================================

    @Test
    @DisplayName("Deve salvar pagamento corretamente")
    void deveSalvarPagamentoCorretamente() {

        // Arrange
        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertSame(pagamento, resultado);

        verify(pagamentoRepository, times(1)).save(pagamento);
        verifyNoInteractions(pacienteRepository, servicoRepository);

        System.out.println("Pagamento salvo com sucesso.");
    }

    @Test
    @DisplayName("Não deve salvar pagamento nulo")
    void naoDeveSalvarPagamentoNulo() {

        // Arrange
        Pagamento pagamentoNulo = null;

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.salvar(pagamentoNulo)
        );

        // Assert
        verificarStatus(exception, HttpStatus.BAD_REQUEST);

        verify(pagamentoRepository, never()).save(any());
        verifyNoInteractions(pacienteRepository, servicoRepository);

        System.out.println("Pagamento nulo não permitido.");
    }

    @Test
    @DisplayName("Deve associar paciente existente ao pagamento")
    void deveAssociarPacienteExistente() {

        // Arrange
        Paciente paciente = mock(Paciente.class);

        when(paciente.getId()).thenReturn(1);
        pagamento.setPaciente(paciente);

        when(pacienteRepository.findById(1))
                .thenReturn(Optional.of(paciente));

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertSame(paciente, resultado.getPaciente());

        verify(pacienteRepository).findById(1);
        verify(pagamentoRepository).save(pagamento);

        System.out.println("Paciente associado ao pagamento.");
    }

    @Test
    @DisplayName("Não deve associar paciente inexistente")
    void naoDeveAssociarPacienteInexistente() {

        // Arrange
        Paciente paciente = mock(Paciente.class);

        when(paciente.getId()).thenReturn(1);
        pagamento.setPaciente(paciente);

        when(pacienteRepository.findById(1))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.salvar(pagamento)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository, never()).save(any());
        verify(servicoRepository, never()).findById(any());

        System.out.println("Paciente inexistente não permitido.");
    }

    @Test
    @DisplayName("Deve remover associação quando paciente não possuir ID")
    void deveRemoverAssociacaoPacienteSemId() {

        // Arrange
        Paciente paciente = mock(Paciente.class);

        when(paciente.getId()).thenReturn(null);
        pagamento.setPaciente(paciente);

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertEquals(null, resultado.getPaciente());

        verify(pacienteRepository, never()).findById(any());
        verify(pagamentoRepository).save(pagamento);

        System.out.println("Associação com paciente sem ID removida.");
    }

    @Test
    @DisplayName("Deve associar serviço existente ao pagamento")
    void deveAssociarServicoExistente() {

        // Arrange
        Servico servico = mock(Servico.class);

        when(servico.getId()).thenReturn(1);
        pagamento.setServico(servico);

        when(servicoRepository.findById(1))
                .thenReturn(Optional.of(servico));

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertSame(servico, resultado.getServico());

        verify(servicoRepository).findById(1);
        verify(pagamentoRepository).save(pagamento);

        System.out.println("Serviço associado ao pagamento.");
    }

    @Test
    @DisplayName("Não deve associar serviço inexistente")
    void naoDeveAssociarServicoInexistente() {

        // Arrange
        Servico servico = mock(Servico.class);

        when(servico.getId()).thenReturn(1);
        pagamento.setServico(servico);

        when(servicoRepository.findById(1))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.salvar(pagamento)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository, never()).save(any());

        System.out.println("Serviço inexistente não permitido.");
    }

    @Test
    @DisplayName("Deve remover associação quando serviço não possuir ID")
    void deveRemoverAssociacaoServicoSemId() {

        // Arrange
        Servico servico = mock(Servico.class);

        when(servico.getId()).thenReturn(null);
        pagamento.setServico(servico);

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertEquals(null, resultado.getServico());

        verify(servicoRepository, never()).findById(any());
        verify(pagamentoRepository).save(pagamento);

        System.out.println("Associação com serviço sem ID removida.");
    }

    @Test
    @DisplayName("Não deve salvar pagamento com valor negativo")
    void naoDeveSalvarPagamentoComValorNegativo() {

        // Arrange
        pagamento.setValor(new BigDecimal("-10.00"));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.salvar(pagamento)
        );

        // Assert
        verificarStatus(exception, HttpStatus.BAD_REQUEST);

        verify(pagamentoRepository, never()).save(any());

        System.out.println("Valor negativo não permitido.");
    }

    @Test
    @DisplayName("Deve permitir pagamento com valor zero")
    void devePermitirPagamentoComValorZero() {

        // Arrange
        pagamento.setValor(BigDecimal.ZERO);

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertEquals(BigDecimal.ZERO, resultado.getValor());

        verify(pagamentoRepository).save(pagamento);

        System.out.println("Pagamento com valor zero permitido.");
    }

    @Test
    @DisplayName("Não deve salvar forma de pagamento com mais de 45 caracteres")
    void naoDeveSalvarFormaPagamentoComMaisDe45Caracteres() {

        // Arrange
        pagamento.setFormaPagamento("A".repeat(46));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.salvar(pagamento)
        );

        // Assert
        verificarStatus(exception, HttpStatus.BAD_REQUEST);

        verify(pagamentoRepository, never()).save(any());

        System.out.println("Forma de pagamento acima de 45 caracteres rejeitada.");
    }

    @Test
    @DisplayName("Deve permitir forma de pagamento com exatamente 45 caracteres")
    void devePermitirFormaPagamentoCom45Caracteres() {

        // Arrange
        pagamento.setFormaPagamento("A".repeat(45));

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertEquals(45, resultado.getFormaPagamento().length());

        verify(pagamentoRepository).save(pagamento);

        System.out.println("Forma de pagamento com 45 caracteres permitida.");
    }

    @Test
    @DisplayName("Deve salvar pagamento com data concluída em LocalDateTime")
    void deveSalvarPagamentoComDataConcluidaLocalDateTime() {

        // Arrange
        LocalDateTime dataConcluida = LocalDateTime.of(2026, 12, 6, 22, 15, 30);
        pagamento.setDataConcluida(dataConcluida);

        when(pagamentoRepository.save(pagamento))
                .thenReturn(pagamento);

        // Act
        Pagamento resultado = pagamentoService.salvar(pagamento);

        // Assert
        assertNotNull(resultado);
        assertEquals(dataConcluida, resultado.getDataConcluida());

        verify(pagamentoRepository).save(pagamento);

        System.out.println("Data concluída em LocalDateTime salva corretamente.");
    }

    // =====================================================
    // BUSCAR POR ID
    // =====================================================

    @Test
    @DisplayName("Deve buscar pagamento por ID existente")
    void deveBuscarPagamentoPorIdExistente() {

        // Arrange
        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(pagamento));

        // Act
        Pagamento resultado = pagamentoService.buscarPorId(1);

        // Assert
        assertNotNull(resultado);
        assertSame(pagamento, resultado);

        verify(pagamentoRepository).findById(1);

        System.out.println("Pagamento encontrado pelo ID.");
    }

    @Test
    @DisplayName("Deve lançar NOT_FOUND ao buscar pagamento inexistente")
    void naoDeveBuscarPagamentoInexistente() {

        // Arrange
        when(pagamentoRepository.findById(99))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.buscarPorId(99)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository).findById(99);

        System.out.println("Pagamento inexistente não encontrado.");
    }

    // =====================================================
    // LISTAR TODOS
    // =====================================================

    @Test
    @DisplayName("Deve listar todos os pagamentos")
    void deveListarTodosOsPagamentos() {

        // Arrange
        Pagamento segundoPagamento = criarPagamentoSemAssociacoes();

        List<Pagamento> pagamentos = List.of(
                pagamento,
                segundoPagamento
        );

        when(pagamentoRepository.findAll())
                .thenReturn(pagamentos);

        // Act
        List<Pagamento> resultado = pagamentoService.listarTodos();

        // Assert
        assertEquals(2, resultado.size());
        assertSame(pagamentos, resultado);

        verify(pagamentoRepository).findAll();

        System.out.println("Pagamentos listados com sucesso.");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não existirem pagamentos")
    void deveRetornarListaVaziaQuandoNaoExistiremPagamentos() {

        // Arrange
        when(pagamentoRepository.findAll())
                .thenReturn(List.of());

        // Act
        List<Pagamento> resultado = pagamentoService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(0, resultado.size());

        verify(pagamentoRepository).findAll();

        System.out.println("Lista de pagamentos vazia.");
    }

    // =====================================================
    // ATUALIZAR
    // =====================================================

    @Test
    @DisplayName("Deve atualizar pagamento existente")
    void deveAtualizarPagamentoExistente() {

        // Arrange
        Pagamento existente = criarPagamentoSemAssociacoes();
        Pagamento novosDados = criarPagamentoSemAssociacoes();
        LocalDateTime novaData = LocalDateTime.of(2026, 11, 29, 0, 0);

        novosDados.setValor(new BigDecimal("150.00"));
        novosDados.setFormaPagamento("PIX");
        novosDados.setStatusPagamento((byte) 2);
        novosDados.setDataConcluida(novaData);

        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(existente));

        when(pagamentoRepository.save(existente))
                .thenReturn(existente);

        // Act
        Pagamento resultado = pagamentoService.atualizar(1, novosDados);

        // Assert
        assertNotNull(resultado);
        assertSame(existente, resultado);

        assertEquals(new BigDecimal("150.00"), resultado.getValor());
        assertEquals("PIX", resultado.getFormaPagamento());
        assertEquals(Byte.valueOf((byte) 2), resultado.getStatusPagamento());
        assertEquals(novaData, resultado.getDataConcluida());
        assertEquals(null, resultado.getPaciente());
        assertEquals(null, resultado.getServico());

        verify(pagamentoRepository).findById(1);
        verify(pagamentoRepository).save(existente);

        System.out.println("Pagamento atualizado com sucesso.");
    }

    @Test
    @DisplayName("Não deve atualizar pagamento inexistente")
    void naoDeveAtualizarPagamentoInexistente() {

        // Arrange
        when(pagamentoRepository.findById(99))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.atualizar(99, pagamento)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository, never()).save(any());

        System.out.println("Não foi possível atualizar pagamento inexistente.");
    }

    @Test
    @DisplayName("Não deve atualizar pagamento com dados nulos")
    void naoDeveAtualizarPagamentoComDadosNulos() {

        // Arrange
        Pagamento existente = criarPagamentoSemAssociacoes();

        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(existente));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.atualizar(1, null)
        );

        // Assert
        verificarStatus(exception, HttpStatus.BAD_REQUEST);

        verify(pagamentoRepository, never()).save(any());

        System.out.println("Atualização com dados nulos rejeitada.");
    }

    @Test
    @DisplayName("Não deve atualizar pagamento com valor negativo")
    void naoDeveAtualizarPagamentoComValorNegativo() {

        // Arrange
        Pagamento existente = criarPagamentoSemAssociacoes();

        pagamento.setValor(new BigDecimal("-50.00"));

        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(existente));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.atualizar(1, pagamento)
        );

        // Assert
        verificarStatus(exception, HttpStatus.BAD_REQUEST);

        assertEquals(BigDecimal.ZERO, existente.getValor());

        verify(pagamentoRepository, never()).save(any());

        System.out.println("Atualização com valor negativo rejeitada.");
    }

    // =====================================================
    // EXCLUIR
    // =====================================================

    @Test
    @DisplayName("Deve excluir pagamento existente")
    void deveExcluirPagamentoExistente() {

        // Arrange
        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(pagamento));

        // Act
        pagamentoService.excluir(1);

        // Assert
        verify(pagamentoRepository).findById(1);
        verify(pagamentoRepository).delete(pagamento);
        verify(pagamentoRepository).flush();

        System.out.println("Pagamento excluído com sucesso.");
    }

    @Test
    @DisplayName("Não deve excluir pagamento inexistente")
    void naoDeveExcluirPagamentoInexistente() {

        // Arrange
        when(pagamentoRepository.findById(99))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.excluir(99)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository, never()).delete(any());
        verify(pagamentoRepository, never()).flush();

        System.out.println("Não foi possível excluir pagamento inexistente.");
    }

    @Test
    @DisplayName("Deve lançar CONFLICT quando houver registros relacionados")
    void deveLancarConflictAoExcluirPagamentoRelacionado() {

        // Arrange
        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(pagamento));

        doThrow(new DataIntegrityViolationException("Violação de integridade"))
                .when(pagamentoRepository).flush();

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.excluir(1)
        );

        // Assert
        verificarStatus(exception, HttpStatus.CONFLICT);

        verify(pagamentoRepository).delete(pagamento);
        verify(pagamentoRepository).flush();

        System.out.println("Exclusão bloqueada por integridade referencial.");
    }

    @Test
    @DisplayName("Deve lançar CONFLICT quando o delete gerar violação de integridade")
    void deveLancarConflictQuandoDeleteGerarViolacao() {

        // Arrange
        when(pagamentoRepository.findById(1))
                .thenReturn(Optional.of(pagamento));

        doThrow(new DataIntegrityViolationException("Violação de integridade"))
                .when(pagamentoRepository).delete(pagamento);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.excluir(1)
        );

        // Assert
        verificarStatus(exception, HttpStatus.CONFLICT);

        verify(pagamentoRepository).delete(pagamento);
        verify(pagamentoRepository, never()).flush();

        System.out.println("Violação durante delete tratada corretamente.");
    }

    // =====================================================
    // LISTAR POR PACIENTE
    // =====================================================

    @Test
    @DisplayName("Deve listar pagamentos de paciente existente")
    void deveListarPagamentosPorPaciente() {

        // Arrange
        List<Pagamento> pagamentos = List.of(pagamento);

        when(pacienteRepository.existsById(1))
                .thenReturn(true);

        when(pagamentoRepository.buscarPorPaciente(1))
                .thenReturn(pagamentos);

        // Act
        List<Pagamento> resultado =
                pagamentoService.listarPorPaciente(1);

        // Assert
        assertEquals(1, resultado.size());
        assertSame(pagamentos, resultado);

        verify(pacienteRepository).existsById(1);
        verify(pagamentoRepository).buscarPorPaciente(1);

        System.out.println("Pagamentos do paciente listados.");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando paciente não possuir pagamentos")
    void deveRetornarListaVaziaParaPacienteSemPagamentos() {

        // Arrange
        when(pacienteRepository.existsById(1))
                .thenReturn(true);

        when(pagamentoRepository.buscarPorPaciente(1))
                .thenReturn(List.of());

        // Act
        List<Pagamento> resultado =
                pagamentoService.listarPorPaciente(1);

        // Assert
        assertNotNull(resultado);
        assertEquals(0, resultado.size());

        verify(pacienteRepository).existsById(1);
        verify(pagamentoRepository).buscarPorPaciente(1);

        System.out.println("Paciente sem pagamentos.");
    }

    @Test
    @DisplayName("Não deve listar pagamentos de paciente inexistente")
    void naoDeveListarPagamentosDePacienteInexistente() {

        // Arrange
        when(pacienteRepository.existsById(99))
                .thenReturn(false);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.listarPorPaciente(99)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository, never()).buscarPorPaciente(any());

        System.out.println("Paciente inexistente não encontrado.");
    }

    // =====================================================
    // LISTAR POR SERVIÇO
    // =====================================================

    @Test
    @DisplayName("Deve listar pagamentos de serviço existente")
    void deveListarPagamentosPorServico() {

        // Arrange
        List<Pagamento> pagamentos = List.of(pagamento);

        when(servicoRepository.existsById(1))
                .thenReturn(true);

        when(pagamentoRepository.buscarPorServico(1))
                .thenReturn(pagamentos);

        // Act
        List<Pagamento> resultado =
                pagamentoService.listarPorServico(1);

        // Assert
        assertEquals(1, resultado.size());
        assertSame(pagamentos, resultado);

        verify(servicoRepository).existsById(1);
        verify(pagamentoRepository).buscarPorServico(1);

        System.out.println("Pagamentos do serviço listados.");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando serviço não possuir pagamentos")
    void deveRetornarListaVaziaParaServicoSemPagamentos() {

        // Arrange
        when(servicoRepository.existsById(1))
                .thenReturn(true);

        when(pagamentoRepository.buscarPorServico(1))
                .thenReturn(List.of());

        // Act
        List<Pagamento> resultado =
                pagamentoService.listarPorServico(1);

        // Assert
        assertNotNull(resultado);
        assertEquals(0, resultado.size());

        verify(servicoRepository).existsById(1);
        verify(pagamentoRepository).buscarPorServico(1);

        System.out.println("Serviço sem pagamentos.");
    }

    @Test
    @DisplayName("Não deve listar pagamentos de serviço inexistente")
    void naoDeveListarPagamentosDeServicoInexistente() {

        // Arrange
        when(servicoRepository.existsById(99))
                .thenReturn(false);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> pagamentoService.listarPorServico(99)
        );

        // Assert
        verificarStatus(exception, HttpStatus.NOT_FOUND);

        verify(pagamentoRepository, never()).buscarPorServico(any());

        System.out.println("Serviço inexistente não encontrado.");
    }
}