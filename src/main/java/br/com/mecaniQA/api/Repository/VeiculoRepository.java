package br.com.mecaniQA.api.Repository;

import br.com.mecaniQA.api.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    Optional<Veiculo> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    // Navega Veiculo.cliente.idCliente
    List<Veiculo> findByCliente_IdCliente(Long idCliente);
}
