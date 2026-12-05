package com.example.fichaepi.core.service;

import com.example.fichaepi.core.dao.CargoDAO;
import com.example.fichaepi.core.dao.ColaboradorDAO;
import com.example.fichaepi.core.exception.RegistroNaoEncontradoException;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.model.Colaborador;

import java.util.List;

/**
 * Camada de serviço para regras de negócio, geração de matrícula e validações de {@link Colaborador}.
 */
public class ColaboradorService {

    private final ColaboradorDAO colaboradorDAO;
    private final CargoDAO cargoDAO;

    public ColaboradorService(ColaboradorDAO colaboradorDAO, CargoDAO cargoDAO) {
        this.colaboradorDAO = colaboradorDAO;
        this.cargoDAO = cargoDAO;
    }

    public List<Colaborador> listarTodos() {
        return colaboradorDAO.listarTodos();
    }

    public Colaborador buscarPorId(int id) {
        Colaborador colaborador = colaboradorDAO.buscarPorId(id);
        if (colaborador == null) {
            throw new RegistroNaoEncontradoException("Colaborador #" + id + " não encontrado.");
        }
        return colaborador;
    }

    public Colaborador salvar(Colaborador colaborador) {
        validarCampos(colaborador);

        if (colaborador.getMatricula() == null || colaborador.getMatricula().trim().isEmpty()) {
            colaborador.setMatricula(gerarProximaMatricula());
        } else {
            String matriculaLimpa = colaborador.getMatricula().trim().toUpperCase();
            if (colaboradorDAO.buscarPorMatricula(matriculaLimpa) != null) {
                throw new ValidacaoException("Já existe um colaborador cadastrado com a matrícula '" + matriculaLimpa + "'.");
            }
            colaborador.setMatricula(matriculaLimpa);
        }

        colaborador.setNome(colaborador.getNome().trim());
        Colaborador salvo = colaboradorDAO.salvar(colaborador);
        return buscarPorId(salvo.getId());
    }

    public void atualizar(Colaborador colaborador) {
        buscarPorId(colaborador.getId());
        validarCampos(colaborador);

        if (colaborador.getMatricula() == null || colaborador.getMatricula().trim().isEmpty()) {
            throw new ValidacaoException("A matrícula do colaborador é obrigatória.");
        }
        String matriculaLimpa = colaborador.getMatricula().trim().toUpperCase();
        Colaborador existente = colaboradorDAO.buscarPorMatricula(matriculaLimpa);
        if (existente != null && existente.getId() != colaborador.getId()) {
            throw new ValidacaoException("Já existe outro colaborador utilizando a matrícula '" + matriculaLimpa + "'.");
        }

        colaborador.setNome(colaborador.getNome().trim());
        colaborador.setMatricula(matriculaLimpa);
        colaboradorDAO.atualizar(colaborador);
    }

    public void excluir(int id) {
        buscarPorId(id);
        if (colaboradorDAO.possuiFichas(id)) {
            throw new ValidacaoException("Não é possível excluir este colaborador pois existem fichas de EPI vinculadas a ele.");
        }
        colaboradorDAO.excluir(id);
    }

    public int contarTotal() {
        return colaboradorDAO.contarTotal();
    }

    private void validarCampos(Colaborador colaborador) {
        if (colaborador == null) {
            throw new ValidacaoException("Os dados do colaborador são obrigatórios.");
        }
        if (colaborador.getNome() == null || colaborador.getNome().trim().isEmpty()) {
            throw new ValidacaoException("O nome do colaborador é obrigatório.");
        }
        if (colaborador.getCargoId() == null || colaborador.getCargoId() <= 0) {
            throw new ValidacaoException("Selecione um cargo válido para o colaborador.");
        }
        Cargo cargo = cargoDAO.buscarPorId(colaborador.getCargoId());
        if (cargo == null) {
            throw new ValidacaoException("O cargo selecionado não existe no banco de dados.");
        }
    }

    /**
     * Gera automaticamente uma matrícula sequencial única (MAT-1001, MAT-1002, ...)
     * quando não informada no cadastro.
     */
    private String gerarProximaMatricula() {
        int numero = 1001 + colaboradorDAO.contarTotal();
        String candidata = "MAT-" + numero;
        while (colaboradorDAO.buscarPorMatricula(candidata) != null) {
            numero++;
            candidata = "MAT-" + numero;
        }
        return candidata;
    }
}
