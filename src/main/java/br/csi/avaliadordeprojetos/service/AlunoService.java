package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.infra.exception.ConflitoException;
import br.csi.avaliadordeprojetos.infra.exception.RecursoNaoEncontradoException;
import br.csi.avaliadordeprojetos.infra.exception.RegraNegocioException;
import br.csi.avaliadordeprojetos.model.aluno.Aluno;
import br.csi.avaliadordeprojetos.model.aluno.AlunoRepository;
import br.csi.avaliadordeprojetos.model.aluno.DadosAluno;
import br.csi.avaliadordeprojetos.model.aluno.DadosCadastroAluno;
import br.csi.avaliadordeprojetos.model.projeto.Projeto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AlunoService {

    // regra de negócio: cada projeto tem no máximo 5 integrantes
    public static final int MAXIMO_ALUNOS_POR_PROJETO = 5;

    private final AlunoRepository repository;
    private final ProjetoService projetoService;

    public AlunoService(AlunoRepository repository, ProjetoService projetoService) {
        this.repository = repository;
        this.projetoService = projetoService;
    }

    @Transactional(readOnly = true)
    public Page<DadosAluno> listar(String nome, Pageable pageable) {
        Page<Aluno> pagina = (nome == null || nome.isBlank())
                ? repository.findAll(pageable)
                : repository.findByNomeContainingIgnoreCase(nome.trim(), pageable);
        return pagina.map(DadosAluno::new);
    }

    @Transactional(readOnly = true)
    public DadosAluno buscar(Long id) {
        return new DadosAluno(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public DadosAluno buscarPorUuid(UUID uuid) {
        return repository.findByUuid(uuid)
                .map(DadosAluno::new)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno com uuid " + uuid + " não encontrado"));
    }

    @Transactional
    public DadosAluno cadastrar(DadosCadastroAluno dados) {
        if (repository.existsByMatricula(dados.matricula())) {
            throw new ConflitoException("Já existe um aluno com a matrícula " + dados.matricula());
        }
        if (repository.existsByEmailIgnoreCase(dados.email())) {
            throw new ConflitoException("Já existe um aluno com o e-mail " + dados.email());
        }
        Aluno aluno = repository.save(new Aluno(dados));
        return new DadosAluno(aluno);
    }

    @Transactional
    public DadosAluno atualizar(Long id, DadosCadastroAluno dados) {
        Aluno aluno = buscarEntidade(id);
        if (repository.existsByMatriculaAndIdNot(dados.matricula(), id)) {
            throw new ConflitoException("Já existe outro aluno com a matrícula " + dados.matricula());
        }
        if (repository.existsByEmailIgnoreCaseAndIdNot(dados.email(), id)) {
            throw new ConflitoException("Já existe outro aluno com o e-mail " + dados.email());
        }
        aluno.atualizar(dados);
        return new DadosAluno(aluno);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    // vincula (ou troca) o projeto do aluno
    @Transactional
    public DadosAluno vincularProjeto(Long alunoId, Long projetoId) {
        Aluno aluno = buscarEntidade(alunoId);
        Projeto projeto = projetoService.buscarEntidade(projetoId);

        if (aluno.getProjeto() != null && aluno.getProjeto().getId().equals(projetoId)) {
            throw new RegraNegocioException("O aluno já faz parte do projeto " + projeto.getNome());
        }
        if (repository.countByProjetoId(projetoId) >= MAXIMO_ALUNOS_POR_PROJETO) {
            throw new RegraNegocioException("O projeto " + projeto.getNome() + " já tem o máximo de "
                    + MAXIMO_ALUNOS_POR_PROJETO + " alunos");
        }
        aluno.setProjeto(projeto);
        return new DadosAluno(aluno);
    }

    @Transactional
    public DadosAluno desvincularProjeto(Long alunoId) {
        Aluno aluno = buscarEntidade(alunoId);
        if (aluno.getProjeto() == null) {
            throw new RegraNegocioException("O aluno não está vinculado a nenhum projeto");
        }
        aluno.setProjeto(null);
        return new DadosAluno(aluno);
    }

    private Aluno buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno " + id + " não encontrado"));
    }
}
