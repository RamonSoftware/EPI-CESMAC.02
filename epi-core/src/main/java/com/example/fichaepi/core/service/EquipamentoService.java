package com.example.fichaepi.core.service;

import com.example.fichaepi.core.dao.EquipamentoDAO;
import com.example.fichaepi.core.exception.RegistroNaoEncontradoException;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Equipamento;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Camada de serviço para regras de negócio e validações de {@link Equipamento}.
 */
public class EquipamentoService {

    private final EquipamentoDAO equipamentoDAO;

    public EquipamentoService(EquipamentoDAO equipamentoDAO) {
        this.equipamentoDAO = equipamentoDAO;
    }

    public List<Equipamento> listarTodos() {
        return equipamentoDAO.listarTodos();
    }

    public Equipamento buscarPorId(int id) {
        Equipamento equipamento = equipamentoDAO.buscarPorId(id);
        if (equipamento == null) {
            throw new RegistroNaoEncontradoException("Equipamento #" + id + " não encontrado.");
        }
        return equipamento;
    }

    public Equipamento salvar(Equipamento equipamento) {
        validarCampos(equipamento);
        normalizarCampos(equipamento);
        return equipamentoDAO.salvar(equipamento);
    }

    public void atualizar(Equipamento equipamento) {
        buscarPorId(equipamento.getId());
        validarCampos(equipamento);
        normalizarCampos(equipamento);
        equipamentoDAO.atualizar(equipamento);
    }

    public void excluir(int id) {
        buscarPorId(id);
        if (equipamentoDAO.possuiFichas(id)) {
            throw new ValidacaoException("Não é possível excluir este equipamento pois existem fichas de EPI vinculadas a ele.");
        }
        equipamentoDAO.excluir(id);
    }

    public int contarTotal() {
        return equipamentoDAO.contarTotal();
    }

    /**
     * Agrupa a quantidade de equipamentos cadastrados por categoria (uso de {@link Map} e laço {@code for-each}).
     *
     * @return mapa categoria -> quantidade
     */
    public Map<String, Integer> contarPorCategoria() {
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (Equipamento eq : listarTodos()) {
            String categoria = (eq.getCategoria() != null && !eq.getCategoria().isBlank())
                    ? eq.getCategoria()
                    : "Outros";
            contagem.put(categoria, contagem.getOrDefault(categoria, 0) + 1);
        }
        return contagem;
    }

    private void validarCampos(Equipamento eq) {
        if (eq == null) {
            throw new ValidacaoException("Os dados do equipamento são obrigatórios.");
        }
        if (eq.getNome() == null || eq.getNome().trim().isEmpty()) {
            throw new ValidacaoException("O nome do equipamento é obrigatório.");
        }
        if (eq.getCategoria() == null || eq.getCategoria().trim().isEmpty()) {
            throw new ValidacaoException("A categoria do equipamento é obrigatória.");
        }
        if (eq.getNorma() == null || eq.getNorma().trim().isEmpty()) {
            throw new ValidacaoException("A norma regulamentadora (ex.: NR-6) é obrigatória.");
        }
        if (eq.getValidadePadraoMeses() == null) {
            eq.setValidadePadraoMeses(12);
        } else if (eq.getValidadePadraoMeses() <= 0) {
            throw new ValidacaoException("A validade padrão em meses deve ser maior que zero.");
        }
    }

    private void normalizarCampos(Equipamento eq) {
        eq.setNome(eq.getNome().trim());
        eq.setCategoria(eq.getCategoria().trim());
        eq.setNorma(eq.getNorma().trim());
        eq.setDescricao(eq.getDescricao() != null ? eq.getDescricao().trim() : "");
    }
}
