package projeto.fisio4life.fenix.Service;
import java.time.LocalTime;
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
import projeto.fisio4life.fenix.Entity.Exercicio;
import projeto.fisio4life.fenix.Entity.ExercicioPassado;
import projeto.fisio4life.fenix.Entity.Evolucao;
import projeto.fisio4life.fenix.Repository.ExercicioPassadoRepository;
import projeto.fisio4life.fenix.Repository.ExercicioRepository;
import projeto.fisio4life.fenix.Repository.EvolucaoRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes unitários - ExercicioPassadoService")
public class ExercicioPassadoServiceTest {

    @Mock
    private ExercicioPassadoRepository exercicioPassadoRepository;

    @Mock
    private EvolucaoRepository evolucaoRepository;

    @Mock
    private ExercicioRepository exercicioRepository;

    @InjectMocks
    private ExercicioPassadoService exercicioPassadoService;

    private ExercicioPassado exercicioPassado;
    private Exercicio exercicio;
    private Evolucao evolucao;

    @BeforeEach
    void setUp() {

        exercicio = new Exercicio();
        exercicio.setId_exercicio(1);
        exercicio.setNome("Agachamento");
        exercicio.setCategoria("Fortalecimento");

        evolucao = new Evolucao();
        evolucao.setId_evolucao(1);

        exercicioPassado = criarExercicioPassadoValido();
    }


    private ExercicioPassado criarExercicioPassadoValido() {

        ExercicioPassado entity = new ExercicioPassado();

        Exercicio exercicioReferencia = new Exercicio();
        exercicioReferencia.setId_exercicio(1);

        Evolucao evolucaoReferencia = new Evolucao();
        evolucaoReferencia.setId_evolucao(1);

        entity.setId_exercicio_passado(10);
        entity.setExercicio(exercicioReferencia);
        entity.setEvolucao(evolucaoReferencia);
        entity.setSegmento("Membros inferiores");
        entity.setQuantidade_series(3);
        entity.setQuantidade_repeticoes(12);
        entity.setCarga(20);
        entity.setTempo(LocalTime.of(0, 2, 30));
        entity.setLocal("Clínica");

        return entity;
    }

    private void configurarReferenciasValidas() {

        when(exercicioRepository.findById(1))
                .thenReturn(Optional.of(exercicio));

        when(evolucaoRepository.findById(1))
                .thenReturn(Optional.of(evolucao));
    }

    private void verificarStatus(
            HttpStatus statusEsperado,
            ResponseStatusException excecao) {

        assertEquals(statusEsperado, excecao.getStatusCode());
    }


    @Test
    @DisplayName("Deve salvar exercício passado corretamente")
    void deveSalvarExercicioPassadoCorretamente() {

        configurarReferenciasValidas();

        when(exercicioPassadoRepository.save(exercicioPassado))
                .thenReturn(exercicioPassado);

        ExercicioPassado resultado =
                exercicioPassadoService.salvar(exercicioPassado);

        assertNotNull(resultado);
        assertEquals("Membros inferiores", resultado.getSegmento());
        assertEquals(exercicio, resultado.getExercicio());
        assertEquals(evolucao, resultado.getEvolucao());

        verify(exercicioRepository).findById(1);
        verify(evolucaoRepository).findById(1);
        verify(exercicioPassadoRepository).save(exercicioPassado);

        System.out.println("Teste salvar: exercício passado cadastrado com sucesso.");
    }

