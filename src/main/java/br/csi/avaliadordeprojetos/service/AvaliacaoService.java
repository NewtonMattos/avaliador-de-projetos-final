package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.infra.exception.AcessoNegadoException;
import br.csi.avaliadordeprojetos.infra.exception.ConflitoException;
import br.csi.avaliadordeprojetos.infra.exception.RecursoNaoEncontradoException;
import br.csi.avaliadordeprojetos.infra.exception.RegraNegocioException;
import br.csi.avaliadordeprojetos.model.aluno.AlunoRepository;
import br.csi.avaliadordeprojetos.model.avaliacao.Avaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.AvaliacaoRepository;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosAtualizacaoAvaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosAvaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosCadastroAvaliacao;
import br.csi.avaliadordeprojetos.model.projeto.Projeto;
import br.csi.avaliadordeprojetos.model.usuario.Perfil;
import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository repository;
    private final AlunoRepository alunoRepository;
    private final ProjetoService projetoService;
    private final UsuarioService usuarioService;

    public AvaliacaoService(AvaliacaoRepository repository,
                            AlunoRepository alunoRepository,
                            ProjetoService projetoService,
                            UsuarioService usuarioService) {
        this.repository = repository;
        this.alunoRepository = alunoRepository;
        this.projetoService = projetoService;
        this.usuarioService = usuarioService;
    }

    /*
        Regras de negócio da avaliação:
        1. o projeto precisa existir                          -> 404
        2. o projeto precisa ter pelo menos um aluno          -> 422
        3. cada avaliador avalia o mesmo projeto uma vez só   -> 409
        4. a nota final é calculada pela API (média)
    */
    @Transactional
    public DadosAvaliacao avaliar(DadosCadastroAvaliacao dados, String loginAvaliador) {
        Projeto projeto = projetoService.buscarEntidade(dados.projetoId());
        Usuario avaliador = usuarioService.buscarEntidadePorLogin(loginAvaliador);

        if (alunoRepository.countByProjetoId(projeto.getId()) == 0) {
            throw new RegraNegocioException("O projeto " + projeto.getNome()
                    + " ainda não tem alunos e não pode ser avaliado");
        }
        if (repository.existsByProjetoIdAndAvaliadorId(projeto.getId(), avaliador.getId())) {
            throw new ConflitoException("Você já avaliou o projeto " + projeto.getNome()
                    + ". Use PUT /avaliacao/{id} para alterar as notas.");
        }

        Avaliacao avaliacao = repository.save(new Avaliacao(projeto, avaliador, dados));
        return new DadosAvaliacao(avaliacao);
    }

    @Transactional(readOnly = true)
    public Page<DadosAvaliacao> listar(Pageable pageable) {
        return repository.findAll(pageable).map(DadosAvaliacao::new);
    }

    @Transactional(readOnly = true)
    public DadosAvaliacao buscar(Long id) {
        return new DadosAvaliacao(buscarEntidade(id));
    }

    // só o próprio avaliador (ou um ADMIN) pode alterar as notas
    @Transactional
    public DadosAvaliacao atualizar(Long id, DadosAtualizacaoAvaliacao dados, String loginUsuario) {
        Avaliacao avaliacao = buscarEntidade(id);
        verificarPermissao(avaliacao, loginUsuario);
        avaliacao.atualizarNotas(dados.notaInovacao(), dados.notaFuncionalidade(),
                dados.notaApresentacao(), dados.notaDocumentacao(), dados.comentario());
        return new DadosAvaliacao(avaliacao);
    }

    @Transactional
    public void excluir(Long id, String loginUsuario) {
        Avaliacao avaliacao = buscarEntidade(id);
        verificarPermissao(avaliacao, loginUsuario);
        repository.delete(avaliacao);
    }

    private void verificarPermissao(Avaliacao avaliacao, String loginUsuario) {
        Usuario usuario = usuarioService.buscarEntidadePorLogin(loginUsuario);
        boolean ehAutor = avaliacao.getAvaliador().getId().equals(usuario.getId());
        boolean ehAdmin = usuario.getPermissao() == Perfil.ROLE_ADMIN;
        if (!ehAutor && !ehAdmin) {
            throw new AcessoNegadoException("Só o autor da avaliação ou um administrador pode alterá-la");
        }
    }

    private Avaliacao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação " + id + " não encontrada"));
    }
}
