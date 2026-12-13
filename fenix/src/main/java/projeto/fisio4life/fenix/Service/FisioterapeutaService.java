
package projeto.fisio4life.fenix.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import projeto.fisio4life.fenix.Entity.Endereco;
import projeto.fisio4life.fenix.Entity.Fisioterapeuta;
import projeto.fisio4life.fenix.Entity.Usuario;
import projeto.fisio4life.fenix.Repository.AgendaFisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.EnderecoRepository;
import projeto.fisio4life.fenix.Repository.FisioterapeutaRepository;
import projeto.fisio4life.fenix.Repository.UsuarioRepository;

@Service
public class FisioterapeutaService {

    private final FisioterapeutaRepository fisioterapeutaRepository;
    private final AgendaFisioterapeutaRepository agendaFisioterapeutaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnderecoRepository enderecoRepository;
    private final PasswordEncoder passwordEncoder;

    public FisioterapeutaService(FisioterapeutaRepository fisioterapeutaRepository,
                                 AgendaFisioterapeutaRepository agendaFisioterapeutaRepository,
                                 UsuarioRepository usuarioRepository,
                                 EnderecoRepository enderecoRepository,
                                 PasswordEncoder passwordEncoder) {
        this.fisioterapeutaRepository = fisioterapeutaRepository;
        this.agendaFisioterapeutaRepository = agendaFisioterapeutaRepository;
        this.usuarioRepository = usuarioRepository;
        this.enderecoRepository = enderecoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // CADASTRAR
    @Transactional
    public Fisioterapeuta salvar(Fisioterapeuta entity) {

        if (entity == null || entity.getUsuario() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Os dados do fisioterapeuta e do usuário são obrigatórios."
            );
        }

        if (entity.getUsuario().getEndereco() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O endereço do usuário é obrigatório."
            );
        }

        validarDadosFisioterapeuta(entity, null);

        Endereco endereco = enderecoRepository.save(
                entity.getUsuario().getEndereco()
        );

        entity.getUsuario().setEndereco(endereco);
        entity.getUsuario().setSenha(passwordEncoder.encode(entity.getUsuario().getSenha()));
        LocalDateTime data_cadastro = LocalDateTime.now();
        entity.getUsuario().setDataCadastro(data_cadastro);
        Usuario usuario = usuarioRepository.save(entity.getUsuario());

        entity.setUsuario(usuario);

        return fisioterapeutaRepository.save(entity);
    }

    // BUSCAR POR ID
    @Transactional(readOnly = true)
    public Fisioterapeuta buscarPorId(Integer id) {

        return fisioterapeutaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fisioterapeuta não encontrado."
                ));
    }

    // LISTAR TODOS
    @Transactional(readOnly = true)
    public List<Fisioterapeuta> listarTodos() {

        return fisioterapeutaRepository.findAll();
    }

    // LISTAR COM FILTROS OPCIONAIS (clínica e nome)
    @Transactional(readOnly = true)
    public List<Fisioterapeuta> listarTodos(Integer idClinica, String nome) {
        List<Fisioterapeuta> base = idClinica == null
                ? fisioterapeutaRepository.findAll()
                : agendaFisioterapeutaRepository.findFisioterapeutasByClinicaId(idClinica);

        if (nome == null || nome.isBlank()) {
            return base;
        }

        String termo = nome.trim().toLowerCase();
        return base.stream()
                .filter(f -> f.getUsuario() != null
                        && f.getUsuario().getNome() != null
                        && f.getUsuario().getNome().toLowerCase().contains(termo))
                .toList();
    }

    // ATUALIZAR
    @Transactional
    public Fisioterapeuta atualizar(Integer id, Fisioterapeuta entity) {

        if (entity == null || entity.getUsuario() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Os dados do fisioterapeuta e do usuário são obrigatórios."
            );
        }

        // Buscar fisioterapeuta existente
        Fisioterapeuta existente = buscarPorId(id);

        // Validar os dados do fisioterapeuta
        validarDadosFisioterapeuta(entity, id);

        // Buscar usuário diretamente no método
        Integer idUsuario = entity.getUsuario().getId();

        if (idUsuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "idUsuario é obrigatório para atualização."
            );
        }

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        // Verificar se o usuário já pertence a outro fisioterapeuta
        if (fisioterapeutaRepository.existeOutroFisioterapeutaParaUsuario(
                idUsuario, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O usuário já está vinculado a outro fisioterapeuta."
            );
        }

        // Atualizar os dados
        existente.setCrefito(entity.getCrefito());
        existente.setEspecialidade(entity.getEspecialidade());
        existente.setCnpj(entity.getCnpj());
        existente.setUsuario(usuario);

        return fisioterapeutaRepository.save(existente);
    }

    // EXCLUIR
    @Transactional
    public void excluir(Integer id) {

        Fisioterapeuta existente = buscarPorId(id);

        try {
            fisioterapeutaRepository.delete(existente);
            fisioterapeutaRepository.flush();

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível excluir o fisioterapeuta: existem registros relacionados.",
                    ex
            );
        }
    }

    // VALIDAR DADOS DO FISIOTERAPEUTA
    private void validarDadosFisioterapeuta(
            Fisioterapeuta entity,
            Integer idAtual) {

        validarTexto(entity.getCrefito(), "CREFITO", 10);
        validarTexto(entity.getEspecialidade(), "Especialidade", 45);

        if (entity.getCnpj() == null ||
                !entity.getCnpj().matches("\\d{14}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CNPJ deve conter exatamente 14 dígitos."
            );
        }

        // Verificar CREFITO duplicado
        if (fisioterapeutaRepository.existeCrefitoEmOutro(
                entity.getCrefito(), idAtual)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CREFITO já cadastrado."
            );
        }

        // Verificar CNPJ duplicado
        if (fisioterapeutaRepository.existeCnpjEmOutro(
                entity.getCnpj(), idAtual)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CNPJ já cadastrado para outro fisioterapeuta."
            );
        }
    }

    // VALIDAR TEXTO
    private void validarTexto(String valor, String campo, int max) {

        if (valor == null || valor.isBlank() || valor.length() > max) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    campo + " é obrigatório e deve ter até "
                            + max + " caracteres."
            );
        }
    }
}