    @Test
    @DisplayName("Não deve salvar quando a entidade for nula")
    void naoDeveSalvarQuandoEntidadeForNula() {


        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(null)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verifyNoInteractions(
                exercicioPassadoRepository,
                exercicioRepository,
                evolucaoRepository
        );

        System.out.println("Teste salvar: entidade nula rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando o exercício for nulo")
    void naoDeveSalvarQuandoExercicioForNulo() {

        exercicioPassado.setExercicio(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verifyNoInteractions(exercicioRepository, evolucaoRepository);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: exercício nulo rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o ID do exercício for nulo")
    void naoDeveSalvarQuandoIdExercicioForNulo() {

        exercicioPassado.getExercicio().setId_exercicio(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verify(exercicioRepository, never()).findById(any());
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: ID do exercício nulo rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando a evolução for nula")
    void naoDeveSalvarQuandoEvolucaoForNula() {

        exercicioPassado.setEvolucao(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verify(exercicioRepository, never()).findById(any());
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: evolução nula rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando o ID da evolução for nulo")
    void naoDeveSalvarQuandoIdEvolucaoForNulo() {

        exercicioPassado.getEvolucao().setId_evolucao(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verify(exercicioRepository, never()).findById(any());
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: ID da evolução nulo rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o exercício informado não existir")
    void naoDeveSalvarQuandoExercicioNaoExistir() {

        when(exercicioRepository.findById(1))
                .thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.NOT_FOUND, excecao);

        verify(exercicioRepository).findById(1);
        verify(evolucaoRepository, never()).findById(any());
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: exercício inexistente rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando a evolução informada não existir")
    void naoDeveSalvarQuandoEvolucaoNaoExistir() {

        when(exercicioRepository.findById(1))
                .thenReturn(Optional.of(exercicio));

        when(evolucaoRepository.findById(1))
                .thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.NOT_FOUND, excecao);

        verify(exercicioRepository).findById(1);
        verify(evolucaoRepository).findById(1);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: evolução inexistente rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando o segmento for nulo")
    void naoDeveSalvarQuandoSegmentoForNulo() {

        configurarReferenciasValidas();
        exercicioPassado.setSegmento(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: segmento nulo rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o segmento estiver vazio")
    void naoDeveSalvarQuandoSegmentoEstiverVazio() {

        configurarReferenciasValidas();
        exercicioPassado.setSegmento("");

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: segmento vazio rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o segmento ultrapassar 45 caracteres")
    void naoDeveSalvarQuandoSegmentoUltrapassarLimite() {

        configurarReferenciasValidas();
        exercicioPassado.setSegmento("A".repeat(46));

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: segmento acima de 45 caracteres rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o local for nulo")
    void naoDeveSalvarQuandoLocalForNulo() {

        configurarReferenciasValidas();
        exercicioPassado.setLocal(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: local nulo rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o local estiver vazio")
    void naoDeveSalvarQuandoLocalEstiverVazio() {

        configurarReferenciasValidas();
        exercicioPassado.setLocal("   ");

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: local em branco rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando o local ultrapassar 45 caracteres")
    void naoDeveSalvarQuandoLocalUltrapassarLimite() {

        configurarReferenciasValidas();
        exercicioPassado.setLocal("A".repeat(46));

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: local acima de 45 caracteres rejeitado.");
    }

    @Test
    @DisplayName("Não deve salvar quando a quantidade de séries for nula")
    void naoDeveSalvarQuandoQuantidadeSeriesForNula() {

        configurarReferenciasValidas();
        exercicioPassado.setQuantidade_series(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: quantidade de séries nula rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando a quantidade de séries for negativa")
    void naoDeveSalvarQuandoQuantidadeSeriesForNegativa() {

        configurarReferenciasValidas();
        exercicioPassado.setQuantidade_series(-1);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: quantidade de séries negativa rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando a quantidade de repetições for nula")
    void naoDeveSalvarQuandoQuantidadeRepeticoesForNula() {

        configurarReferenciasValidas();
        exercicioPassado.setQuantidade_repeticoes(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: quantidade de repetições nula rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando a quantidade de repetições for negativa")
    void naoDeveSalvarQuandoQuantidadeRepeticoesForNegativa() {

        configurarReferenciasValidas();
        exercicioPassado.setQuantidade_repeticoes(-1);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: quantidade de repetições negativa rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando a carga for nula")
    void naoDeveSalvarQuandoCargaForNula() {

        configurarReferenciasValidas();
        exercicioPassado.setCarga(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: carga nula rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando a carga for negativa")
    void naoDeveSalvarQuandoCargaForNegativa() {

        configurarReferenciasValidas();
        exercicioPassado.setCarga(-1);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: carga negativa rejeitada.");
    }

    @Test
    @DisplayName("Não deve salvar quando o tempo for nulo")
    void naoDeveSalvarQuandoTempoForNulo() {

        configurarReferenciasValidas();
        exercicioPassado.setTempo(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.salvar(exercicioPassado)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);
        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste salvar: tempo nulo rejeitado.");
    }

    @Test
    @DisplayName("Deve aceitar valores numéricos iguais a zero")
    void deveAceitarValoresNumericosIguaisAZero() {

        configurarReferenciasValidas();

        exercicioPassado.setQuantidade_series(0);
        exercicioPassado.setQuantidade_repeticoes(0);
        exercicioPassado.setCarga(0);

        when(exercicioPassadoRepository.save(exercicioPassado))
                .thenReturn(exercicioPassado);

        ExercicioPassado resultado =
                exercicioPassadoService.salvar(exercicioPassado);

        assertNotNull(resultado);
        assertEquals(0, resultado.getQuantidade_series());
        assertEquals(0, resultado.getQuantidade_repeticoes());
        assertEquals(0, resultado.getCarga());

        verify(exercicioPassadoRepository).save(exercicioPassado);

        System.out.println("Teste salvar: valores numéricos iguais a zero aceitos.");
    }


    @Test
    @DisplayName("Deve buscar exercício passado pelo ID")
    void deveBuscarPorIdCorretamente() {

        when(exercicioPassadoRepository.findById(10))
                .thenReturn(Optional.of(exercicioPassado));

        ExercicioPassado resultado =
                exercicioPassadoService.buscarPorId(10);

        assertNotNull(resultado);
        assertEquals(10, resultado.getId_exercicio_passado());

        verify(exercicioPassadoRepository).findById(10);

        System.out.println("Teste buscarPorId: registro encontrado.");
    }

    @Test
    @DisplayName("Deve lançar NOT_FOUND quando o exercício passado não existir")
    void naoDeveBuscarPorIdQuandoNaoExistir() {

        when(exercicioPassadoRepository.findById(99))
                .thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.buscarPorId(99)
        );

        verificarStatus(HttpStatus.NOT_FOUND, excecao);

        verify(exercicioPassadoRepository).findById(99);

        System.out.println("Teste buscarPorId: registro inexistente rejeitado.");
    }


    @Test
    @DisplayName("Deve listar todos os exercícios passados")
    void deveListarTodosCorretamente() {

        ExercicioPassado segundo = criarExercicioPassadoValido();
        segundo.setId_exercicio_passado(11);

        List<ExercicioPassado> lista =
                List.of(exercicioPassado, segundo);

        when(exercicioPassadoRepository.findAll())
                .thenReturn(lista);

        List<ExercicioPassado> resultado =
                exercicioPassadoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals(10, resultado.get(0).getId_exercicio_passado());
        assertEquals(11, resultado.get(1).getId_exercicio_passado());

        verify(exercicioPassadoRepository).findAll();

        System.out.println("Teste listarTodos: registros listados.");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver exercícios passados")
    void deveRetornarListaVaziaQuandoNaoExistiremRegistros() {

        when(exercicioPassadoRepository.findAll())
                .thenReturn(List.of());

        List<ExercicioPassado> resultado =
                exercicioPassadoService.listarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(exercicioPassadoRepository).findAll();

        System.out.println("Teste listarTodos: lista vazia retornada.");
    }


    @Test
    @DisplayName("Deve atualizar exercício passado corretamente")
    void deveAtualizarExercicioPassadoCorretamente() {

        configurarReferenciasValidas();

        ExercicioPassado novosDados = criarExercicioPassadoValido();

        novosDados.setSegmento("Membros superiores");
        novosDados.setQuantidade_series(4);
        novosDados.setQuantidade_repeticoes(15);
        novosDados.setCarga(30);
        novosDados.setTempo(LocalTime.of(0, 3, 0));
        novosDados.setLocal("Domicílio");

        when(exercicioPassadoRepository.findById(10))
                .thenReturn(Optional.of(exercicioPassado));

        when(exercicioPassadoRepository.save(exercicioPassado))
                .thenReturn(exercicioPassado);

        ExercicioPassado resultado =
                exercicioPassadoService.atualizar(10, novosDados);

        assertNotNull(resultado);
        assertEquals(10, resultado.getId_exercicio_passado());
        assertEquals("Membros superiores", resultado.getSegmento());
        assertEquals(4, resultado.getQuantidade_series());
        assertEquals(15, resultado.getQuantidade_repeticoes());
        assertEquals(30, resultado.getCarga());
        assertEquals(LocalTime.of(0, 3, 0), resultado.getTempo());
        assertEquals("Domicílio", resultado.getLocal());
        assertEquals(exercicio, resultado.getExercicio());
        assertEquals(evolucao, resultado.getEvolucao());

        verify(exercicioPassadoRepository).findById(10);
        verify(exercicioPassadoRepository).save(exercicioPassado);

        System.out.println("Teste atualizar: registro atualizado com sucesso.");
    }

    @Test
    @DisplayName("Não deve atualizar quando o registro não existir")
    void naoDeveAtualizarQuandoRegistroNaoExistir() {

        when(exercicioPassadoRepository.findById(99))
                .thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.atualizar(
                        99, exercicioPassado
                )
        );

        verificarStatus(HttpStatus.NOT_FOUND, excecao);

        verify(exercicioPassadoRepository, never()).save(any());
        verifyNoInteractions(exercicioRepository, evolucaoRepository);

        System.out.println("Teste atualizar: registro inexistente rejeitado.");
    }

    @Test
    @DisplayName("Não deve atualizar quando a nova entidade for nula")
    void naoDeveAtualizarQuandoNovaEntidadeForNula() {

        when(exercicioPassadoRepository.findById(10))
                .thenReturn(Optional.of(exercicioPassado));

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.atualizar(10, null)
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste atualizar: entidade nula rejeitada.");
    }

    @Test
    @DisplayName("Não deve atualizar quando os novos dados forem inválidos")
    void naoDeveAtualizarQuandoDadosForemInvalidos() {

        configurarReferenciasValidas();

        exercicioPassado.setSegmento("");

        when(exercicioPassadoRepository.findById(10))
                .thenReturn(Optional.of(exercicioPassado));

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.atualizar(
                        10, exercicioPassado
                )
        );

        verificarStatus(HttpStatus.BAD_REQUEST, excecao);

        verify(exercicioPassadoRepository, never()).save(any());

        System.out.println("Teste atualizar: dados inválidos rejeitados.");
    }


    @Test
    @DisplayName("Deve excluir exercício passado corretamente")
    void deveExcluirExercicioPassadoCorretamente() {

        when(exercicioPassadoRepository.findById(10))
                .thenReturn(Optional.of(exercicioPassado));

        assertDoesNotThrow(
                () -> exercicioPassadoService.excluir(10)
        );

        verify(exercicioPassadoRepository).findById(10);
        verify(exercicioPassadoRepository).delete(exercicioPassado);
        verify(exercicioPassadoRepository).flush();

        System.out.println("Teste excluir: registro excluído com sucesso.");
    }

    @Test
    @DisplayName("Não deve excluir quando o registro não existir")
    void naoDeveExcluirQuandoRegistroNaoExistir() {

        when(exercicioPassadoRepository.findById(99))
                .thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.excluir(99)
        );

        verificarStatus(HttpStatus.NOT_FOUND, excecao);

        verify(exercicioPassadoRepository, never()).delete(any());
        verify(exercicioPassadoRepository, never()).flush();

        System.out.println("Teste excluir: registro inexistente rejeitado.");
    }

    @Test
    @DisplayName("Deve lançar CONFLICT quando houver registros relacionados")
    void deveLancarConflictQuandoExistiremRegistrosRelacionados() {

        when(exercicioPassadoRepository.findById(10))
                .thenReturn(Optional.of(exercicioPassado));

        doThrow(new DataIntegrityViolationException(
                "Violação de integridade referencial"
        )).when(exercicioPassadoRepository).flush();

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.excluir(10)
        );

        verificarStatus(HttpStatus.CONFLICT, excecao);

        assertNotNull(excecao.getCause());
        assertInstanceOf(
                DataIntegrityViolationException.class,
                excecao.getCause()
        );

        verify(exercicioPassadoRepository).delete(exercicioPassado);
        verify(exercicioPassadoRepository).flush();

        System.out.println("Teste excluir: conflito de integridade tratado.");
    }


    @Test
    @DisplayName("Deve listar exercícios passados por evolução")
    void deveListarPorEvolucaoCorretamente() {

        when(evolucaoRepository.existsById(1))
                .thenReturn(true);

        when(exercicioPassadoRepository.buscarPorEvolucao(1))
                .thenReturn(List.of(exercicioPassado));

        List<ExercicioPassado> resultado =
                exercicioPassadoService.listarPorEvolucao(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(10, resultado.get(0).getId_exercicio_passado());

        verify(evolucaoRepository).existsById(1);
        verify(exercicioPassadoRepository).buscarPorEvolucao(1);

        System.out.println("Teste listarPorEvolucao: registros encontrados.");
    }

    @Test
    @DisplayName("Não deve listar quando a evolução não existir")
    void naoDeveListarPorEvolucaoQuandoNaoExistir() {

        when(evolucaoRepository.existsById(99))
                .thenReturn(false);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> exercicioPassadoService.listarPorEvolucao(99)
        );

        verificarStatus(HttpStatus.NOT_FOUND, excecao);

        verify(evolucaoRepository).existsById(99);
        verify(exercicioPassadoRepository, never())
                .buscarPorEvolucao(any());

        System.out.println("Teste listarPorEvolucao: evolução inexistente rejeitada.");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando a evolução não possuir exercícios")
    void deveRetornarListaVaziaQuandoEvolucaoNaoPossuirExercicios() {

        when(evolucaoRepository.existsById(1))
                .thenReturn(true);

        when(exercicioPassadoRepository.buscarPorEvolucao(1))
                .thenReturn(List.of());

        List<ExercicioPassado> resultado =
                exercicioPassadoService.listarPorEvolucao(1);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(evolucaoRepository).existsById(1);
        verify(exercicioPassadoRepository).buscarPorEvolucao(1);

        System.out.println("Teste listarPorEvolucao: lista vazia retornada.");
    }
}
