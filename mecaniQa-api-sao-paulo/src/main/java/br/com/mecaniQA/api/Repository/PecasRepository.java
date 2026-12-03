package br.com.mecaniQA.api.Repository;

import br.com.mecaniQA.api.model.Pecas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PecasRepository extends JpaRepository<Pecas, Long> {
}
