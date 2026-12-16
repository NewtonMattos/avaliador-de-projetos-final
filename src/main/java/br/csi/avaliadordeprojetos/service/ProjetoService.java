package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.infra.exception.ConflitoException;
import br.csi.avaliadordeprojetos.infra.exception.RecursoNaoEncontradoException;
import br.csi.avaliadordeprojetos.model.aluno.AlunoRepository;
import br.csi.avaliadordeprojetos.model.aluno.DadosAluno;
import br.csi.avaliadordeprojetos.model.avaliacao.AvaliacaoRepository;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosAvaliacao;
import br.csi.avaliadordeprojetos.model.avaliacao.DadosResultadoProjeto;
import br.csi.avaliadordeprojetos.model.avaliacao.ResumoNotasProjeto;
import br.csi.avaliadordeprojetos.model.projeto.DadosCadastroProjeto;
import br.csi.avaliadordeprojetos.model.projeto.DadosDetalhamentoProjeto;
import br.csi.avaliadordeprojetos.model.projeto.DadosProjeto;
import br.csi.avaliadordeprojetos.model.projeto.Projeto;
import br.csi.avaliadordeprojetos.model.projeto.ProjetoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjetoService {

    private final ProjetoRepository repository;
    private final AlunoRepository alunoRepository;
    private final AvaliacaoRepository avaliacaoRepository;

    public ProjetoService(ProjetoRepository repository,
                          AlunoRepository alunoRepository,
                          AvaliacaoRepository avaliacaoRepository) {
        this.repository = repository;
        this.alunoRepository = alunoRepository;
        this.avaliacaoRepository = avaliacaoRepository;
    }

    @Transactional(readOnly = true)
    public Page<DadosProjeto> listar(Integer ano, Integer semestre, Pageable pageable) {
        Page<Projeto> pagina;
        if (ano != null && semestre != null) {
            pagina = repository.findByAnoAndSemestre(ano, semestre, pageable);
        } else if (ano != null) {
            pagina = repository.findByAno(ano, pageable);
        } else {
            pagina = repository.findAll(pageable);
        }
        return pagina.map(DadosProjeto::new);
    }

    @Transactional(readOnly = true)
    public DadosDetalhamentoProjeto detalhar(Long id) {
        Projeto projeto = buscarEntidade(id);
        return new DadosDetalhamentoProjeto(
                projeto,
                alunoRepository.findByProjetoIdOrderByNome(id),
                avaliacaoRepository.countByProjetoId(id),
                arredondar(avaliacaoRepository.mediaDoProjeto(id)));
    }

    @Transactional
    public DadosProjeto cadastrar(DadosCadastroProjeto dados) {
        if (repository.existsByNomeIgnoreCaseAndAnoAndSemestre(dados.nome(), dados.ano(), dados.semestre())) {
            throw new ConflitoException("Já existe um projeto com o nome '" + dados.nome()
                    + "' em " + dados.ano() + "/" + dados.semestre());
        }
        Projeto projeto = repository.save(new Projeto(dados));
        return new DadosProjeto(projeto);
    }

    @Transactional
    public DadosProjeto atualizar(Long id, DadosCadastroProjeto dados) {
        Projeto projeto = buscarEntidade(id);
        if (repository.existsByNomeIgnoreCaseAndAnoAndSemestreAndIdNot(dados.nome(), dados.ano(), dados.semestre(), id)) {
            throw new ConflitoException("Já existe outro projeto com o nome '" + dados.nome()
                    + "' em " + dados.ano() + "/" + dados.semestre());
        }
        // entidade MANAGED: o UPDATE sai sozinho no commit da transação
        projeto.atualizar(dados);
        return new DadosProjeto(projeto);
    }

    @Transactional
    public void excluir(Long id) {
        Projeto projeto = buscarEntidade(id);
        long alunos = alunoRepository.countByProjetoId(id);
        if (alunos > 0) {
            throw new ConflitoException("O projeto tem " + alunos
                    + " aluno(s) vinculado(s). Desvincule os alunos antes de excluir.");
        }
        long avaliacoes = avaliacaoRepository.countByProjetoId(id);
        if (avaliacoes > 0) {
            throw new ConflitoException("O projeto já recebeu " + avaliacoes
                    + " avaliação(ões) e não pode ser excluído.");
        }
        repository.delete(projeto);
    }

    @Transactional(readOnly = true)
    public List<DadosAluno> alunosDoProjeto(Long id) {
        buscarEntidade(id);
        return alunoRepository.findByProjetoIdOrderByNome(id).stream().map(DadosAluno::new).toList();
    }

    @Transactional(readOnly = true)
    public List<DadosAvaliacao> avaliacoesDoProjeto(Long id) {
        buscarEntidade(id);
        return avaliacaoRepository.findByProjetoIdOrderByDataAvaliacaoDesc(id).stream()
                .map(DadosAvaliacao::new).toList();
    }

    // Resultado consolidado: quantidade de avaliações, média e situação
    @Transactional(readOnly = true)
    public DadosResultadoProjeto resultado(Long id) {
        Projeto projeto = buscarEntidade(id);
        BigDecimal media = arredondar(avaliacaoRepository.mediaDoProjeto(id));
        return new DadosResultadoProjeto(null, projeto.getId(), projeto.getNome(), projeto.getAno(),
                projeto.getSemestre(), avaliacaoRepository.countByProjetoId(id), media,
                DadosResultadoProjeto.situacaoPara(media));
    }

    // Ranking dos projetos avaliados, com filtro opcional de ano e semestre
    @Transactional(readOnly = true)
    public List<DadosResultadoProjeto> ranking(Integer ano, Integer semestre) {
        List<DadosResultadoProjeto> ranking = new ArrayList<>();
        for (ResumoNotasProjeto r : avaliacaoRepository.ranking()) {
            if ((ano == null || ano.equals(r.ano())) && (semestre == null || semestre.equals(r.semestre()))) {
                BigDecimal media = arredondar(r.media());
                ranking.add(new DadosResultadoProjeto(ranking.size() + 1, r.projetoId(), r.projetoNome(),
                        r.ano(), r.semestre(), r.quantidade(), media, DadosResultadoProjeto.situacaoPara(media)));
            }
        }
        return ranking;
    }

    // usado pelos outros services; id inexistente -> 404
    Projeto buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto " + id + " não encontrado"));
    }

    private static BigDecimal arredondar(Double valor) {
        return valor == null ? null : BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }
}
