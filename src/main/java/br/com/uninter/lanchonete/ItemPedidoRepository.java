package br.com.uninter.lanchonete;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemPedidoRepository
        extends JpaRepository<ItemPedido, Long> {

}