package com.example.fichaepi.web.controller;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.model.StatusFicha;
import com.example.fichaepi.core.service.CargoService;
import com.example.fichaepi.core.service.ColaboradorService;
import com.example.fichaepi.core.service.EquipamentoService;
import com.example.fichaepi.core.service.FichaService;
import com.example.fichaepi.core.util.DataUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller responsável pelo Dashboard e pelo CRUD completo de Fichas de EPI.
 */
@Controller
public class FichaController {

    private final FichaService fichaService;
    private final ColaboradorService colaboradorService;
    private final CargoService cargoService;
    private final EquipamentoService equipamentoService;

    public FichaController(FichaService fichaService,
                           ColaboradorService colaboradorService,
                           CargoService cargoService,
                           EquipamentoService equipamentoService) {
        this.fichaService = fichaService;
        this.colaboradorService = colaboradorService;
        this.cargoService = cargoService;
        this.equipamentoService = equipamentoService;
    }

    /**
     * Converte campos {@link LocalDate} vindos do formulário no formato brasileiro {@code dd/MM/yyyy}.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(LocalDate.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                } else {
                    try {
                        setValue(DataUtil.parse(text, "Data"));
                    } catch (ValidacaoException ex) {
                        throw new IllegalArgumentException(ex.getMessage(), ex);
                    }
                }
            }

            @Override
            public String getAsText() {
                LocalDate data = (LocalDate) getValue();
                return data != null ? DataUtil.formatar(data) : "";
            }
        });
    }

    @GetMapping("/")
    public String index(Model model) {
        Map<StatusFicha, Integer> porStatus = fichaService.contarPorStatus();
        Map<String, Integer> fichasPorCategoria = fichaService.contarPorCategoriaEquipamento();
        List<FichaEpi> recentes = fichaService.listarRecentes(5);

        model.addAttribute("total", fichaService.contarTotal());
        model.addAttribute("totalAtivos", porStatus.getOrDefault(StatusFicha.ATIVO, 0));
        model.addAttribute("totalVencidos", porStatus.getOrDefault(StatusFicha.VENCIDO, 0));
        model.addAttribute("totalColaboradores", colaboradorService.contarTotal());
        model.addAttribute("totalEquipamentos", equipamentoService.contarTotal());
        model.addAttribute("totalCargos", cargoService.contarTotal());
        model.addAttribute("fichasPorCategoria", fichasPorCategoria);
        model.addAttribute("fichasRecentes", recentes);
        return "index";
    }

    @GetMapping("/fichas")
    public String listar(@RequestParam(value = "busca", required = false) String busca, Model model) {
        List<FichaEpi> fichas = fichaService.buscar(busca);
        model.addAttribute("fichas", fichas);
        model.addAttribute("busca", busca);
        return "listagem";
    }

    @GetMapping("/fichas/novo")
    public String novaFicha(Model model) {
        FichaEpi ficha = new FichaEpi();
        ficha.setDataEntrega(LocalDate.now());
        prepararFormulario(model, ficha, "novo");
        return "cadastro";
    }

    @PostMapping("/fichas")
    public String salvarFicha(@ModelAttribute("ficha") FichaEpi ficha,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mensagemErro", extrairErroData(bindingResult));
            prepararFormulario(model, ficha, "novo");
            return "cadastro";
        }
        try {
            fichaService.salvar(ficha);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Ficha cadastrada com sucesso!");
            return "redirect:/fichas";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            prepararFormulario(model, ficha, "novo");
            return "cadastro";
        }
    }

    @GetMapping("/fichas/detalhes/{id}")
    public String detalhes(@PathVariable int id, Model model) {
        model.addAttribute("ficha", fichaService.buscarPorId(id));
        return "detalhes";
    }

    @GetMapping("/fichas/editar/{id}")
    public String editarFicha(@PathVariable int id, Model model) {
        FichaEpi ficha = fichaService.buscarPorId(id);
        prepararFormulario(model, ficha, "editar");
        return "cadastro";
    }

    @PostMapping("/fichas/atualizar/{id}")
    public String atualizarFicha(@PathVariable int id,
                                 @ModelAttribute("ficha") FichaEpi ficha,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        ficha.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("mensagemErro", extrairErroData(bindingResult));
            prepararFormulario(model, ficha, "editar");
            return "cadastro";
        }
        try {
            fichaService.atualizar(ficha);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Ficha atualizada com sucesso!");
            return "redirect:/fichas";
        } catch (ValidacaoException ex) {
            model.addAttribute("mensagemErro", ex.getMessage());
            prepararFormulario(model, ficha, "editar");
            return "cadastro";
        }
    }

    @PostMapping("/fichas/excluir/{id}")
    public String excluirFicha(@PathVariable int id, RedirectAttributes redirectAttributes) {
        fichaService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Ficha removida com sucesso!");
        return "redirect:/fichas";
    }

    private void prepararFormulario(Model model, FichaEpi ficha, String modo) {
        model.addAttribute("ficha", ficha);
        model.addAttribute("modo", modo);
        model.addAttribute("colaboradores", colaboradorService.listarTodos());
        model.addAttribute("equipamentos", equipamentoService.listarTodos());
    }

    private String extrairErroData(BindingResult bindingResult) {
        if (bindingResult.hasFieldErrors("dataEntrega")) {
            return "Data de entrega inválida. Use o formato dd/MM/aaaa.";
        }
        if (bindingResult.hasFieldErrors("validade")) {
            return "Data de validade inválida. Use o formato dd/MM/aaaa.";
        }
        return "Verifique os dados informados no formulário.";
    }
}
