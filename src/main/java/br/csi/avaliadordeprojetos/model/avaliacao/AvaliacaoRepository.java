package br.csi.avaliadordeprojetos.model.avaliacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    /*
        @EntityGraph: traz projeto e avaliador no mesmo SELECT (JOIN),
        evitando o problema N+1 ao montar os DTOs da listagem.
    */
    @Override
    @EntityGraph(attributePaths = {"projeto", "avaliador"})
    Page<Avaliacao> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"projeto", "avaliador"})
    List<Avaliacao> findByProjetoIdOrderByDataAvaliacaoDesc(Long projetoId);

    boolean existsByProjetoIdAndAvaliadorId(Long projetoId, Long avaliadorId);

    boolean existsByAvaliadorId(Long avaliadorId);

    long countByProjetoId(Long projetoId);

    @Query("select avg(a.notaFinal) from Avaliacao a where a.projeto.id = :projetoId")
    Double mediaDoProjeto(@Param("projetoId") Long projetoId);

    // Ranking: média das notas por projeto, da maior para a menor (JPQL com constructor expression)
    @Query("""
            select new br.csi.avaliadordeprojetos.model.avaliacao.ResumoNotasProjeto(
                       p.id, p.nome, p.ano, p.semestre, count(a), avg(a.notaFinal))
            from Avaliacao a
            join a.projeto p
            group by p.id, p.nome, p.ano, p.semestre
            order by avg(a.notaFinal) desc, p.nome asc
            """)
    List<ResumoNotasProjeto> ranking();
}
