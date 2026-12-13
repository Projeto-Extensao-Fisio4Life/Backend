package projeto.fisio4life.fenix.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Paciente;
import projeto.fisio4life.fenix.Entity.Usuario;
import projeto.fisio4life.fenix.Enum.StatusUsuarioEnum;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.PacienteRepository;

import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final UsuarioService usuarioService;

    public PacienteService(PacienteRepository pacienteRepository,
                           FisioterapeutaRepository fisioterapeutaRepository,
                           UsuarioService usuarioService) {
        this.pacienteRepository = pacienteRepository;
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Paciente salvar(Paciente entity) {
        validar(entity, null);
        Usuario usuarioSalvo = usuarioService.salvar(entity.getUsuario());
        entity.setUsuario(usuarioSalvo);
        return pacienteRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorId(Integer id) {
        return pacienteRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    @Transactional
    public Paciente atualizar(Integer id, Paciente entity) {
        Paciente existente = buscarPorId(id);
        validar(entity, id);

        usuarioService.atualizar(existente.getUsuario().getId(), entity.getUsuario());
        existente.setCpf(entity.getCpf());
        existente.setPermiteAtendimentoGrupo(entity.getPermiteAtendimentoGrupo());

        return pacienteRepository.save(existente);
    }

    @Transactional
    public Paciente atualizarResponsavel(Integer id, Integer idFisioterapeutaResponsavel) {
        Paciente existente = buscarPorId(id);

        if (idFisioterapeutaResponsavel == null) {
            existente.setFisioterapeutaResponsavel(null);
            return pacienteRepository.save(existente);
        }

        Fisioterapeuta fisioterapeuta = fisioterapeutaRepository.findById(idFisioterapeutaResponsavel)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fisioterapeuta responsável não encontrado."));

        if (fisioterapeuta.getUsuario() == null
                || fisioterapeuta.getUsuario().getStatusUsuario() != StatusUsuarioEnum.ATIVO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "O fisioterapeuta responsável não está ativo.");
        }

        existente.setFisioterapeutaResponsavel(fisioterapeuta);
        return pacienteRepository.save(existente);
    }

    @Transactional
    public void excluir(Integer id) {
        Paciente existente = buscarPorId(id);
        usuarioService.excluir(existente.getUsuario().getId());
    }

//    @Transactional
//    public void excluir(Integer id) {
//        Paciente existente = buscarPorId(id);
//        try {
//            pacienteRepository.delete(existente);
//            pacienteRepository.flush();
//        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
//            throw new ResponseStatusException(HttpStatus.CONFLICT,
//                    "Não é possível excluir Paciente: existem registros relacionados.", ex);
//        }
//    }

    private void validar(Paciente entity, Integer idAtual) {

        if (pacienteRepository.existeCpfEmOutroPaciente(entity.getCpf(), idAtual))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado para outro paciente.");
    }

}
