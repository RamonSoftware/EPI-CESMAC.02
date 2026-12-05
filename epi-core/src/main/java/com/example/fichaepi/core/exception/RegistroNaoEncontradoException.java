package com.example.fichaepi.core.exception;

/**
 * Exceção lançada quando um registro solicitado por identificador não é encontrado no banco.
 */
public class RegistroNaoEncontradoException extends EpiException {

    public RegistroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
