package com.example.fichaepi.web.controller;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.service.CargoService;
import com.example.fichaepi.core.service.ColaboradorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller responsável pelo CRUD completo de Colaboradores.
 */
@Controller
@RequestMapping("/colaboradores")
public class ColaboradorController {

    private final ColaboradorService colaboradorService;
    private final CargoService cargoService;

    public ColaboradorController(ColaboradorService colaboradorService, CargoService cargoService) {
        this.colaboradorService = colaboradorService;
        this.cargoService = cargoService;
    }

    @GetMapping
    public String listar(Model model) {
        carregarTela(model, new Colaborador(), "novo", null);
        return "colaboradores";
    }

    @GetMapping("/detalhes/{id}")
    public String detalhes(@PathVariable int id, Model model) {
        Colaborador detalhe = colaboradorService.buscarPorId(id);
        carregarTela(model, new Colaborador(), "novo", detalhe);
        return "colaboradores";
    }

    @PostMapping
    public String salvar(@ModelAttribute("colaboradorForm") Colaborador colaborador,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            colaboradorService.salvar(colaborador);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Colaborador salvo com sucesso!");
            return "redirect:/colaboradores";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            carregarTela(model, colaborador, "novo", null);
            return "colaboradores";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable int id, Model model) {
        Colaborador colaborador = colaboradorService.buscarPorId(id);
        carregarTela(model, colaborador, "editar", null);
        return "colaboradores";
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable int id,
                            @ModelAttribute("colaboradorForm") Colaborador colaborador,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        colaborador.setId(id);
        try {
            colaboradorService.atualizar(colaborador);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Colaborador atualizado com sucesso!");
            return "redirect:/colaboradores";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            carregarTela(model, colaborador, "editar", null);
            return "colaboradores";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            colaboradorService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Colaborador removido com sucesso!");
        } catch (ValidacaoException ex) {
            redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        }
        return "redirect:/colaboradores";
    }

    private void carregarTela(Model model, Colaborador form, String modo, Colaborador detalhe) {
        model.addAttribute("colaboradores", colaboradorService.listarTodos());
        model.addAttribute("cargos", cargoService.listarTodos());
        model.addAttribute("colaboradorForm", form);
        model.addAttribute("modo", modo);
        model.addAttribute("colaboradorDetalhe", detalhe);
    }
}
