package br.csi.avaliadordeprojetos.model.aluno;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Optional<Aluno> findByUuid(UUID uuid);

    // busca por parte do nome, sem diferenciar maiúsculas/minúsculas
    Page<Aluno> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    List<Aluno> findByProjetoIdOrderByNome(Long projetoId);

    long countByProjetoId(Long projetoId);

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
