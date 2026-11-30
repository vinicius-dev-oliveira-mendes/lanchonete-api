package br.com.uninter.lanchonete;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record CadastroUsuarioRequest(

        @NotBlank String nome,

        @NotBlank @Email String email,

        @NotBlank String senha,

        Boolean consentimentoFidelidade

) {
}