package com.agroflow.gestao;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
@RestControllerAdvice
public class Erros {
    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail regra(ResponseStatusException e) { return ProblemDetail.forStatusAndDetail(e.getStatusCode(),e.getReason()); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflito() { return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Registro duplicado ou vinculado a outra operação."); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalido(MethodArgumentNotValidException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Confira o campo "+e.getBindingResult().getFieldErrors().getFirst().getField()+".");
    }
}
