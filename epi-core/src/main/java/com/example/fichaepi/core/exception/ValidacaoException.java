package com.example.fichaepi.core.exception;

/**
 * Exceção lançada quando os dados informados violam uma regra de negócio
 * (ex.: campo obrigatório vazio, data inválida, matrícula duplicada ou exclusão com vínculo).
 */
public class ValidacaoException extends EpiException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
