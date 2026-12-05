package com.example.fichaepi.core.exception;

/**
 * Exceção base da biblioteca epi-core.
 * Todas as exceções de negócio e persistência do sistema herdam desta classe (herança).
 */
public class EpiException extends RuntimeException {

    public EpiException(String mensagem) {
        super(mensagem);
    }

    public EpiException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
