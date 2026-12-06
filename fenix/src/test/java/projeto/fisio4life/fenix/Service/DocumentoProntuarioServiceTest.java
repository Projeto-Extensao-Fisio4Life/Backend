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
import projeto.fisio4life.fenix.Entity.DocumentoProntuario;
import projeto.fisio4life.fenix.Entity.Prontuario;
import projeto.fisio4life.fenix.Repository.DocumentoProntuarioRepository;
import projeto.fisio4life.fenix.Repository.ProntuarioRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DocumentoProntuarioServiceTest {

    @Mock
    private DocumentoProntuarioRepository documentoProntuarioRepository;

    @Mock
    private ProntuarioRepository prontuarioRepository;

    @InjectMocks
    private DocumentoProntuarioService documentoProntuarioService;

    private DocumentoProntuario criarDocumentoTeste() {
        Prontuario prontuario = new Prontuario();
        prontuario.setId(1);

        DocumentoProntuario d = new DocumentoProntuario();
        d.setId(1);
        d.setProntuario(prontuario);
        d.setNomeArquivo("arquivo.pdf");
        d.setTipoDocumento("PDF");
        d.setS3Key("key");
        d.setUrlDocumento("http://url");
        d.setDataUpload(LocalDateTime.now());
        return d;
    }

    @Nested
    @DisplayName("Testes do método salvar")
    class Salvar {

        @Test
        @DisplayName("Deve salvar documento com sucesso")
        void deveSalvarComSucesso() {
            DocumentoProntuario d = criarDocumentoTeste();

            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(d.getProntuario()));
            Mockito.when(documentoProntuarioRepository.save(d)).thenReturn(d);

            DocumentoProntuario resultado = documentoProntuarioService.salvar(d);

            assertNotNull(resultado);
            assertEquals(1, resultado.getId());
            Mockito.verify(documentoProntuarioRepository, Mockito.times(1)).save(d);
        }
    }

    @Nested
    @DisplayName("Testes do método buscarPorId")
    class BuscarPorId {

        @Test
        @DisplayName("Deve buscar documento por id")
        void deveBuscarPorId() {
            DocumentoProntuario d = criarDocumentoTeste();
            Mockito.when(documentoProntuarioRepository.findById(1)).thenReturn(Optional.of(d));

            DocumentoProntuario resultado = documentoProntuarioService.buscarPorId(1);
            assertEquals(1, resultado.getId());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando inexistente")
        void deveLancarNotFound() {
            Mockito.when(documentoProntuarioRepository.findById(1)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> documentoProntuarioService.buscarPorId(1));
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("DocumentoProntuario não encontrado.", ex.getReason());
        }
    }

    @Nested
    @DisplayName("Testes do método listarTodos")
    class ListarTodos {

        @Test
        @DisplayName("Deve listar todos")
        void deveListarTodos() {
            Mockito.when(documentoProntuarioRepository.findAll()).thenReturn(List.of(criarDocumentoTeste()));

            List<DocumentoProntuario> lista = documentoProntuarioService.listarTodos();

            assertNotNull(lista);
            assertEquals(1, lista.size());
        }
    }

    @Nested
    @DisplayName("Testes do método atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar documento com sucesso")
        void deveAtualizarComSucesso() {
            DocumentoProntuario existente = criarDocumentoTeste();
            DocumentoProntuario entidade = criarDocumentoTeste();
            entidade.setNomeArquivo("novo.pdf");

            Mockito.when(documentoProntuarioRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.of(entidade.getProntuario()));
            Mockito.when(documentoProntuarioRepository.save(existente)).thenReturn(existente);

            DocumentoProntuario resultado = documentoProntuarioService.atualizar(1, entidade);
            assertNotNull(resultado);
            assertEquals("novo.pdf", resultado.getNomeArquivo());
        }
    }

    @Nested
    @DisplayName("Testes do método excluir")
    class Excluir {

        @Test
        @DisplayName("Deve excluir com sucesso")
        void deveExcluirComSucesso() {
            DocumentoProntuario existente = criarDocumentoTeste();
            Mockito.when(documentoProntuarioRepository.findById(1)).thenReturn(Optional.of(existente));

            documentoProntuarioService.excluir(1);

            Mockito.verify(documentoProntuarioRepository, Mockito.times(1)).delete(existente);
            Mockito.verify(documentoProntuarioRepository, Mockito.times(1)).flush();
        }

        @Test
        @DisplayName("Deve lançar CONFLICT ao tentar excluir com integridade referencial")
        void deveLancarConflictAoExcluir() {
            DocumentoProntuario existente = criarDocumentoTeste();
            Mockito.when(documentoProntuarioRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.doThrow(new DataIntegrityViolationException("fk"))
                    .when(documentoProntuarioRepository).delete(existente);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> documentoProntuarioService.excluir(1));
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Testes do método listarPorProntuario")
    class ListarPorProntuario {

        @Test
        @DisplayName("Deve listar documentos por prontuário")
        void deveListarPorProntuario() {
            DocumentoProntuario d = criarDocumentoTeste();
            Mockito.when(prontuarioRepository.existsById(1)).thenReturn(true);
            Mockito.when(documentoProntuarioRepository.buscarPorProntuario(1)).thenReturn(List.of(d));

            List<DocumentoProntuario> lista = documentoProntuarioService.listarPorProntuario(1);
            assertEquals(1, lista.size());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando prontuário inexistente")
        void deveLancarNotFoundQuandoProntuarioNaoExiste() {
            Mockito.when(prontuarioRepository.existsById(1)).thenReturn(false);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> documentoProntuarioService.listarPorProntuario(1));
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("Prontuário não encontrado.", ex.getReason());
        }
    }
}

