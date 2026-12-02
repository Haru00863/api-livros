package br.edu.unifasipe.livros.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.unifasipe.livros.model.Livro;

/**
 * Repositório Spring Data JPA: fornece save, findAll, findById,
 * existsById e deleteById sem precisar escrever SQL.
 */
@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {
}
