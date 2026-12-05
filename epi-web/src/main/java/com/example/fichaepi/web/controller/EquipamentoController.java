package com.example.fichaepi.web.controller;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.service.EquipamentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller responsável pelo CRUD completo de Equipamentos (EPIs).
 */
@Controller
@RequestMapping("/equipamentos")
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    public EquipamentoController(EquipamentoService equipamentoService) {
        this.equipamentoService = equipamentoService;
    }

    @GetMapping
    public String listar(Model model) {
        carregarTela(model, new Equipamento(), "novo", null);
        return "equipamentos";
    }

    @GetMapping("/detalhes/{id}")
    public String detalhes(@PathVariable int id, Model model) {
        Equipamento detalhe = equipamentoService.buscarPorId(id);
        carregarTela(model, new Equipamento(), "novo", detalhe);
        return "equipamentos";
    }

    @PostMapping
    public String salvar(@ModelAttribute("equipamentoForm") Equipamento equipamento,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            equipamentoService.salvar(equipamento);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Equipamento cadastrado com sucesso!");
            return "redirect:/equipamentos";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            carregarTela(model, equipamento, "novo", null);
            return "equipamentos";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model) {
        Equipamento equipamento = equipamentoService.buscarPorId(id);
        carregarTela(model, equipamento, "editar", null);
        return "equipamentos";
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable int id,
                            @ModelAttribute("equipamentoForm") Equipamento equipamento,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        equipamento.setId(id);
        try {
            equipamentoService.atualizar(equipamento);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Equipamento atualizado com sucesso!");
            return "redirect:/equipamentos";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            carregarTela(model, equipamento, "editar", null);
            return "equipamentos";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            equipamentoService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Equipamento removido com sucesso!");
        } catch (ValidacaoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/equipamentos";
    }

    private void carregarTela(Model model, Equipamento form, String modo, Equipamento detalhe) {
        model.addAttribute("equipamentos", equipamentoService.listarTodos());
        model.addAttribute("equipamentoForm", form);
        model.addAttribute("modo", modo);
        model.addAttribute("equipamentoDetalhe", detalhe);
    }
}
