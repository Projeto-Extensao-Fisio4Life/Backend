package projeto.fisio4life.fenix.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.AgendaFisioterapeuta;
import projeto.fisio4life.fenix.Entity.Agendamento;
import projeto.fisio4life.fenix.Entity.Clinica;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Enum.TipoRegraAgendaFisioterapeutaEnum;
import projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaResponseDto.AgendamentoImpactado;
import projeto.fisio4life.fenix.Repository.AgendaFisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.AgendamentoRepository;
import projeto.fisio4life.fenix.Repository.ClinicaRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AgendaFisioterapeutaServiceTest {

    @Mock
    private AgendaFisioterapeutaRepository repository;
    @Mock
    private AgendamentoRepository agendamentoRepository;
    @Mock
    private FisioterapeutaRepository fisioterapeutaRepository;
    @Mock
    private ClinicaRepository clinicaRepository;

    @InjectMocks
    private AgendaFisioterapeutaService service;

    @Nested
    @DisplayName("ListarTodos")
    class ListarTodos {
        @Test
        void deveListarTodosRetornandoListaVazia() {
            // Given
            when(repository.findAll()).thenReturn(new ArrayList<>());

            // When
            var result = service.listarTodos();

            // Then
            assertNotNull(result);
            verify(repository).findAll();
        }
    }

    @Nested
    @DisplayName("BuscarPorId")
    class BuscarPorId {
        @Test
        void deveRetornarEntidadeQuandoIdExistir() {
            // Given
            var entidade = new AgendaFisioterapeuta();
            when(repository.findById(1)).thenReturn(Optional.of(entidade));

            // When
            var result = service.buscarPorId(1);

            // Then
            assertEquals(entidade, result);
            verify(repository).findById(1);
        }

        @Test
        void deveRetornar404QuandoIdNaoExistir() {
            // Given
            when(repository.findById(99)).thenReturn(Optional.empty());

            // When
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.buscarPorId(99));

            // Then
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("AgendaFisioterapeuta não encontrada", ex.getReason());
        }
    }

    @Nested
    @DisplayName("Salvar")
    class Salvar {

        private AgendaFisioterapeuta baseAgenda() {
            var fisioterapeuta = new Fisioterapeuta();
            fisioterapeuta.setId_fisioterapeuta(1);
            var clinica = new Clinica();
            clinica.setId_clinica(1);

            var agenda = new AgendaFisioterapeuta();
            agenda.setFisioterapeuta(fisioterapeuta);
            agenda.setClinica(clinica);
            agenda.setHoraInicio(LocalTime.of(8,0));
            agenda.setHoraFim(LocalTime.of(9,0));
            return agenda;
        }

        @Test
        void deveSalvarEntidadeValida() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(1);

            when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(entidade.getFisioterapeuta()));
            when(clinicaRepository.findById(1)).thenReturn(Optional.of(entidade.getClinica()));
            when(repository.findByFisioterapeutaId_fisioterapeuta(1)).thenReturn(new ArrayList<>());
            when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

            // When
            var result = service.salvar(entidade);

            // Then
            assertEquals(entidade, result);
            verify(repository).save(entidade);
        }

        @Test
        void deveLancarExceptionQuandoDeslocamentoEntreClinicasMenorQue60Minutos() {
            // Given
            LocalDate dataFutura = LocalDate.now().plusDays(1);

            AgendaFisioterapeuta nova = baseAgenda();
            nova.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            nova.setDataAgenda(dataFutura);
            // ajuste para provocar overlap e falha de deslocamento
            nova.setHoraInicio(LocalTime.of(8,30));
            nova.setHoraFim(LocalTime.of(9,30));

            Clinica outraClinica = new Clinica();
            outraClinica.setId_clinica(2);

            AgendaFisioterapeuta existente = baseAgenda();
            existente.setId_agenda_fisioterapeuta(10);
            existente.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            existente.setDataAgenda(dataFutura);
            existente.setHoraInicio(LocalTime.of(8,0));
            existente.setHoraFim(LocalTime.of(9,0));
            existente.setClinica(outraClinica);

            when(repository.findByFisioterapeutaId_fisioterapeuta(1)).thenReturn(List.of(existente));
            when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(nova));

            // Then
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            assertEquals("Intervalo mínimo de 60 minutos entre atendimentos em clínicas diferentes não respeitado", ex.getReason());
        }

        @Test
        void deveLancarBadRequestQuandoHoraInicioMaiorQueHoraFim() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(2);
            entidade.setHoraInicio(LocalTime.of(9,0));
            entidade.setHoraFim(LocalTime.of(8,0));

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            assertEquals("Hora início deve ser anterior à hora fim", ex.getReason());
        }

        @Test
        void deveLancarBadRequestQuandoMinutosInvalidos() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(2);
            entidade.setHoraInicio(LocalTime.of(8,15));
            entidade.setHoraFim(LocalTime.of(9,15));

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            assertEquals("Hora início e fim devem terminar em :00 ou :30", ex.getReason());
        }

        @Test
        void deveLancarNotFoundQuandoFisioterapeutaNaoExistirNoRepo() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(1);

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.empty());
            when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("Fisioterapeuta não encontrado", ex.getReason());
        }

        @Test
        void deveLancarNotFoundQuandoClinicaNaoExistirNoRepo() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(1);

            when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            when(clinicaRepository.findById(1)).thenReturn(Optional.empty());

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("Clínica não encontrada", ex.getReason());
        }

        @Test
        void deveLancarBadRequestQuandoSemanalTiverDataAgendaPreenchida() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(1);
            entidade.setDataAgenda(LocalDate.now().plusDays(1));

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            assertEquals("Para SEMANAL, dataAgenda deve ser nula", ex.getReason());
        }

        @Test
        void deveLancarBadRequestQuandoSemanalDiaSemanaInvalido() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            entidade.setDiaSemana(0);

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            assertEquals("Para SEMANAL, diaSemana deve estar entre 1 e 7", ex.getReason());
        }

        @Test
        void deveLancarBadRequestQuandoSUBSTITUIRSemDataAgenda() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            entidade.setDataAgenda(null);

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            assertEquals("Para SUBSTITUIR, dataAgenda é obrigatória", ex.getReason());
        }

        @Test
        void deveLancarBadRequestQuandoSUBSTITUIRComDataNoPassado() {
            // Given
            var entidade = baseAgenda();
            entidade.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            entidade.setDataAgenda(LocalDate.now().minusDays(1));

            lenient().when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            lenient().when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(entidade));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            assertEquals("dataAgenda deve ser hoje ou data futura", ex.getReason());
        }

        @Test
        void deveLancarConflictQuandoSobreposicaoNaMesmaClinica() {
            // Given
            LocalDate dataFutura = LocalDate.now().plusDays(2);
            AgendaFisioterapeuta nova = baseAgenda();
            nova.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            nova.setDataAgenda(dataFutura);
            nova.setHoraInicio(LocalTime.of(8,30));
            nova.setHoraFim(LocalTime.of(9,30));

            AgendaFisioterapeuta existente = baseAgenda();
            existente.setId_agenda_fisioterapeuta(3);
            existente.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            existente.setDataAgenda(dataFutura);
            existente.setHoraInicio(LocalTime.of(8,0));
            existente.setHoraFim(LocalTime.of(9,0));

            when(repository.findByFisioterapeutaId_fisioterapeuta(1)).thenReturn(List.of(existente));
            when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));

            // When / Then
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.salvar(nova));
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            assertEquals("Sobreposição de horários para fisioterapeuta na mesma clínica", ex.getReason());
        }
    }

    @Nested
    @DisplayName("Atualizar")
    class Atualizar {
        @Test
        void deveRetornar404AoAtualizarInexistente() {
            // Given
            when(repository.findById(99)).thenReturn(Optional.empty());
            var entidade = new AgendaFisioterapeuta();

            // When
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.atualizar(99, entidade));

            // Then
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("AgendaFisioterapeuta não encontrada para atualização", ex.getReason());
        }

        @Test
        void deveAtualizarQuandoSemConflitosIgnorandoProprioRegistro() {
            // Given
            var existente = new AgendaFisioterapeuta();
            existente.setId_agenda_fisioterapeuta(50);
            existente.setFisioterapeuta(new Fisioterapeuta());
            existente.getFisioterapeuta().setId_fisioterapeuta(1);
            existente.setClinica(new Clinica());
            existente.getClinica().setId_clinica(1);
            existente.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            existente.setDataAgenda(LocalDate.now().plusDays(2));
            existente.setHoraInicio(LocalTime.of(8,0));
            existente.setHoraFim(LocalTime.of(9,0));

            var atualizada = new AgendaFisioterapeuta();
            atualizada.setFisioterapeuta(existente.getFisioterapeuta());
            atualizada.setClinica(existente.getClinica());
            atualizada.setTipoRegra(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            atualizada.setDataAgenda(existente.getDataAgenda());
            atualizada.setHoraInicio(LocalTime.of(8,0));
            atualizada.setHoraFim(LocalTime.of(9,0));

            when(repository.findById(50)).thenReturn(Optional.of(existente));
            when(repository.findByFisioterapeutaId_fisioterapeuta(1)).thenReturn(List.of(existente));
            when(fisioterapeutaRepository.findById(1)).thenReturn(Optional.of(new Fisioterapeuta()));
            when(clinicaRepository.findById(1)).thenReturn(Optional.of(new Clinica()));
            when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

            // When
            var result = service.atualizar(50, atualizada);

            // Then
            assertNotNull(result);
            verify(repository).save(atualizada);
        }
    }

    @Nested
    @DisplayName("Deletar")
    class Deletar {
        @Test
        void deveDeletarQuandoExistir() {
            // Given
            var entidade = new AgendaFisioterapeuta();
            entidade.setId_agenda_fisioterapeuta(1);
            when(repository.findById(1)).thenReturn(Optional.of(entidade));
            doNothing().when(repository).delete(entidade);

            // When
            service.deletar(1);

            // Then
            verify(repository).delete(entidade);
        }

        @Test
        void deveRetornar404AoDeletarInexistente() {
            // Given
            when(repository.findById(99)).thenReturn(Optional.empty());

            // When
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.deletar(99));

            // Then
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            assertEquals("AgendaFisioterapeuta não encontrada para exclusão", ex.getReason());
        }
    }

    @Nested
    @DisplayName("VerificarConflitos")
    class VerificarConflitos {

        private AgendaFisioterapeuta baseAgenda(TipoRegraAgendaFisioterapeutaEnum tipo) {
            var fisioterapeuta = new Fisioterapeuta();
            fisioterapeuta.setId_fisioterapeuta(1);
            var clinica = new Clinica();
            clinica.setId_clinica(1);

            var agenda = new AgendaFisioterapeuta();
            agenda.setFisioterapeuta(fisioterapeuta);
            agenda.setClinica(clinica);
            agenda.setHoraInicio(LocalTime.of(8,0));
            agenda.setHoraFim(LocalTime.of(9,0));
            agenda.setTipoRegra(tipo);
            return agenda;
        }

        private Agendamento criarAgendamento(LocalDate data, String horaInicio, String horaFim, int idClinica) {
            var agendamento = new Agendamento();
            agendamento.setId_agendamento(1);
            agendamento.setData_agendamento(data);
            agendamento.setHora_inicio(LocalTime.of(Integer.parseInt(horaInicio.split(":")[0]), Integer.parseInt(horaInicio.split(":")[1])));
            agendamento.setHora_fim(LocalTime.of(Integer.parseInt(horaFim.split(":")[0]), Integer.parseInt(horaFim.split(":")[1])));

            var clinica = new Clinica();
            clinica.setId_clinica(idClinica);
            agendamento.setClinica(clinica);

            var fisioterapeuta = new Fisioterapeuta();
            fisioterapeuta.setId_fisioterapeuta(1);
            agendamento.setFisioterapeuta(fisioterapeuta);

            return agendamento;
        }

        @Test
        void deveIdentificarConflitoEmSubstituir() {
            // Given
            var agenda = baseAgenda(TipoRegraAgendaFisioterapeutaEnum.SUBSTITUIR);
            agenda.setDataAgenda(LocalDate.now().plusDays(1));

            var agendamento = criarAgendamento(agenda.getDataAgenda(), "08:30", "09:30", 1);
            when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(1, LocalDate.now())).thenReturn(List.of(agendamento));

            // When
            List<AgendamentoImpactado> conflitos = service.verificarConflitos(agenda, null);

            // Then
            assertFalse(conflitos.isEmpty());
            assertEquals(1, conflitos.size());
            assertEquals(agendamento.getId_agendamento(), conflitos.get(0).getIdAgendamento());
        }

        @Test
        void deveIdentificarConflitoParaSemanalEsubstituirQuandoAgendamentoForaIntervalo() {
            // Given
            LocalDate dataAg = LocalDate.now().plusDays(1);
            var agendaSemanal = baseAgenda(TipoRegraAgendaFisioterapeutaEnum.SEMANAL);
            int diaSemanaAg = (dataAg.getDayOfWeek().getValue() % 7) + 1;
            agendaSemanal.setDiaSemana(diaSemanaAg);

            var agendamento = criarAgendamento(dataAg, "07:30", "10:00", 1);
            when(agendamentoRepository.findByFisioterapeutaId_fisioterapeutaAndDataAgendamentoGreaterThanEqual(1, LocalDate.now())).thenReturn(List.of(agendamento));

            // When
            List<AgendamentoImpactado> conflitos = service.verificarConflitos(agendaSemanal, null);

            // Then
            assertFalse(conflitos.isEmpty());
        }
    }
}
