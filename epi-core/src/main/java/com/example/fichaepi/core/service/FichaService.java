package com.example.fichaepi.core.service;

import com.example.fichaepi.core.dao.ColaboradorDAO;
import com.example.fichaepi.core.dao.EquipamentoDAO;
import com.example.fichaepi.core.dao.FichaDAO;
import com.example.fichaepi.core.exception.RegistroNaoEncontradoException;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.model.StatusFicha;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Camada de serviço para regras de negócio, validações e métricas de {@link FichaEpi}.
 */
public class FichaService {

    private final FichaDAO fichaDAO;
    private final ColaboradorDAO colaboradorDAO;
    private final EquipamentoDAO equipamentoDAO;

    public FichaService(FichaDAO fichaDAO, ColaboradorDAO colaboradorDAO, EquipamentoDAO equipamentoDAO) {
        this.fichaDAO = fichaDAO;
        this.colaboradorDAO = colaboradorDAO;
        this.equipamentoDAO = equipamentoDAO;
    }

    public List<FichaEpi> listarTodas() {
        return fichaDAO.listarTodos();
    }

    public List<FichaEpi> listarRecentes(int limite) {
        return fichaDAO.listarRecentes(limite);
    }

    public List<FichaEpi> buscar(String termo) {
        return fichaDAO.buscar(termo);
    }

    public FichaEpi buscarPorId(int id) {
        FichaEpi ficha = fichaDAO.buscarPorId(id);
        if (ficha == null) {
            throw new RegistroNaoEncontradoException("Ficha de EPI #" + id + " não encontrada.");
        }
        return ficha;
    }

    public FichaEpi salvar(FichaEpi ficha) {
        validarEPreencher(ficha);
        FichaEpi salva = fichaDAO.salvar(ficha);
        return buscarPorId(salva.getId());
    }

    public void atualizar(FichaEpi ficha) {
        buscarPorId(ficha.getId());
        validarEPreencher(ficha);
        fichaDAO.atualizar(ficha);
    }

    public void excluir(int id) {
        buscarPorId(id);
        fichaDAO.excluir(id);
    }

    public int contarTotal() {
        return fichaDAO.contarTotal();
    }

    /**
     * Conta as fichas agrupadas por {@link StatusFicha} calculado (uso de {@link EnumMap} e {@code for-each}).
     *
     * @return mapa status -> quantidade
     */
    public Map<StatusFicha, Integer> contarPorStatus() {
        Map<StatusFicha, Integer> contagem = new EnumMap<>(StatusFicha.class);
        contagem.put(StatusFicha.ATIVO, 0);
        contagem.put(StatusFicha.VENCIDO, 0);

        for (FichaEpi ficha : listarTodas()) {
            StatusFicha status = ficha.getStatus();
            contagem.put(status, contagem.get(status) + 1);
        }
        return contagem;
    }

    /**
     * Conta as fichas emitidas agrupadas pela categoria do equipamento (uso de {@link Map}).
     *
     * @return mapa categoria -> quantidade
     */
    public Map<String, Integer> contarPorCategoriaEquipamento() {
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (FichaEpi ficha : listarTodas()) {
            String categoria = ficha.getEquipamentoCategoria() != null
                    ? ficha.getEquipamentoCategoria()
                    : "Outros";
            contagem.put(categoria, contagem.getOrDefault(categoria, 0) + 1);
        }
        return contagem;
    }

    private void validarEPreencher(FichaEpi ficha) {
        if (ficha == null) {
            throw new ValidacaoException("Os dados da ficha de EPI são obrigatórios.");
        }
        if (ficha.getColaboradorId() == null || ficha.getColaboradorId() <= 0) {
            throw new ValidacaoException("Selecione um colaborador válido.");
        }
        Colaborador colaborador = colaboradorDAO.buscarPorId(ficha.getColaboradorId());
        if (colaborador == null) {
            throw new ValidacaoException("O colaborador selecionado não existe.");
        }

        if (ficha.getEquipamentoId() == null || ficha.getEquipamentoId() <= 0) {
            throw new ValidacaoException("Selecione um equipamento (EPI) válido.");
        }
        Equipamento equipamento = equipamentoDAO.buscarPorId(ficha.getEquipamentoId());
        if (equipamento == null) {
            throw new ValidacaoException("O equipamento selecionado não existe.");
        }

        if (ficha.getDataEntrega() == null) {
            throw new ValidacaoException("A data de entrega é obrigatória.");
        }

        // Sugestão automática da validade usando validade_padrao_meses quando não informada
        if (ficha.getValidade() == null) {
            int meses = equipamento.getValidadePadraoMeses() != null ? equipamento.getValidadePadraoMeses() : 12;
            ficha.setValidade(ficha.getDataEntrega().plusMonths(meses));
        }

        if (ficha.getValidade().isBefore(ficha.getDataEntrega())) {
            throw new ValidacaoException("A data de validade não pode ser anterior à data de entrega.");
        }
    }
}
