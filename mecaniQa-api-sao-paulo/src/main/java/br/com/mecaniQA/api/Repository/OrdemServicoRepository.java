package br.com.mecaniQA.api.Repository;

import br.com.mecaniQA.api.Enums.StatusOrdemServico;
import br.com.mecaniQA.api.model.OrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    List<OrdemServico> findByStatus(StatusOrdemServico status);

    List<OrdemServico> findByCliente_IdCliente(Long idCliente);

    List<OrdemServico> findByVeiculo_IdVeiculo(Long idVeiculo);
}
