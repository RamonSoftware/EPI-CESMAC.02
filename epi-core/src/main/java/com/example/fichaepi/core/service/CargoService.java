package com.example.fichaepi.core.service;

import com.example.fichaepi.core.dao.CargoDAO;
import com.example.fichaepi.core.exception.RegistroNaoEncontradoException;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Cargo;

import java.util.List;

/**
 * Camada de serviço para regras de negócio e validações de {@link Cargo}.
 */
public class CargoService {

    private final CargoDAO cargoDAO;

    public CargoService(CargoDAO cargoDAO) {
        this.cargoDAO = cargoDAO;
    }

    public List<Cargo> listarTodos() {
        return cargoDAO.listarTodos();
    }

    public Cargo buscarPorId(int id) {
        Cargo cargo = cargoDAO.buscarPorId(id);
        if (cargo == null) {
            throw new RegistroNaoEncontradoException("Cargo #" + id + " não encontrado.");
        }
        return cargo;
    }

    public Cargo salvar(Cargo cargo) {
        validarCampos(cargo);
        Cargo existente = cargoDAO.buscarPorNome(cargo.getNome());
        if (existente != null) {
            throw new ValidacaoException("Já existe um cargo cadastrado com o nome '" + cargo.getNome().trim() + "'.");
        }
        cargo.setNome(cargo.getNome().trim());
        cargo.setDepartamento(cargo.getDepartamento().trim());
        return cargoDAO.salvar(cargo);
    }

    public void atualizar(Cargo cargo) {
        buscarPorId(cargo.getId());
        validarCampos(cargo);

        Cargo existente = cargoDAO.buscarPorNome(cargo.getNome());
        if (existente != null && existente.getId() != cargo.getId()) {
            throw new ValidacaoException("Já existe outro cargo cadastrado com o nome '" + cargo.getNome().trim() + "'.");
        }
        cargo.setNome(cargo.getNome().trim());
        cargo.setDepartamento(cargo.getDepartamento().trim());
        cargoDAO.atualizar(cargo);
    }

    public void excluir(int id) {
        buscarPorId(id);
        if (cargoDAO.possuiColaboradores(id)) {
            throw new ValidacaoException("Não é possível excluir este cargo pois existem colaboradores vinculados a ele.");
        }
        cargoDAO.excluir(id);
    }

    public int contarTotal() {
        return cargoDAO.contarTotal();
    }

    private void validarCampos(Cargo cargo) {
        if (cargo == null) {
            throw new ValidacaoException("Os dados do cargo são obrigatórios.");
        }
        if (cargo.getNome() == null || cargo.getNome().trim().isEmpty()) {
            throw new ValidacaoException("O nome do cargo é obrigatório.");
        }
        if (cargo.getDepartamento() == null || cargo.getDepartamento().trim().isEmpty()) {
            throw new ValidacaoException("O departamento do cargo é obrigatório.");
        }
    }
}
