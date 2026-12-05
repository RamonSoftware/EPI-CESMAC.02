package com.example.fichaepi.web.controller;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.service.CargoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller responsável pelo CRUD completo de Cargos.
 */
@Controller
@RequestMapping("/cargos")
public class CargoController {

    private final CargoService cargoService;

    public CargoController(CargoService cargoService) {
        this.cargoService = cargoService;
    }

    @GetMapping
    public String listar(Model model) {
        carregarTela(model, new Cargo(), "novo", null);
        return "cargos";
    }

    @GetMapping("/detalhes/{id}")
    public String detalhes(@PathVariable int id, Model model) {
        Cargo detalhe = cargoService.buscarPorId(id);
        carregarTela(model, new Cargo(), "novo", detalhe);
        return "cargos";
    }

    @PostMapping
    public String salvar(@ModelAttribute("cargoForm") Cargo cargo,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            cargoService.salvar(cargo);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Cargo cadastrado com sucesso!");
            return "redirect:/cargos";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            carregarTela(model, cargo, "novo", null);
            return "cargos";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model) {
        Cargo cargo = cargoService.buscarPorId(id);
        carregarTela(model, cargo, "editar", null);
        return "cargos";
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable int id,
                            @ModelAttribute("cargoForm") Cargo cargo,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        cargo.setId(id);
        try {
            cargoService.atualizar(cargo);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Cargo atualizado com sucesso!");
            return "redirect:/cargos";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            carregarTela(model, cargo, "editar", null);
            return "cargos";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            cargoService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Cargo removido com sucesso!");
        } catch (ValidacaoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/cargos";
    }

    private void carregarTela(Model model, Cargo form, String modo, Cargo detalhe) {
        model.addAttribute("cargos", cargoService.listarTodos());
        model.addAttribute("cargoForm", form);
        model.addAttribute("modo", modo);
        model.addAttribute("cargoDetalhe", detalhe);
    }
}
