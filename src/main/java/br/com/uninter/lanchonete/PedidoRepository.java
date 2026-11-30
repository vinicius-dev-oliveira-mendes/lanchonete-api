package br.com.uninter.lanchonete;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByCanalPedido(CanalPedido canalPedido);

    List<Pedido> findByCliente_Id(Long clienteId);

    List<Pedido> findByCliente_IdAndCanalPedido(
            Long clienteId,
            CanalPedido canalPedido);
}