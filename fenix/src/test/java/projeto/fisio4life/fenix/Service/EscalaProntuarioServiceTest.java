package projeto.fisio4life.fenix.Service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Escala;
import projeto.fisio4life.fenix.Entity.EscalaProntuario;
import projeto.fisio4life.fenix.Entity.Prontuario;
import projeto.fisio4life.fenix.Repository.EscalaProntuarioRepository;
import projeto.fisio4life.fenix.Repository.EscalaRepository;
import projeto.fisio4life.fenix.Repository.ProntuarioRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class EscalaProntuarioServiceTest {

    @Mock
    private EscalaProntuarioRepository escalaProntuarioRepository;

    @Mock
    private EscalaRepository escalaRepository;

    @Mock
    private ProntuarioRepository prontuarioRepository;

    @InjectMocks
    private EscalaProntuarioService escalaProntuarioService;

    public EscalaProntuario criarEscalaProntuarioTeste() {
        Prontuario prontuario = new Prontuario();
        prontuario.setId(1);

        Escala escala = new Escala();
        escala.setId(1);

        EscalaProntuario escalaProntuario = new EscalaProntuario();
        escalaProntuario.setId(1);
        escalaProntuario.setProntuario(prontuario);
        escalaProntuario.setEscala(escala);
        escalaProntuario.setDataResposta(LocalDateTime.now());

        return escalaProntuario;
    }

    private ResponseStatusException assertStatus(HttpStatus esperado, org.junit.jupiter.api.function.Executable executable) {
        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class, executable);
        Assertions.assertEquals(esperado, ex.getStatusCode());
        return ex;
    }

    @Nested
    @DisplayName("Testes do método salvar")
    class Salvar {

        @Test
        @DisplayName("Deve salvar corretamente")
        void deveSalvarCorretamente() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();

            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(entity.getProntuario()));
            Mockito.when(escalaRepository.findById(1)).thenReturn(Optional.of(entity.getEscala()));
            Mockito.when(escalaProntuarioRepository.save(Mockito.any(EscalaProntuario.class)))
                    .thenAnswer(i -> i.getArgument(0));

            EscalaProntuario resultado = escalaProntuarioService.salvar(entity);

            Mockito.verify(escalaProntuarioRepository, Mockito.times(1)).save(entity);
            Assertions.assertEquals(1, resultado.getId());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a entidade for nula")
        void deveRetornar400QuandoNulo() {
            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.salvar(null));
            Mockito.verifyNoInteractions(escalaProntuarioRepository);
        }

        @Test
        @DisplayName("Deve retornar 400 quando o prontuário for nulo")
        void deveRetornar400QuandoProntuarioNulo() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();
            entity.setProntuario(null);

            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando o prontuário não tiver id")
        void deveRetornar400QuandoProntuarioSemId() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();
            entity.getProntuario().setId(null);

            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a escala for nula")
        void deveRetornar400QuandoEscalaNula() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();
            entity.setEscala(null);

            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a escala não tiver id")
        void deveRetornar400QuandoEscalaSemId() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();
            entity.getEscala().setId(null);

            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 404 quando o prontuário não existir")
        void deveRetornar404QuandoProntuarioNaoExiste() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();

            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 404 quando a escala não existir")
        void deveRetornar404QuandoEscalaNaoExiste() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();

            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(entity.getProntuario()));
            Mockito.when(escalaRepository.findById(1)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a data da resposta for nula")
        void deveRetornar400QuandoDataRespostaNula() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();
            entity.setDataResposta(null);

            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(entity.getProntuario()));
            Mockito.when(escalaRepository.findById(1)).thenReturn(Optional.of(entity.getEscala()));

            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.salvar(entity));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes dos métodos de busca")
    class Buscar {

        @Test
        @DisplayName("Deve buscar corretamente por ID")
        void deveBuscarPorId() {
            EscalaProntuario entity = criarEscalaProntuarioTeste();

            Mockito.when(escalaProntuarioRepository.findById(1)).thenReturn(Optional.of(entity));

            EscalaProntuario resultado = escalaProntuarioService.buscarPorId(1);

            Assertions.assertEquals(1, resultado.getId());
        }

        @Test
        @DisplayName("Deve retornar 404 quando não existir EscalaProntuario com o ID")
        void deveRetornar404() {
            Mockito.when(escalaProntuarioRepository.findById(99)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> escalaProntuarioService.buscarPorId(99));
        }

        @Test
        @DisplayName("Deve listar todos corretamente")
        void deveListarTodos() {
            Mockito.when(escalaProntuarioRepository.findAll()).thenReturn(List.of(criarEscalaProntuarioTeste()));

            List<EscalaProntuario> resultado = escalaProntuarioService.listarTodos();

            Assertions.assertNotNull(resultado);
            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia")
        void deveRetornarListaVazia() {
            Mockito.when(escalaProntuarioRepository.findAll()).thenReturn(List.of());

            List<EscalaProntuario> resultado = escalaProntuarioService.listarTodos();

            Assertions.assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve listar por prontuário")
        void deveListarPorProntuario() {
            Integer idProntuario = 1;

            Mockito.when(prontuarioRepository.existsById(idProntuario)).thenReturn(true);
            Mockito.when(escalaProntuarioRepository.buscarPorProntuario(idProntuario))
                    .thenReturn(List.of(criarEscalaProntuarioTeste()));

            List<EscalaProntuario> resultado = escalaProntuarioService.listarPorProntuario(idProntuario);

            Mockito.verify(prontuarioRepository, Mockito.times(1)).existsById(idProntuario);
            Mockito.verify(escalaProntuarioRepository, Mockito.times(1)).buscarPorProntuario(idProntuario);
            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar 404 ao listar por prontuário inexistente")
        void deveRetornar404AoListarPorProntuarioInexistente() {
            Mockito.when(prontuarioRepository.existsById(99)).thenReturn(false);

            assertStatus(HttpStatus.NOT_FOUND, () -> escalaProntuarioService.listarPorProntuario(99));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).buscarPorProntuario(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes do método atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar corretamente")
        void deveAtualizarCorretamente() {
            Integer id = 1;
            EscalaProntuario existente = criarEscalaProntuarioTeste();

            EscalaProntuario novosDados = criarEscalaProntuarioTeste();
            LocalDateTime novaData = LocalDateTime.now().plusDays(1);
            novosDados.setDataResposta(novaData);

            Mockito.when(escalaProntuarioRepository.findById(id)).thenReturn(Optional.of(existente));
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(novosDados.getProntuario()));
            Mockito.when(escalaRepository.findById(1)).thenReturn(Optional.of(novosDados.getEscala()));
            Mockito.when(escalaProntuarioRepository.save(Mockito.any(EscalaProntuario.class)))
                    .thenAnswer(i -> i.getArgument(0));

            EscalaProntuario resultado = escalaProntuarioService.atualizar(id, novosDados);

            Assertions.assertNotNull(resultado);
            Mockito.verify(escalaProntuarioRepository, Mockito.times(1)).save(existente);
            Assertions.assertEquals(1, resultado.getId());
            Assertions.assertEquals(novaData, resultado.getDataResposta());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao tentar atualizar EscalaProntuario inexistente")
        void deveLancarNotFoundAoAtualizar() {
            EscalaProntuario novosDados = criarEscalaProntuarioTeste();

            Mockito.when(escalaProntuarioRepository.findById(99)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> escalaProntuarioService.atualizar(99, novosDados));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar 400 ao atualizar com data da resposta nula")
        void deveLancar400AoAtualizarSemData() {
            EscalaProntuario existente = criarEscalaProntuarioTeste();
            EscalaProntuario novosDados = criarEscalaProntuarioTeste();
            novosDados.setDataResposta(null);

            Mockito.when(escalaProntuarioRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(novosDados.getProntuario()));
            Mockito.when(escalaRepository.findById(1)).thenReturn(Optional.of(novosDados.getEscala()));

            assertStatus(HttpStatus.BAD_REQUEST, () -> escalaProntuarioService.atualizar(1, novosDados));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes do método excluir")
    class Excluir {

        @Test
        @DisplayName("Deve excluir corretamente")
        void deveExcluirComSucesso() {
            Integer id = 1;
            EscalaProntuario existente = criarEscalaProntuarioTeste();

            Mockito.when(escalaProntuarioRepository.findById(id)).thenReturn(Optional.of(existente));

            escalaProntuarioService.excluir(id);

            Mockito.verify(escalaProntuarioRepository, Mockito.times(1)).delete(existente);
            Mockito.verify(escalaProntuarioRepository, Mockito.times(1)).flush();
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao tentar excluir EscalaProntuario inexistente")
        void deveLancarNotFoundAoExcluir() {
            Mockito.when(escalaProntuarioRepository.findById(99)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> escalaProntuarioService.excluir(99));
            Mockito.verify(escalaProntuarioRepository, Mockito.never()).delete(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando existirem registros relacionados")
        void deveLancarConflictAoExcluir() {
            EscalaProntuario existente = criarEscalaProntuarioTeste();

            Mockito.when(escalaProntuarioRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.doThrow(new DataIntegrityViolationException("fk"))
                    .when(escalaProntuarioRepository).flush();

            assertStatus(HttpStatus.CONFLICT, () -> escalaProntuarioService.excluir(1));
        }
    }
}