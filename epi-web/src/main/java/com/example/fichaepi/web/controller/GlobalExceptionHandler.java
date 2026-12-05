package com.example.fichaepi.web.controller;

import com.example.fichaepi.core.exception.EpiException;
import com.example.fichaepi.core.exception.RegistroNaoEncontradoException;
import com.example.fichaepi.core.exception.ValidacaoException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Tratamento centralizado de exceções da aplicação Web ({@code @ControllerAdvice}).
 * Evita páginas de erro genéricas (500) e exibe mensagens amigáveis ao usuário.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    public String tratarNaoEncontrado(RegistroNaoEncontradoException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("codigo", 404);
        model.addAttribute("titulo", "Registro não encontrado");
        model.addAttribute("mensagem", ex.getMessage());
        return "erro";
    }

    @ExceptionHandler(ValidacaoException.class)
    public String tratarValidacao(ValidacaoException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        model.addAttribute("codigo", 400);
        model.addAttribute("titulo", "Dados inválidos");
        model.addAttribute("mensagem", ex.getMessage());
        return "erro";
    }

    @ExceptionHandler(EpiException.class)
    public String tratarErroNegocio(EpiException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("codigo", 500);
        model.addAttribute("titulo", "Erro no sistema");
        model.addAttribute("mensagem", ex.getMessage());
        return "erro";
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public String tratarPaginaInexistente(Exception ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("codigo", 404);
        model.addAttribute("titulo", "Página não encontrada");
        model.addAttribute("mensagem", "O endereço solicitado não existe nesta aplicação.");
        return "erro";
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public String tratarMetodoNaoPermitido(HttpRequestMethodNotSupportedException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.METHOD_NOT_ALLOWED.value());
        model.addAttribute("codigo", 405);
        model.addAttribute("titulo", "Método não permitido");
        model.addAttribute("mensagem", "Esta operação deve ser enviada via formulário (POST).");
        return "erro";
    }

    @ExceptionHandler(Exception.class)
    public String tratarErroGeral(Exception ex, Model model, HttpServletResponse response) {
        log.error("Erro inesperado ao processar requisição web", ex);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("codigo", 500);
        model.addAttribute("titulo", "Erro inesperado");
        model.addAttribute("mensagem", "Ocorreu um erro ao processar sua solicitação. Tente novamente.");
        return "erro";
    }
}
