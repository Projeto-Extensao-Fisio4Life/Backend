package projeto.fisio4life.fenix.Service;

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
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Prontuario;
import projeto.fisio4life.fenix.Repository.PacienteRepository;
import projeto.fisio4life.fenix.Repository.ProntuarioRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProntuarioServiceTest {

    @Mock
    private ProntuarioRepository prontuarioRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private ProntuarioService prontuarioService;

    private Prontuario criarProntuarioTeste() {
        Paciente paciente = new Paciente();
        paciente.setId(1);

        Prontuario p = new Prontuario();
        p.setId(1);
        p.setPaciente(paciente);
        p.setStatusProntuario("ABERTO");
        p.setObservacaoInicial("Obs");
        return p;
    }

    @Nested
    @DisplayName("Testes do método salvar")
    class Salvar {

        @Test
        @DisplayName("Deve salvar prontuário com sucesso")
        void deveSalvarComSucesso() {
            Prontuario p = criarProntuarioTeste();

            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.of(p.getPaciente()));
            Mockito.when(prontuarioRepository.existeOutroProntuarioDoPaciente(1, null)).thenReturn(false);
            Mockito.when(prontuarioRepository.save(p)).thenReturn(p);

            Prontuario resultado = prontuarioService.salvar(p);

            assertNotNull(resultado);
            assertEquals(1, resultado.getId());
            Mockito.verify(prontuarioRepository, Mockito.times(1)).save(p);
        }
    }

    @Nested
    @DisplayName("Testes do método buscarPorId")
    class BuscarPorId {

        @Test
        @DisplayName("Deve buscar prontuário por id")
        void deveBuscarPorId() {
            Prontuario p = criarProntuarioTeste();
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(p));

            Prontuario resultado = prontuarioService.buscarPorId(1);

            assertEquals(1, resultado.getId());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando inexistente")
        void deveLancarNotFound() {
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> prontuarioService.buscarPorId(1));
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("Prontuario não encontrado.", ex.getReason());
        }
    }

    @Nested
    @DisplayName("Testes do método listarTodos")
    class ListarTodos {

        @Test
        @DisplayName("Deve listar todos")
        void deveListarTodos() {
            Mockito.when(prontuarioRepository.findAll()).thenReturn(List.of(criarProntuarioTeste()));

            List<Prontuario> lista = prontuarioService.listarTodos();

            assertNotNull(lista);
            assertEquals(1, lista.size());
        }
    }

    @Nested
    @DisplayName("Testes do método atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar prontuário com sucesso")
        void deveAtualizarComSucesso() {
            Prontuario existente = criarProntuarioTeste();
            Prontuario entidade = criarProntuarioTeste();
            entidade.setStatusProntuario("FECHADO");

            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(pacienteRepository.findById(1)).thenReturn(Optional.of(entidade.getPaciente()));
            Mockito.when(prontuarioRepository.save(existente)).thenReturn(existente);

            Prontuario resultado = prontuarioService.atualizar(1, entidade);

            assertNotNull(resultado);
            assertEquals("FECHADO", resultado.getStatusProntuario());
        }
    }

    @Nested
    @DisplayName("Testes do método excluir")
    class Excluir {

        @Test
        @DisplayName("Deve excluir com sucesso")
        void deveExcluirComSucesso() {
            Prontuario existente = criarProntuarioTeste();
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(existente));

            prontuarioService.excluir(1);

            Mockito.verify(prontuarioRepository, Mockito.times(1)).delete(existente);
            Mockito.verify(prontuarioRepository, Mockito.times(1)).flush();
        }

        @Test
        @DisplayName("Deve lançar CONFLICT ao tentar excluir com integridade referencial")
        void deveLancarConflictAoExcluir() {
            Prontuario existente = criarProntuarioTeste();
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.doThrow(new DataIntegrityViolationException("fk"))
                    .when(prontuarioRepository).delete(existente);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> prontuarioService.excluir(1));
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        }
    }
}

