
package br.com.uninter.lanchonete;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrar(
            @Valid @RequestBody CadastroUsuarioRequest dados) {

        if (usuarioRepository.findByEmail(dados.email()).isPresent()) {

            return ResponseEntity.status(409)
                    .body("E-mail ja cadastrado");
        }

        String senhaCriptografada =
                passwordEncoder.encode(dados.senha());

 
        Cliente cliente = new Cliente();

        cliente.setNome(dados.nome());

        Cliente clienteSalvo = clienteRepository.save(cliente);

        Usuario usuario = new Usuario();

        usuario.setEmail(dados.email());
        usuario.setNome(dados.nome());
        usuario.setSenha(senhaCriptografada);
        usuario.setPerfil(PerfilUsuario.CLIENTE);

        usuario.setCliente(clienteSalvo);
        
        if (Boolean.TRUE.equals(dados.consentimentoFidelidade())) {

            usuario.setConsentimentoFidelidade(true);
            usuario.setDataConsentimento(LocalDateTime.now());

        } else {

            usuario.setConsentimentoFidelidade(false);
            usuario.setDataConsentimento(null);
        }

        usuarioRepository.save(usuario);

        return ResponseEntity.status(201).build();
    }
}
