
package br.com.uninter.lanchonete;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

    private static final Logger logger =
            LoggerFactory.getLogger(PedidoController.class);

    private final PedidoRepository repository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoController(
            PedidoRepository repository,
            ProdutoRepository produtoRepository,
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository) {

        this.repository = repository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    
    private Usuario usuarioAutenticado() {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null ||
                !autenticacao.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario nao autenticado");
        }

        return usuarioRepository
                .findByEmail(autenticacao.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario nao encontrado"));
    }

    
    private Cliente clienteVinculado(Usuario usuario) {

        if (usuario.getCliente() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuario sem cadastro de cliente vinculado");
        }

        return usuario.getCliente();
    }

 
    private void registrarAuditoria(
            String operacao,
            Long pedidoId,
            String detalhe) {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        String usuarioId = autenticacao == null
                ? "NAO_IDENTIFICADO"
                : usuarioRepository.findByEmail(autenticacao.getName())
                    .map(usuario -> String.valueOf(usuario.getId()))
                    .orElse("NAO_IDENTIFICADO");

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {

                @Override
                public void afterCommit() {

                    logger.info(
                        "AUDITORIA | Operacao={} | UsuarioID={} | PedidoID={} | Detalhe={}",
                        operacao,
                        usuarioId,
                        pedidoId,
                        detalhe
                    );
                }
            }
        );
    }

   
    @GetMapping
    public List<Pedido> listar(
            @RequestParam(required = false) CanalPedido canalPedido) {

        Usuario usuario = usuarioAutenticado();

        if (usuario.getPerfil() == PerfilUsuario.CLIENTE) {

            Long clienteId = clienteVinculado(usuario).getId();

            if (canalPedido == null) {

                return repository.findByCliente_Id(clienteId);
            }

            return repository.findByCliente_IdAndCanalPedido(
                    clienteId, canalPedido);
        }

        if (canalPedido == null) {

            return repository.findAll();
        }

        return repository.findByCanalPedido(canalPedido);
    }

 
    @PostMapping
    @Transactional
    public Pedido cadastrar(@RequestBody Pedido pedido) {

        Usuario usuario = usuarioAutenticado();

        double total = 0.0;

        if (pedido.getCanalPedido() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Canal do pedido e obrigatorio");
        }

     
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE) {

            Cliente cliente = clienteVinculado(usuario);

            if (pedido.getCliente() != null &&
                    pedido.getCliente().getId() != null &&
                    !cliente.getId().equals(
                            pedido.getCliente().getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Nao e permitido criar pedido para outro cliente");
            }

            pedido.setCliente(cliente);

        } else {

           
            if (pedido.getCliente() == null ||
                    pedido.getCliente().getId() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cliente e ID sao obrigatorios");
            }

            Cliente clienteEncontrado = clienteRepository
                    .findById(pedido.getCliente().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Cliente nao encontrado"));

            pedido.setCliente(clienteEncontrado);
        }

        if (pedido.getItens() == null ||
                pedido.getItens().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O pedido precisa ter pelo menos um item");
        }

        for (ItemPedido item : pedido.getItens()) {

            if (item == null ||
                    item.getProduto() == null ||
                    item.getProduto().getId() == null ||
                    item.getQuantidade() == null ||
                    item.getQuantidade() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Produto e quantidade valida sao obrigatorios");
            }

            if (item.getId() != null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Nao informe ID para um novo item");
            }

            Produto produto = produtoRepository
                    .findById(item.getProduto().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Produto nao encontrado"));

            if (produto.getPreco() == null ||
                    produto.getPreco() < 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Produto com preco invalido");
            }

            if (produto.getEstoque() == null ||
                    produto.getEstoque() < item.getQuantidade()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Estoque insuficiente para o produto: "
                                + produto.getNome());
            }

            produto.setEstoque(
                    produto.getEstoque() - item.getQuantidade());

            produtoRepository.save(produto);

            item.setPedido(pedido);
            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());

            total += produto.getPreco() * item.getQuantidade();
        }

        pedido.setId(null);
        pedido.setValorTotal(total);
        pedido.setStatus(StatusPedido.RECEBIDO);
        pedido.setStatusPagamento(StatusPagamento.PENDENTE);

        Pedido pedidoSalvo = repository.save(pedido);

        registrarAuditoria(
                "CRIACAO_PEDIDO",
                pedidoSalvo.getId(),
                "Pedido criado com sucesso");

        return pedidoSalvo;
    }

 
    @PutMapping("/{id}/status")
    @Transactional
    public Pedido atualizarStatus(
            @PathVariable Long id,
            @RequestBody StatusPedido novoStatus) {

        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido nao encontrado"));

        if (novoStatus == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status do pedido e obrigatorio");
        }

        StatusPedido statusAnterior = pedido.getStatus();

        if (pedido.getStatus() == StatusPedido.CANCELADO) {

            if (novoStatus == StatusPedido.CANCELADO) {

                return pedido;
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Pedido cancelado nao pode ser reativado");
        }

        if (novoStatus == StatusPedido.CANCELADO) {

            if (pedido.getStatus() == StatusPedido.ENTREGUE) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Pedido entregue nao pode ser cancelado");
            }

            for (ItemPedido item : pedido.getItens()) {

                Produto produto = item.getProduto();

                if (produto.getEstoque() == null) {

                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Produto com estoque invalido");
                }

                produto.setEstoque(
                        produto.getEstoque() + item.getQuantidade());

                produtoRepository.save(produto);
            }
        }

        pedido.setStatus(novoStatus);

        Pedido pedidoAtualizado = repository.save(pedido);

        if (statusAnterior != novoStatus) {

            String operacao =
                    novoStatus == StatusPedido.CANCELADO
                    ? "CANCELAMENTO_PEDIDO"
                    : "ALTERACAO_STATUS";

            registrarAuditoria(
                    operacao,
                    id,
                    statusAnterior + " -> " + novoStatus);
        }

        return pedidoAtualizado;
    }

   
    @PutMapping("/{id}/pagamento")
    @Transactional
    public Pedido simularPagamento(
            @PathVariable Long id,
            @RequestBody StatusPagamento resultado) {

        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido nao encontrado"));

        if (resultado == null ||
                resultado == StatusPagamento.PENDENTE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Resultado do pagamento invalido");
        }

        if (pedido.getStatusPagamento() != StatusPagamento.PENDENTE) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Pagamento ja foi processado");
        }

        pedido.setStatusPagamento(resultado);

        Pedido pedidoAtualizado = repository.save(pedido);

        registrarAuditoria(
                "PROCESSAMENTO_PAGAMENTO",
                id,
                "Resultado: " + resultado);

        return pedidoAtualizado;
    }

  
    @GetMapping("/{id}")
    public Pedido buscarPorId(@PathVariable Long id) {

        Usuario usuario = usuarioAutenticado();

        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido nao encontrado"));

     
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE) {

            Long clienteId = clienteVinculado(usuario).getId();

            if (pedido.getCliente() == null ||
                    !clienteId.equals(pedido.getCliente().getId())) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido nao encontrado");
            }
        }

        return pedido;
    }

   
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(@PathVariable Long id) {

        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido nao encontrado"));

        repository.delete(pedido);

        registrarAuditoria(
                "EXCLUSAO_PEDIDO",
                id,
                "Pedido excluido com sucesso");
    }
}
