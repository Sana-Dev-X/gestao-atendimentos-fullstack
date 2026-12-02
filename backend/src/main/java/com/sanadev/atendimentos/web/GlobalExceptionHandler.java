package com.sanadev.atendimentos.web;

import com.sanadev.atendimentos.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail notFound(RecursoNaoEncontradoException ex) { return problema(HttpStatus.NOT_FOUND, ex.getMessage()); }
    @ExceptionHandler(RegraNegocioException.class)
    ProblemDetail unprocessable(RegraNegocioException ex) { return problema(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException ex) {
        String detalhe = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField() + ": " + e.getDefaultMessage()).collect(Collectors.joining("; "));
        return problema(HttpStatus.BAD_REQUEST, detalhe);
    }
    private ProblemDetail problema(HttpStatus status, String detalhe) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setTitle(status.getReasonPhrase()); return problem;
    }
}
