
package br.com.uninter.lanchonete;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class TratamentoGlobalException {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> tratarErro(
            ResponseStatusException ex,
            HttpServletRequest request) {

        int status = ex.getStatusCode().value();

        return ResponseEntity.status(status).body(Map.of(
                "status", status,
                "mensagem", ex.getReason() != null
                        ? ex.getReason() : "Erro na requisicao",
                "path", request.getRequestURI()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> tratarValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "mensagem", "Dados obrigatorios ausentes ou invalidos",
                "path", request.getRequestURI()
        ));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<?> tratarDadosInvalidos(
            Exception ex,
            HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "status", 400,
                    "mensagem", "Formato ou valor invalido",
                    "path", request.getRequestURI()
                ));
    }
}

