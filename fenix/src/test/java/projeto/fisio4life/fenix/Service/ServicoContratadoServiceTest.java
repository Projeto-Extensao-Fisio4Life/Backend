package projeto.fisio4life.fenix.Service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Servico;
import projeto.fisio4life.fenix.Entity.ServicoContratado;
import projeto.fisio4life.fenix.Enum.StatusServicoContratadoEnum;
import projeto.fisio4life.fenix.Repository.PacienteRepository;
import projeto.fisio4life.fenix.Repository.ServicoContratadoRepository;
import projeto.fisio4life.fenix.Repository.ServicoRepository;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ServicoContratadoServiceTest {

    @Mock
    private ServicoContratadoRepository repository;

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private ServicoContratadoService servicoContratadoService;

    private ServicoContratado novoContrato(Integer idServico, Integer idPaciente, Integer sessoes) {
        Servico servico = new Servico();
        servico.setId_servico(idServico);
        Paciente paciente = new Paciente();
        paciente.setId_paciente(idPaciente);

        ServicoContratado sc = new ServicoContratado();
        sc.setServico(servico);
        sc.setPaciente(paciente);
        sc.setSessoes_contratadas(sessoes);
        return sc;
    }

    @Test
    void deveSalvarContratoComServicoEPacienteValidos() {
        ServicoContratado sc = novoContrato(5, 2, 10);

        Servico servico = new Servico();
        servico.setId_servico(5);
        servico.setQuantidade_sessoes(10);
        Mockito.when(servicoRepository.findById(5)).thenReturn(Optional.of(servico));

        Paciente paciente = new Paciente();
        paciente.setId_paciente(2);
        Mockito.when(pacienteRepository.findById(2)).thenReturn(Optional.of(paciente));

        Mockito.when(repository.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));

        ServicoContratado salvo = servicoContratadoService.salvar(sc);

        Assertions.assertNotNull(salvo);
        Assertions.assertEquals(10, salvo.getSessoes_contratadas());
        Assertions.assertEquals(0, salvo.getSessoes_utilizadas());
        Assertions.assertEquals(StatusServicoContratadoEnum.EM_ANDAMENTO, salvo.getStatus_servico());
        Assertions.assertNotNull(salvo.getData_hora());
    }

    @Test
    void deveLancarNotFoundQuandoServicoNaoExiste() {
        ServicoContratado sc = novoContrato(99, 2, 10);
        Mockito.when(servicoRepository.findById(99)).thenReturn(Optional.empty());

        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                () -> servicoContratadoService.salvar(sc));

        Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deveLancarNotFoundQuandoPacienteNaoExiste() {
        ServicoContratado sc = novoContrato(5, 99, 10);

        Servico servico = new Servico();
        servico.setId_servico(5);
        Mockito.when(servicoRepository.findById(5)).thenReturn(Optional.of(servico));
        Mockito.when(pacienteRepository.findById(99)).thenReturn(Optional.empty());

        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                () -> servicoContratadoService.salvar(sc));

        Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deveLancarBadRequestQuandoSessoesContratadasInvalido() {
        ServicoContratado sc = novoContrato(5, 2, 0);

        Servico servico = new Servico();
        servico.setId_servico(5);
        Mockito.when(servicoRepository.findById(5)).thenReturn(Optional.of(servico));
        Paciente paciente = new Paciente();
        paciente.setId_paciente(2);
        Mockito.when(pacienteRepository.findById(2)).thenReturn(Optional.of(paciente));

        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                () -> servicoContratadoService.salvar(sc));

        Assertions.assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void deveBuscarParaAtualizacaoQuandoExistir() {
        ServicoContratado sc = new ServicoContratado();
        sc.setId_servico_contratado(1);
        Mockito.when(repository.findByIdForUpdate(1)).thenReturn(Optional.of(sc));

        ServicoContratado resultado = servicoContratadoService.buscarParaAtualizacao(1);

        Assertions.assertEquals(1, resultado.getId_servico_contratado());
    }

    @Test
    void deveLancarNotFoundAoBuscarParaAtualizacaoInexistente() {
        Mockito.when(repository.findByIdForUpdate(99)).thenReturn(Optional.empty());

        ResponseStatusException ex = Assertions.assertThrows(ResponseStatusException.class,
                () -> servicoContratadoService.buscarParaAtualizacao(99));

        Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
