package projeto.fisio4life.fenix.Service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Evolucao;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Prontuario;
import projeto.fisio4life.fenix.Entity.Sessao;
import projeto.fisio4life.fenix.Repository.EvolucaoRepository;
import projeto.fisio4life.fenix.Repository.ProntuarioRepository;
import projeto.fisio4life.fenix.Repository.SessaoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class EvolucaoServiceTest {

    @Mock
    private EvolucaoRepository evolucaoRepository;

    @Mock
    private ProntuarioRepository prontuarioRepository;

    @Mock
    private SessaoRepository sessaoRepository;

    @InjectMocks
    private EvolucaoService evolucaoService;

    private Evolucao criarEvolucaoTeste() {
        Paciente paciente = new Paciente();
        paciente.setId(1);

        Agendamento agendamento = new Agendamento();
        agendamento.setPaciente(paciente);

        Sessao sessao = new Sessao();
        sessao.setId(1);
        sessao.setAgendamento(agendamento);

        Prontuario prontuario = new Prontuario();
        prontuario.setId(1);
        prontuario.setPaciente(paciente);

        Evolucao evolucao = new Evolucao();
        evolucao.setIdEvolucao(1);
        evolucao.setSessao(sessao);
        evolucao.setProntuario(prontuario);
        evolucao.setDataEvolucao(LocalDateTime.now());
        evolucao.setConduta("Alongamento e fortalecimento");
        evolucao.setAvaliacao("Boa evolução");
        evolucao.setObservacao("Sem intercorrências");

        return evolucao;
    }


    private void stubarRelacionamentos(Evolucao e) {
        Mockito.when(sessaoRepository.findById(e.getSessao().getId())).thenReturn(Optional.of(e.getSessao()));
        Mockito.when(prontuarioRepository.findById(e.getProntuario().getId())).thenReturn(Optional.of(e.getProntuario()));
    }

    private void assertStatus(HttpStatus esperado, Executable executable) {
        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class, executable);
        Assertions.assertEquals(esperado, ex.getStatusCode());
    }

    @Nested
    @DisplayName("Testes do método salvar")
    class Salvar {

        @Test
        @DisplayName("Deve salvar corretamente")
        void deveSalvarCorretamente() {
            Evolucao entity = criarEvolucaoTeste();
            stubarRelacionamentos(entity);
            Mockito.when(evolucaoRepository.save(Mockito.any(Evolucao.class))).thenAnswer(i -> i.getArgument(0));

            Evolucao resultado = evolucaoService.salvar(entity);

            Mockito.verify(evolucaoRepository, Mockito.times(1)).save(entity);
            Assertions.assertEquals(1, resultado.getIdEvolucao());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a entidade for nula")
        void deveRetornar400QuandoNulo() {
            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(null));
            Mockito.verifyNoInteractions(evolucaoRepository, sessaoRepository, prontuarioRepository);
        }

        @Test
        @DisplayName("Deve retornar 400 quando a sessão for nula")
        void deveRetornar400QuandoSessaoNula() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setSessao(null);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a sessão não tiver id")
        void deveRetornar400QuandoSessaoSemId() {
            Evolucao entity = criarEvolucaoTeste();
            entity.getSessao().setId(null);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 404 quando a sessão não existir")
        void deveRetornar404QuandoSessaoNaoExiste() {
            Evolucao entity = criarEvolucaoTeste();
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando o prontuário for nulo")
        void deveRetornar400QuandoProntuarioNulo() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setProntuario(null);
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(entity.getSessao()));

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando o prontuário não tiver id")
        void deveRetornar400QuandoProntuarioSemId() {
            Evolucao entity = criarEvolucaoTeste();
            entity.getProntuario().setId(null);
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(entity.getSessao()));

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 404 quando o prontuário não existir")
        void deveRetornar404QuandoProntuarioNaoExiste() {
            Evolucao entity = criarEvolucaoTeste();
            Mockito.when(sessaoRepository.findById(1)).thenReturn(Optional.of(entity.getSessao()));
            Mockito.when(prontuarioRepository.findById(1)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando sessão e prontuário forem de pacientes diferentes")
        void deveRetornar400QuandoPacientesDiferentes() {
            Evolucao entity = criarEvolucaoTeste();
            Paciente outro = new Paciente();
            outro.setId(2);
            entity.getProntuario().setPaciente(outro);
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a data da evolução for nula")
        void deveRetornar400QuandoDataNula() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setDataEvolucao(null);
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a conduta for nula")
        void deveRetornar400QuandoCondutaNula() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setConduta(null);
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a conduta for vazia")
        void deveRetornar400QuandoCondutaVazia() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setConduta("   ");
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a conduta ultrapassar 255 caracteres")
        void deveRetornar400QuandoCondutaMuitoLonga() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setConduta("a".repeat(256));
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve aceitar conduta com exatamente 255 caracteres")
        void deveAceitarCondutaCom255Caracteres() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setConduta("a".repeat(255));
            stubarRelacionamentos(entity);
            Mockito.when(evolucaoRepository.save(Mockito.any(Evolucao.class))).thenAnswer(i -> i.getArgument(0));

            Evolucao resultado = evolucaoService.salvar(entity);

            Assertions.assertEquals(255, resultado.getConduta().length());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a avaliação for nula")
        void deveRetornar400QuandoAvaliacaoNula() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setAvaliacao(null);
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a avaliação ultrapassar 255 caracteres")
        void deveRetornar400QuandoAvaliacaoMuitoLonga() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setAvaliacao("a".repeat(256));
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a observação for nula")
        void deveRetornar400QuandoObservacaoNula() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setObservacao(null);
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve retornar 400 quando a observação ultrapassar 255 caracteres")
        void deveRetornar400QuandoObservacaoMuitoLonga() {
            Evolucao entity = criarEvolucaoTeste();
            entity.setObservacao("a".repeat(256));
            stubarRelacionamentos(entity);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.salvar(entity));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes do método buscarPorId")
    class BuscarPorId {

        @Test
        @DisplayName("Deve buscar corretamente por ID")
        void deveBuscarPorId() {
            Evolucao entity = criarEvolucaoTeste();
            Mockito.when(evolucaoRepository.findById(1)).thenReturn(Optional.of(entity));

            Evolucao resultado = evolucaoService.buscarPorId(1);

            Assertions.assertEquals(1, resultado.getIdEvolucao());
        }

        @Test
        @DisplayName("Deve retornar 404 quando a evolução não existir")
        void deveRetornar404() {
            Mockito.when(evolucaoRepository.findById(99)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.buscarPorId(99));
        }
    }

    @Nested
    @DisplayName("Testes do método listarTodos")
    class ListarTodos {

        @Test
        @DisplayName("Deve listar todas as evoluções")
        void deveListarTodos() {
            Mockito.when(evolucaoRepository.findAll()).thenReturn(List.of(criarEvolucaoTeste()));

            List<Evolucao> resultado = evolucaoService.listarTodos();

            Assertions.assertNotNull(resultado);
            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia")
        void deveRetornarListaVazia() {
            Mockito.when(evolucaoRepository.findAll()).thenReturn(List.of());

            List<Evolucao> resultado = evolucaoService.listarTodos();

            Assertions.assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes do método atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar corretamente")
        void deveAtualizarCorretamente() {
            Evolucao existente = criarEvolucaoTeste();

            Evolucao novosDados = criarEvolucaoTeste();
            LocalDateTime novaData = LocalDateTime.now().plusDays(1);
            novosDados.setDataEvolucao(novaData);
            novosDados.setConduta("Nova conduta");
            novosDados.setAvaliacao("Nova avaliação");
            novosDados.setObservacao("Nova observação");

            Mockito.when(evolucaoRepository.findById(1)).thenReturn(Optional.of(existente));
            stubarRelacionamentos(novosDados);
            Mockito.when(evolucaoRepository.save(Mockito.any(Evolucao.class))).thenAnswer(i -> i.getArgument(0));

            Evolucao resultado = evolucaoService.atualizar(1, novosDados);

            Mockito.verify(evolucaoRepository, Mockito.times(1)).save(existente);
            Assertions.assertEquals(1, resultado.getIdEvolucao());
            Assertions.assertEquals(novaData, resultado.getDataEvolucao());
            Assertions.assertEquals("Nova conduta", resultado.getConduta());
            Assertions.assertEquals("Nova avaliação", resultado.getAvaliacao());
            Assertions.assertEquals("Nova observação", resultado.getObservacao());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao atualizar evolução inexistente")
        void deveLancarNotFoundAoAtualizar() {
            Evolucao novosDados = criarEvolucaoTeste();
            Mockito.when(evolucaoRepository.findById(99)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.atualizar(99, novosDados));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar 400 ao atualizar com dados inválidos")
        void deveLancar400AoAtualizarComDadosInvalidos() {
            Evolucao existente = criarEvolucaoTeste();
            Evolucao novosDados = criarEvolucaoTeste();
            novosDados.setConduta(null);

            Mockito.when(evolucaoRepository.findById(1)).thenReturn(Optional.of(existente));
            stubarRelacionamentos(novosDados);

            assertStatus(HttpStatus.BAD_REQUEST, () -> evolucaoService.atualizar(1, novosDados));
            Mockito.verify(evolucaoRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes do método excluir")
    class Excluir {

        @Test
        @DisplayName("Deve excluir corretamente")
        void deveExcluirComSucesso() {
            Evolucao existente = criarEvolucaoTeste();
            Mockito.when(evolucaoRepository.findById(1)).thenReturn(Optional.of(existente));

            evolucaoService.excluir(1);

            Mockito.verify(evolucaoRepository, Mockito.times(1)).delete(existente);
            Mockito.verify(evolucaoRepository, Mockito.times(1)).flush();
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao excluir evolução inexistente")
        void deveLancarNotFoundAoExcluir() {
            Mockito.when(evolucaoRepository.findById(99)).thenReturn(Optional.empty());

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.excluir(99));
            Mockito.verify(evolucaoRepository, Mockito.never()).delete(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando existirem registros relacionados")
        void deveLancarConflictAoExcluir() {
            Evolucao existente = criarEvolucaoTeste();
            Mockito.when(evolucaoRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.doThrow(new DataIntegrityViolationException("fk")).when(evolucaoRepository).flush();

            assertStatus(HttpStatus.CONFLICT, () -> evolucaoService.excluir(1));
        }
    }

    @Nested
    @DisplayName("Testes do método listarPorSessao")
    class ListarPorSessao {

        @Test
        @DisplayName("Deve listar por sessão")
        void deveListarPorSessao() {
            Mockito.when(sessaoRepository.existsById(1)).thenReturn(true);
            Mockito.when(evolucaoRepository.buscarPorSessao(1)).thenReturn(List.of(criarEvolucaoTeste()));

            List<Evolucao> resultado = evolucaoService.listarPorSessao(1);

            Mockito.verify(sessaoRepository, Mockito.times(1)).existsById(1);
            Mockito.verify(evolucaoRepository, Mockito.times(1)).buscarPorSessao(1);
            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar 404 quando a sessão não existir")
        void deveRetornar404QuandoSessaoNaoExiste() {
            Mockito.when(sessaoRepository.existsById(99)).thenReturn(false);

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.listarPorSessao(99));
            Mockito.verify(evolucaoRepository, Mockito.never()).buscarPorSessao(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes do método listarPorProntuario")
    class ListarPorProntuario {

        @Test
        @DisplayName("Deve listar por prontuário")
        void deveListarPorProntuario() {
            Mockito.when(prontuarioRepository.existsById(1)).thenReturn(true);
            Mockito.when(evolucaoRepository.buscarPorProntuario(1)).thenReturn(List.of(criarEvolucaoTeste()));

            List<Evolucao> resultado = evolucaoService.listarPorProntuario(1);

            Mockito.verify(prontuarioRepository, Mockito.times(1)).existsById(1);
            Mockito.verify(evolucaoRepository, Mockito.times(1)).buscarPorProntuario(1);
            Assertions.assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar 404 quando o prontuário não existir")
        void deveRetornar404QuandoProntuarioNaoExiste() {
            Mockito.when(prontuarioRepository.existsById(99)).thenReturn(false);

            assertStatus(HttpStatus.NOT_FOUND, () -> evolucaoService.listarPorProntuario(99));
            Mockito.verify(evolucaoRepository, Mockito.never()).buscarPorProntuario(Mockito.any());
        }
    }
}