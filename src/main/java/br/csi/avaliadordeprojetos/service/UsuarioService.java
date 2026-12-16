package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.infra.exception.ConflitoException;
import br.csi.avaliadordeprojetos.infra.exception.RecursoNaoEncontradoException;
import br.csi.avaliadordeprojetos.infra.exception.RegraNegocioException;
import br.csi.avaliadordeprojetos.model.avaliacao.AvaliacaoRepository;
import br.csi.avaliadordeprojetos.model.usuario.DadosAtualizacaoUsuario;
import br.csi.avaliadordeprojetos.model.usuario.DadosCadastroUsuario;
import br.csi.avaliadordeprojetos.model.usuario.DadosUsuario;
import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import br.csi.avaliadordeprojetos.model.usuario.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository,
                          AvaliacaoRepository avaliacaoRepository,
                          PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.avaliacaoRepository = avaliacaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public DadosUsuario cadastrar(DadosCadastroUsuario dados) {
        String login = dados.login().trim().toLowerCase();
        if (repository.existsByLoginIgnoreCase(login)) {
            throw new ConflitoException("Já existe um usuário com o login " + login);
        }
        // a senha é criptografada com BCrypt ANTES de ser salva
        Usuario usuario = new Usuario(dados.nome(), login, passwordEncoder.encode(dados.senha()), dados.permissao());
        return new DadosUsuario(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<DadosUsuario> listar() {
        return repository.findAll().stream().map(DadosUsuario::new).toList();
    }

    @Transactional(readOnly = true)
    public DadosUsuario buscar(Long id) {
        return new DadosUsuario(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public DadosUsuario buscarPorLogin(String login) {
        return new DadosUsuario(buscarEntidadePorLogin(login));
    }

    @Transactional
    public DadosUsuario atualizar(Long id, DadosAtualizacaoUsuario dados) {
        Usuario usuario = buscarEntidade(id);
        if (dados.nome() != null) {
            usuario.setNome(dados.nome());
        }
        if (dados.senha() != null) {
            usuario.setSenha(passwordEncoder.encode(dados.senha()));
        }
        if (dados.permissao() != null) {
            usuario.setPermissao(dados.permissao());
        }
        return new DadosUsuario(usuario);
    }

    @Transactional
    public void excluir(Long id, String loginDoAdminLogado) {
        Usuario usuario = buscarEntidade(id);
        if (usuario.getLogin().equalsIgnoreCase(loginDoAdminLogado)) {
            throw new RegraNegocioException("Você não pode excluir o seu próprio usuário");
        }
        if (avaliacaoRepository.existsByAvaliadorId(id)) {
            throw new ConflitoException("O usuário já fez avaliações e não pode ser excluído");
        }
        repository.delete(usuario);
    }

    Usuario buscarEntidadePorLogin(String login) {
        return repository.findByLogin(login)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + login + " não encontrado"));
    }

    private Usuario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + id + " não encontrado"));
    }
}
