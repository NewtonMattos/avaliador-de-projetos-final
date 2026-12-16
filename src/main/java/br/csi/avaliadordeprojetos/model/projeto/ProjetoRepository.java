package br.csi.avaliadordeprojetos.model.projeto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    Page<Projeto> findByAno(Integer ano, Pageable pageable);

    Page<Projeto> findByAnoAndSemestre(Integer ano, Integer semestre, Pageable pageable);

    // regra: não pode haver dois projetos com o mesmo nome no mesmo ano/semestre
    boolean existsByNomeIgnoreCaseAndAnoAndSemestre(String nome, Integer ano, Integer semestre);

    boolean existsByNomeIgnoreCaseAndAnoAndSemestreAndIdNot(String nome, Integer ano, Integer semestre, Long id);
}
