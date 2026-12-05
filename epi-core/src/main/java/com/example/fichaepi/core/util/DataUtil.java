package com.example.fichaepi.core.util;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.StatusFicha;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Utilitário para conversão, formatação e cálculo de datas e status das fichas.
 */
public final class DataUtil {

    // Formato brasileiro padrão (uuuu com ResolverStyle.STRICT impede datas como 31/02/2026)
    public static final DateTimeFormatter FORMATO_BR = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter FORMATO_ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private DataUtil() {
    }

    /**
     * Converte texto no formato {@code dd/MM/yyyy} ou {@code yyyy-MM-dd} para {@link LocalDate}.
     *
     * @param texto      data em texto
     * @param nomeCampo  nome amigável do campo para mensagem de validação
     * @return data convertida
     */
    public static LocalDate parse(String texto, String nomeCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' é obrigatório.");
        }
        String valor = texto.trim();
        try {
            if (valor.contains("/")) {
                return LocalDate.parse(valor, FORMATO_BR);
            }
            return LocalDate.parse(valor, FORMATO_ISO);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data inválida em '" + nomeCampo + "': '" + valor + "'. Use o formato dd/MM/aaaa.");
        }
    }

    /**
     * Formata uma {@link LocalDate} para {@code dd/MM/yyyy}.
     *
     * @param data data a formatar
     * @return string formatada ou vazio se nula
     */
    public static String formatar(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_BR);
    }

    /**
     * Calcula o status da ficha comparando a data de validade com a data de referência.
     *
     * @param validade       data limite de validade
     * @param dataReferencia data de referência (normalmente hoje)
     * @return {@link StatusFicha#ATIVO} se validade >= referência; caso contrário {@link StatusFicha#VENCIDO}
     */
    public static StatusFicha calcularStatus(LocalDate validade, LocalDate dataReferencia) {
        if (validade == null || dataReferencia == null) {
            return StatusFicha.VENCIDO;
        }
        if (!validade.isBefore(dataReferencia)) {
            return StatusFicha.ATIVO;
        } else {
            return StatusFicha.VENCIDO;
        }
    }

    /**
     * Calcula o status da ficha em relação à data atual.
     *
     * @param validade data de validade
     * @return status calculado
     */
    public static StatusFicha calcularStatus(LocalDate validade) {
        return calcularStatus(validade, LocalDate.now());
    }
}
