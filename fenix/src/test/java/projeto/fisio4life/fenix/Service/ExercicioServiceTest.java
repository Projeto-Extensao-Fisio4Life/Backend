
package projeto.fisio4life.fenix.Service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import projeto.fisio4life.fenix.Entity.Exercicio;
import projeto.fisio4life.fenix.Repository.ExercicioRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes unitários - ExercicioService")
class ExercicioServiceTest {

    private static final Logger log =
            LoggerFactory.getLogger(ExercicioServiceTest.class);

    @Mock
    private ExercicioRepository exercicioRepository;

    @InjectMocks
    private ExercicioService exercicioService;

    @BeforeEach
    void iniciarTeste(TestInfo testInfo) {
        System.out.println("========================================");
        System.out.println("INICIANDO TESTE: {}" +"\n"+ testInfo.getDisplayName());
        System.out.println("========================================");
    }

    // Método auxiliar para criar exercícios de teste
    private Exercicio criarExercicio(String categoria, String nome) {
        Exercicio exercicio = new Exercicio();
        exercicio.setCategoria(categoria);
        exercicio.setNome(nome);
        return exercicio;
    }

    private void verificarStatus(ResponseStatusException ex, HttpStatus status) {
        assertEquals(status.value(), ex.getStatusCode().value());
    }

    // =====================================================
    // SALVAR
    // =====================================================

    @Nested
    @DisplayName("Testes do método salvar()")
    class SalvarTestes {

        @Test
        @DisplayName("Deve salvar exercício com dados válidos")
        void deveSalvarExercicio() {
            System.out.println("CENÁRIO: Salvar exercício válido.");

            Exercicio exercicio = criarExercicio("Musculação", "Supino");
            when(exercicioRepository.save(exercicio)).thenReturn(exercicio);

            Exercicio resultado = exercicioService.salvar(exercicio);

            assertNotNull(resultado);
            assertEquals("Musculação", resultado.getCategoria());
            assertEquals("Supino", resultado.getNome());

            verify(exercicioRepository).save(exercicio);

            System.out.println("RESULTADO: Exercício salvo com sucesso.");
        }

        @Test
        @DisplayName("Não deve salvar quando a entidade for nula")
        void naoDeveSalvarEntidadeNula() {
            System.out.println("CENÁRIO: Tentar salvar entidade nula.");

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(null)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);

            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Requisição rejeitada com BAD_REQUEST.");
        }

