package br.com.mecaniQA.api.Repository;

import br.com.mecaniQA.api.Enums.StatusPedidoPecas;
import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoPecasRepository extends JpaRepository<PedidoPecas, Long> {

    List<PedidoPecas> findByOrdemServico_NumeroOS(Long numeroOS);

    List<PedidoPecas> findByStatus(StatusPedidoPecas status);
}
