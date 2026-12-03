package br.com.mecaniQA.api.Repository;

import br.com.mecaniQA.api.model.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    List<ItemPedido> findByPedidoPecas_NumeroPedido(Long numeroPedido);

    List<ItemPedido> findByPeca_CodigoUnico(Long codigoUnico);
}