        @Test
        @DisplayName("Não deve salvar quando a categoria for nula")
        void naoDeveSalvarCategoriaNula() {
            System.out.println("CENÁRIO: Categoria nula.");

            Exercicio exercicio = criarExercicio(null, "Supino");

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(exercicio)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);
            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Categoria nula rejeitada.");
        }

        @Test
        @DisplayName("Não deve salvar quando a categoria estiver vazia")
        void naoDeveSalvarCategoriaVazia() {
            System.out.println("CENÁRIO: Categoria vazia.");

            Exercicio exercicio = criarExercicio("   ", "Supino");

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(exercicio)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);
            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Categoria vazia rejeitada.");
        }

        @Test
        @DisplayName("Não deve salvar categoria com mais de 45 caracteres")
        void naoDeveSalvarCategoriaAcimaDoLimite() {
            System.out.println("CENÁRIO: Categoria ultrapassa 45 caracteres.");

            Exercicio exercicio = criarExercicio("A".repeat(46), "Supino");

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(exercicio)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);
            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Categoria acima do limite rejeitada.");
        }

        @Test
        @DisplayName("Não deve salvar quando o nome for nulo")
        void naoDeveSalvarNomeNulo() {
            System.out.println("CENÁRIO: Nome nulo.");

            Exercicio exercicio = criarExercicio("Musculação", null);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(exercicio)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);
            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Nome nulo rejeitado.");
        }

        @Test
        @DisplayName("Não deve salvar quando o nome estiver vazio")
        void naoDeveSalvarNomeVazio() {
            System.out.println("CENÁRIO: Nome vazio.");

            Exercicio exercicio = criarExercicio("Musculação", " ");

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(exercicio)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);
            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Nome vazio rejeitado.");
        }

        @Test
        @DisplayName("Não deve salvar nome com mais de 45 caracteres")
        void naoDeveSalvarNomeAcimaDoLimite() {
            System.out.println("CENÁRIO: Nome ultrapassa 45 caracteres.");

            Exercicio exercicio = criarExercicio(
                    "Musculação", "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
            );

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.salvar(exercicio)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);
            verifyNoInteractions(exercicioRepository);

            System.out.println("RESULTADO: Nome acima do limite rejeitado.");
        }
    }

    // =====================================================
    // BUSCAR POR ID
    // =====================================================

    @Nested
    @DisplayName("Testes do método buscarPorId()")
    class BuscarPorIdTestes {

        @Test
        @DisplayName("Deve retornar exercício quando o ID existir")
        void deveBuscarExercicioExistente() {
            System.out.println("CENÁRIO: Buscar exercício com ID existente.");

            Exercicio exercicio = criarExercicio("Musculação", "Supino");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(exercicio));

            Exercicio resultado = exercicioService.buscarPorId(1);

            assertNotNull(resultado);
            assertEquals("Supino", resultado.getNome());

            verify(exercicioRepository).findById(1);

            System.out.println("RESULTADO: Exercício encontrado.");
        }

        @Test
        @DisplayName("Deve retornar NOT_FOUND quando o ID não existir")
        void deveRetornarNotFound() {
            System.out.println("CENÁRIO: Buscar exercício inexistente.");

            when(exercicioRepository.findById(99))
                    .thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.buscarPorId(99)
            );

            verificarStatus(ex, HttpStatus.NOT_FOUND);

            verify(exercicioRepository).findById(99);

            System.out.println("RESULTADO: Exercício não encontrado.");
        }
    }

    // =====================================================
    // LISTAR TODOS
    // =====================================================

    @Nested
    @DisplayName("Testes do método listarTodos()")
    class ListarTodosTestes {

        @Test
        @DisplayName("Deve retornar todos os exercícios cadastrados")
        void deveListarTodos() {
            System.out.println("CENÁRIO: Listar exercícios cadastrados.");

            List<Exercicio> lista = List.of(
                    criarExercicio("Musculação", "Supino"),
                    criarExercicio("Alongamento", "Mobilidade")
            );

            when(exercicioRepository.findAll()).thenReturn(lista);

            List<Exercicio> resultado = exercicioService.listarTodos();

            assertEquals(2, resultado.size());
            assertEquals("Supino", resultado.get(0).getNome());

            verify(exercicioRepository).findAll();

            System.out.println("RESULTADO: {} exercícios encontrados. " +"\n"+ resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não houver exercícios")
        void deveRetornarListaVazia() {
            System.out.println("CENÁRIO: Listar sem exercícios cadastrados.");

            when(exercicioRepository.findAll()).thenReturn(List.of());

            List<Exercicio> resultado = exercicioService.listarTodos();

            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());

            verify(exercicioRepository).findAll();

            System.out.println("RESULTADO: Nenhum exercício cadastrado.");
        }
    }

    // =====================================================
    // ATUALIZAR
    // =====================================================

    @Nested
    @DisplayName("Testes do método atualizar()")
    class AtualizarTestes {

        @Test
        @DisplayName("Deve atualizar exercício com dados válidos")
        void deveAtualizarExercicio() {
            System.out.println("CENÁRIO: Atualizar exercício existente.");

            Exercicio existente = criarExercicio("Musculação", "Supino");
            Exercicio novosDados = criarExercicio("Peitoral", "Supino Inclinado");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(existente));

            when(exercicioRepository.save(any(Exercicio.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            Exercicio resultado = exercicioService.atualizar(1, novosDados);

            assertEquals("Peitoral", resultado.getCategoria());
            assertEquals("Supino Inclinado", resultado.getNome());

            verify(exercicioRepository).findById(1);
            verify(exercicioRepository).save(existente);

            System.out.println("RESULTADO: Exercício atualizado.");
        }

        @Test
        @DisplayName("Não deve atualizar exercício com ID inexistente")
        void naoDeveAtualizarIdInexistente() {
            System.out.println("CENÁRIO: Atualizar exercício inexistente.");

            Exercicio novosDados = criarExercicio("Peitoral", "Supino");

            when(exercicioRepository.findById(99))
                    .thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.atualizar(99, novosDados)
            );

            verificarStatus(ex, HttpStatus.NOT_FOUND);

            verify(exercicioRepository, never()).save(any());

            System.out.println("RESULTADO: Atualização rejeitada. ID não encontrado.");
        }

        @Test
        @DisplayName("Não deve atualizar com entidade nula")
        void naoDeveAtualizarEntidadeNula() {
            System.out.println("CENÁRIO: Atualizar com entidade nula.");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(criarExercicio("Peitoral", "Supino")));

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.atualizar(1, null)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);

            verify(exercicioRepository, never()).save(any());

            System.out.println("RESULTADO: Atualização rejeitada.");
        }

        @Test
        @DisplayName("Não deve atualizar com categoria inválida")
        void naoDeveAtualizarCategoriaInvalida() {
            System.out.println("CENÁRIO: Atualizar com categoria inválida.");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(criarExercicio("Peitoral", "Supino")));

            Exercicio novosDados = criarExercicio("", "Supino Inclinado");

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.atualizar(1, novosDados)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);

            verify(exercicioRepository, never()).save(any());

            System.out.println("RESULTADO: Categoria inválida rejeitada.");
        }

        @Test
        @DisplayName("Não deve atualizar com nome inválido")
        void naoDeveAtualizarNomeInvalido() {
            System.out.println("CENÁRIO: Atualizar com nome inválido.");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(criarExercicio("Peitoral", "Supino")));

            Exercicio novosDados = criarExercicio("Peitoral", "A".repeat(46));

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.atualizar(1, novosDados)
            );

            verificarStatus(ex, HttpStatus.BAD_REQUEST);

            verify(exercicioRepository, never()).save(any());

            System.out.println("RESULTADO: Nome inválido rejeitado.");
        }
    }

    // =====================================================
    // EXCLUIR
    // =====================================================

    @Nested
    @DisplayName("Testes do método excluir()")
    class ExcluirTestes {

        @Test
        @DisplayName("Deve excluir exercício existente")
        void deveExcluirExercicio() {
            System.out.println("CENÁRIO: Excluir exercício existente.");

            Exercicio existente = criarExercicio("Peitoral", "Supino");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(existente));

            doNothing().when(exercicioRepository).delete(existente);
            doNothing().when(exercicioRepository).flush();

            assertDoesNotThrow(() -> exercicioService.excluir(1));

            verify(exercicioRepository).findById(1);
            verify(exercicioRepository).delete(existente);
            verify(exercicioRepository).flush();

            System.out.println("RESULTADO: Exercício excluído.");
        }

        @Test
        @DisplayName("Não deve excluir exercício com ID inexistente")
        void naoDeveExcluirIdInexistente() {
            System.out.println("CENÁRIO: Excluir exercício inexistente.");

            when(exercicioRepository.findById(99))
                    .thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.excluir(99)
            );

            verificarStatus(ex, HttpStatus.NOT_FOUND);

            verify(exercicioRepository, never()).delete(any());
            verify(exercicioRepository, never()).flush();

            System.out.println("RESULTADO: Exclusão rejeitada. ID não encontrado.");
        }

        @Test
        @DisplayName("Deve retornar CONFLICT quando houver registros relacionados")
        void deveRetornarConflictAoExcluirExercicioRelacionado() {
            System.out.println("CENÁRIO: Excluir exercício com registros relacionados.");

            Exercicio existente = criarExercicio("Peitoral", "Supino");

            when(exercicioRepository.findById(1))
                    .thenReturn(Optional.of(existente));

            doThrow(new DataIntegrityViolationException(
                    "Violação de integridade referencial"
            )).when(exercicioRepository).flush();

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> exercicioService.excluir(1)
            );

            verificarStatus(ex, HttpStatus.CONFLICT);

            assertEquals(
                    "Não é possível excluir Exercicio: existem registros relacionados.",
                    ex.getReason()
            );

            verify(exercicioRepository).delete(existente);
            verify(exercicioRepository).flush();

            System.out.println("RESULTADO: Exclusão bloqueada por relacionamento.");
        }
    }
}
