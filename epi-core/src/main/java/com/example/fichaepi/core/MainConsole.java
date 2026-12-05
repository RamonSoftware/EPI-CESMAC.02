package com.example.fichaepi.core;

import com.example.fichaepi.core.exception.EpiException;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.model.StatusFicha;
import com.example.fichaepi.core.service.EpiFacade;

import java.util.List;
import java.util.Map;

/**
 * Aplicação de console independente (sem Spring Web/Thymeleaf) que consome
 * a biblioteca {@code epi-core-1.0.0.jar} diretamente, demonstrando seu reuso
 * como equivalente em Java a uma DLL.
 */
public class MainConsole {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  SISTEMA DE FICHA DE EPI - CLIENTE CONSOLE (epi-core.jar)  ");
        System.out.println("============================================================");

        try {
            EpiFacade epi = EpiFacade.criarPadrao();

            System.out.println("\n[Resumo do Banco de Dados]");
            System.out.println(" - Cargos cadastrados:        " + epi.cargos().contarTotal());
            System.out.println(" - Colaboradores cadastrados: " + epi.colaboradores().contarTotal());
            System.out.println(" - Equipamentos (EPIs):       " + epi.equipamentos().contarTotal());
            System.out.println(" - Fichas de EPI emitidas:    " + epi.fichas().contarTotal());

            Map<StatusFicha, Integer> porStatus = epi.fichas().contarPorStatus();
            System.out.println("\n[Fichas por Status (calculado dinamicamente)]");
            for (Map.Entry<StatusFicha, Integer> entry : porStatus.entrySet()) {
                System.out.println(" - " + entry.getKey().getDescricao() + ": " + entry.getValue());
            }

            List<FichaEpi> fichas = epi.fichas().listarTodas();
            System.out.println("\n[Listagem de Fichas via JOIN]");
            for (FichaEpi f : fichas) {
                System.out.printf(" #%d | %-20s | %-22s | %-28s | Entrega: %s | Validade: %s | %s%n",
                        f.getId(),
                        f.getColaboradorNome(),
                        f.getCargoNome(),
                        f.getEquipamentoNome(),
                        f.getDataEntregaFormatada(),
                        f.getValidadeFormatada(),
                        f.getStatusDescricao());
            }
        } catch (EpiException e) {
            System.err.println("Erro de negócio/persistência ao executar console: " + e.getMessage());
        }
    }
}
