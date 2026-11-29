package projeto.fisio4life.fenix.Service;

import jakarta.validation.constraints.AssertTrue;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Dto.bloqueioAgenda.BloqueioAgendaResponseDto;
import projeto.fisio4life.fenix.Entity.*;
import projeto.fisio4life.fenix.Enum.TipoBloqueioEnum;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.BloqueioAgendaRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BloqueioAgendaServiceTest {

    @Mock
    private BloqueioAgendaRepository bloqueioAgendaRepository;

    @Mock
    private FisioterapeutaRepository fisioterapeutaRepository;

    @Mock
    private ClinicaRepository clinicaRepository;

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @InjectMocks
    private BloqueioAgendaService bloqueioAgendaService;

    private BloqueioAgenda criarBloqueioTeste() {
        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setId_fisioterapeuta(1);

        Clinica clinica = new Clinica();
        clinica.setId_clinica(1);

        BloqueioAgenda bloqueio = new BloqueioAgenda();
        bloqueio.setId_bloqueio(1);
        bloqueio.setFisioterapeuta(fisioterapeuta);
        bloqueio.setClinica(clinica);
        bloqueio.setData_inicio(LocalDateTime.of(2026, 12, 10, 8, 0));
        bloqueio.setData_fim(LocalDateTime.of(2026, 12, 10, 12, 0));
        bloqueio.setDia_inteiro(false);
        bloqueio.setTipo_bloqueio(TipoBloqueioEnum.COMPROMISSO);
        return bloqueio;
    }

    @Nested
    @DisplayName("Cenários do método listarTodos()")
    class ListarTodos {

        @Test
        @DisplayName("Deve listar bloqueios de agenda com sucesso")
        void deveListarBloqueiosComSucesso() {

            // Given
            BloqueioAgenda bloqueioAgenda = new BloqueioAgenda();

            List<BloqueioAgenda> bloqueios = List.of(bloqueioAgenda);

            Mockito.when(bloqueioAgendaRepository.findAll())
                    .thenReturn(bloqueios);

            // When
            List<BloqueioAgenda> resultado = bloqueioAgendaService.listarTodos();

            // Then
            Assertions.assertFalse(resultado.isEmpty());

        }

        @Test
        @DisplayName("Deve retornar lista Vazia")
        void deveRetornarListaVazia() {

            // Given
            Mockito.when(bloqueioAgendaRepository.findAll())
                    .thenReturn(List.of());

            // When
            List<BloqueioAgenda> listaVazia = bloqueioAgendaService.listarTodos();

            // Then
            Assertions.assertTrue(listaVazia.isEmpty());
        }

    }

    @Nested
    @DisplayName("Cenários do método listarPorFisioterapeuta(Integer idFisioterapeuta)")
    class ListarPorFisioterapeuta {

        @Test
        @DisplayName("Deve retornar lista de bloqueios do fisioterapeuta Com sucesso")
        void deveRetornarListaDeBloqueiosDoFisioterapeuta() {

            // Given
            Integer id = 1;
            BloqueioAgenda bloqueioAgenda = new BloqueioAgenda();
            List<BloqueioAgenda> bloqueios = List.of(bloqueioAgenda);

            Mockito.when(bloqueioAgendaRepository.findByFisioterapeutaId(id))
                    .thenReturn(bloqueios);

            // When
            List<BloqueioAgenda> resultado = bloqueioAgendaService.listarPorFisioterapeuta(id);

            // Then
            Assertions.assertFalse(resultado.isEmpty());
        }

    }

    @Nested
    @DisplayName("Cenários do método buscarPorId(Integer id)")
    class buscarPorId {

        @Test
        @DisplayName("Deve buscar por id corretamente")
        void deveBuscarPorIdComSucesso() {

            // Given
            Integer id = 1;

            BloqueioAgenda bloqueioAgenda = new BloqueioAgenda();
            bloqueioAgenda.setId_bloqueio(id);

            Optional<BloqueioAgenda> bloqueioAgendaOptional = Optional.of(bloqueioAgenda);

            Mockito.when(bloqueioAgendaRepository.findById(id))
                    .thenReturn(bloqueioAgendaOptional);

            // When
            BloqueioAgenda resultado = bloqueioAgendaService.buscarPorId(id);

            // Then
            Assertions.assertEquals(id, resultado.getId_bloqueio());
            Mockito.verify(bloqueioAgendaRepository, Mockito.times(1)).findById(id);
        }

        @Test
        @DisplayName("Deve validar bloqueio não encontrado")
        void deveLancarExceptionQuandoBloqueioNaoEncontrado() {

            // Given
            Mockito.when(bloqueioAgendaRepository.findById(Mockito.anyInt()))
                    .thenReturn(Optional.empty());

            // When
            ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class,
                    () -> bloqueioAgendaService.buscarPorId(Mockito.anyInt()));

            // Then
            Assertions.assertEquals("BloqueioAgenda não encontrado", exception.getReason());
            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Cenários do método salvar(BloqueioAgenda entidade)")
    class Salvar {

        @Test
        @DisplayName("Deve salvar bloqueio de agenda com sucesso")
        void deveSalvarBloqueioComSucesso() {

            // Given
            BloqueioAgenda bloqueioAgenda = criarBloqueioTeste();

            Mockito.when(fisioterapeutaRepository.findById(1))
                    .thenReturn(Optional.of(bloqueioAgenda.getFisioterapeuta()));

            Mockito.when(clinicaRepository.findById(1))
                    .thenReturn(Optional.of(bloqueioAgenda.getClinica()));

            Mockito.when(bloqueioAgendaRepository.existeConflito(
                            1, 1, bloqueioAgenda.getData_inicio(), bloqueioAgenda.getData_fim(), null))
                    .thenReturn(false);

            Mockito.when(bloqueioAgendaRepository.save(Mockito.any(BloqueioAgenda.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // When
            BloqueioAgenda resultado = bloqueioAgendaService.salvar(bloqueioAgenda);

            // Then
            Assertions.assertNotNull(resultado);
            Assertions.assertAll(
                    () -> Assertions.assertEquals(1, resultado.getId_bloqueio()),
                    () -> Assertions.assertEquals(1, resultado.getFisioterapeuta().getId_fisioterapeuta()),
                    () -> Assertions.assertEquals(1, resultado.getClinica().getId_clinica()),
                    () -> Assertions.assertEquals(TipoBloqueioEnum.COMPROMISSO, resultado.getTipo_bloqueio()),
                    () -> Assertions.assertFalse(resultado.getDia_inteiro())
            );
            Mockito.verify(bloqueioAgendaRepository, Mockito.times(1)).save(bloqueioAgenda);
        }

        @Test
        @DisplayName("Deve forçar clinica nula ao salvar bloqueio do tipo FERIAS")
        void deveForcarClinicaNulaQuandoTipoForFerias() {
            // Given
            BloqueioAgenda bloqueioFerias = criarBloqueioTeste();
            bloqueioFerias.setTipo_bloqueio(TipoBloqueioEnum.FERIAS);

            Mockito.when(fisioterapeutaRepository.findById(1))
                    .thenReturn(Optional.of(bloqueioFerias.getFisioterapeuta()));
            Mockito.when(bloqueioAgendaRepository.existeConflito(
                            1, null, bloqueioFerias.getData_inicio(), bloqueioFerias.getData_fim(), null))
                    .thenReturn(false);
            Mockito.when(bloqueioAgendaRepository.save(Mockito.any(BloqueioAgenda.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // When
            BloqueioAgenda resultado = bloqueioAgendaService.salvar(bloqueioFerias);

            // Then
            Assertions.assertNull(resultado.getClinica());
            Assertions.assertEquals(TipoBloqueioEnum.FERIAS, resultado.getTipo_bloqueio());
        }

        @Test
        @DisplayName("Deve normalizar horários quando diaInteiro for true")
        void deveNormalizarHorariosQuandoDiaInteiroForTrue() {
            // Given
            BloqueioAgenda bloqueioDiaInteiro = criarBloqueioTeste();
            bloqueioDiaInteiro.setDia_inteiro(true);
            bloqueioDiaInteiro.setData_inicio(LocalDateTime.of(2026, 12, 10, 9, 30));
            bloqueioDiaInteiro.setData_fim(LocalDateTime.of(2026, 12, 10, 15, 0));

            LocalDateTime inicioEsperado = LocalDateTime.of(2026, 12, 10, 0, 0, 0);
            LocalDateTime fimEsperado = LocalDateTime.of(2026, 12, 10, 23, 59, 59);

            Mockito.when(fisioterapeutaRepository.findById(1))
                    .thenReturn(Optional.of(bloqueioDiaInteiro.getFisioterapeuta()));
            Mockito.when(clinicaRepository.findById(1))
                    .thenReturn(Optional.of(bloqueioDiaInteiro.getClinica()));
            Mockito.when(bloqueioAgendaRepository.existeConflito(
                            1, 1, inicioEsperado, fimEsperado, null))
                    .thenReturn(false);
            Mockito.when(bloqueioAgendaRepository.save(Mockito.any(BloqueioAgenda.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // When
            BloqueioAgenda resultado = bloqueioAgendaService.salvar(bloqueioDiaInteiro);

            // Then
            Assertions.assertEquals(inicioEsperado, resultado.getData_inicio());
            Assertions.assertEquals(fimEsperado, resultado.getData_fim());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando fisioterapeuta não existir")
        void deveLancarExceptionQuandoFisioterapeutaNaoExistir() {
            // Given
            BloqueioAgenda bloqueio = criarBloqueioTeste();
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.empty());

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.salvar(bloqueio)
            );

            // Then
            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Fisioterapeuta não encontrado", exception.getReason());
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND quando clínica informada não existir")
        void deveLancarExceptionQuandoClinicaNaoExistir() {
            // Given
            BloqueioAgenda bloqueio = criarBloqueioTeste();
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(bloqueio.getFisioterapeuta()));
            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.empty());

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.salvar(bloqueio)
            );

            // Then
            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("Clínica não encontrada", exception.getReason());
        }

        @Test
        @DisplayName("Deve lançar BAD_REQUEST quando dataFim for anterior ou igual a dataInicio")
        void deveLancarExceptionQuandoDataFimAnteriorOuIgualDataInicio() {
            // Given
            BloqueioAgenda bloqueio = criarBloqueioTeste();
            bloqueio.setData_fim(bloqueio.getData_inicio());

            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(bloqueio.getFisioterapeuta()));
            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.of(bloqueio.getClinica()));

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.salvar(bloqueio)
            );

            // Then
            Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
            Assertions.assertEquals("dataFim deve ser posterior a dataInicio", exception.getReason());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT quando houver bloqueio sobreposto")
        void deveLancarExceptionQuandoHouverBloqueioSobreposto() {
            // Given
            BloqueioAgenda bloqueio = criarBloqueioTeste();
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(bloqueio.getFisioterapeuta()));
            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.of(bloqueio.getClinica()));
            Mockito.when(bloqueioAgendaRepository.existeConflito(
                            1, 1, bloqueio.getData_inicio(), bloqueio.getData_fim(), null))
                    .thenReturn(true);

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.salvar(bloqueio)
            );

            // Then
            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
            Assertions.assertEquals("Bloqueio sobreposto existente para este fisioterapeuta no mesmo escopo", exception.getReason());
        }
    }

    @Nested
    @DisplayName("Cenários do método atualizar(Integer id, BloqueioAgenda entidadeAtualizada)")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar bloqueio com sucesso")
        void deveAtualizarBloqueioComSucesso() {
            // Given
            BloqueioAgenda existente = criarBloqueioTeste();
            BloqueioAgenda atualizado = criarBloqueioTeste();
            atualizado.setTipo_bloqueio(TipoBloqueioEnum.FOLGA);

            Mockito.when(bloqueioAgendaRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(atualizado.getFisioterapeuta()));
            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.of(atualizado.getClinica()));
            Mockito.when(bloqueioAgendaRepository.existeConflito(
                            1, 1, atualizado.getData_inicio(), atualizado.getData_fim(), 1))
                    .thenReturn(false);
            Mockito.when(bloqueioAgendaRepository.save(atualizado)).thenReturn(atualizado);

            // When
            BloqueioAgenda resultado = bloqueioAgendaService.atualizar(1, atualizado);

            // Then
            Assertions.assertEquals(TipoBloqueioEnum.FOLGA, resultado.getTipo_bloqueio());
            Mockito.verify(bloqueioAgendaRepository, Mockito.times(1)).save(atualizado);
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao tentar atualizar bloqueio inexistente")
        void deveLancarExceptionQuandoAtualizarInexistente() {
            // Given
            BloqueioAgenda atualizado = criarBloqueioTeste();
            Mockito.when(bloqueioAgendaRepository.findById(99)).thenReturn(Optional.empty());

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.atualizar(99, atualizado)
            );

            // Then
            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("BloqueioAgenda não encontrado para atualização", exception.getReason());
        }

        @Test
        @DisplayName("Deve lançar CONFLICT ao tentar atualizar com sobreposição")
        void deveLancarExceptionQuandoAtualizarComConflito() {
            // Given
            BloqueioAgenda existente = criarBloqueioTeste();
            BloqueioAgenda atualizado = criarBloqueioTeste();

            Mockito.when(bloqueioAgendaRepository.findById(1)).thenReturn(Optional.of(existente));
            Mockito.when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(atualizado.getFisioterapeuta()));
            Mockito.when(clinicaRepository.findById(1)).thenReturn(Optional.of(atualizado.getClinica()));
            Mockito.when(bloqueioAgendaRepository.existeConflito(
                            1, 1, atualizado.getData_inicio(), atualizado.getData_fim(), 1))
                    .thenReturn(true);

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.atualizar(1, atualizado)
            );

            // Then
            Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Cenários do método deletar(Integer id)")
    class Deletar {

        @Test
        @DisplayName("Deve deletar bloqueio com sucesso")
        void deveDeletarBloqueioComSucesso() {
            // Given
            BloqueioAgenda existente = criarBloqueioTeste();
            Mockito.when(bloqueioAgendaRepository.findById(1)).thenReturn(Optional.of(existente));

            // When
            bloqueioAgendaService.deletar(1);

            // Then
            Mockito.verify(bloqueioAgendaRepository, Mockito.times(1)).delete(existente);
        }

        @Test
        @DisplayName("Deve lançar NOT_FOUND ao tentar deletar bloqueio inexistente")
        void deveLancarExceptionQuandoDeletarInexistente() {
            // Given
            Mockito.when(bloqueioAgendaRepository.findById(99)).thenReturn(Optional.empty());

            // When
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> bloqueioAgendaService.deletar(99)
            );

            // Then
            Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
            Assertions.assertEquals("BloqueioAgenda não encontrado para exclusão", exception.getReason());
        }
    }

    @Nested
    @DisplayName("Cenários do método verificarConflitos(BloqueioAgenda entidade)")
    class VerificarConflitos {

        private Agendamento criarAgendamentoFuturo(Integer idClinica, LocalTime inicio, LocalTime fim) {
            Clinica clinica = new Clinica();
            clinica.setId_clinica(idClinica);

            Usuario usuario = new Usuario();
            usuario.setNome("Maria Silva");

            Paciente paciente = new Paciente();
            paciente.setUsuario(usuario);

            Agendamento agendamento = new Agendamento();
            agendamento.setId_agendamento(10);
            agendamento.setData_agendamento(LocalDate.of(2026, 12, 10));
            agendamento.setHora_inicio(inicio);
            agendamento.setHora_fim(fim);
            agendamento.setClinica(clinica);
            agendamento.setPaciente(paciente);
            return agendamento;
        }

        @Test
        @DisplayName("Deve alertar agendamento sobreposto na mesma clínica")
        void deveAlertarAgendamentoSobrepostoNaMesmaClinica() {
            // Given
            BloqueioAgenda bloqueio = criarBloqueioTeste(); // 08:00 às 12:00 na clínica 1
            Agendamento agNaClinica1 = criarAgendamentoFuturo(1, LocalTime.of(9, 0), LocalTime.of(10, 0));
            Agendamento agNaClinica2 = criarAgendamentoFuturo(2, LocalTime.of(9, 0), LocalTime.of(10, 0));

            Mockito.when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
                            1, bloqueio.getData_inicio().toLocalDate()))
                    .thenReturn(List.of(agNaClinica1, agNaClinica2));

            // When
            List<BloqueioAgendaResponseDto.AgendamentoImpactado> alertas = bloqueioAgendaService.verificarConflitos(bloqueio);

            // Then
            Assertions.assertEquals(1, alertas.size());
            Assertions.assertEquals("Maria Silva", alertas.get(0).getNomePaciente());
        }

        @Test
        @DisplayName("Deve alertar agendamento de qualquer clínica quando bloqueio for global")
        void deveAlertarQuandoBloqueioForGlobal() {
            // Given
            BloqueioAgenda bloqueioGlobal = criarBloqueioTeste();
            bloqueioGlobal.setClinica(null);

            Agendamento agOutraClinica = criarAgendamentoFuturo(2, LocalTime.of(10, 0), LocalTime.of(11, 0));
            Agendamento agSemSobreposicao = criarAgendamentoFuturo(1, LocalTime.of(14, 0), LocalTime.of(15, 0));
            Agendamento agAntesDoBloqueio = criarAgendamentoFuturo(1, LocalTime.of(6, 0), LocalTime.of(7, 0));


            Mockito.when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(
                            1, bloqueioGlobal.getData_inicio().toLocalDate()))
                    .thenReturn(List.of(agOutraClinica, agSemSobreposicao, agAntesDoBloqueio));

            // When
            List<BloqueioAgendaResponseDto.AgendamentoImpactado> alertas = bloqueioAgendaService.verificarConflitos(bloqueioGlobal);

            // Then
            Assertions.assertEquals(1, alertas.size());
            Assertions.assertEquals(10, alertas.get(0).getIdAgendamento());
        }
    }







}