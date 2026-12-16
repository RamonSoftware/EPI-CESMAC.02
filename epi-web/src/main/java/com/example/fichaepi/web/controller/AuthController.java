package com.example.fichaepi.web.controller;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioService usuarioService, PasswordEncoder passwordEncoder) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String cadastroForm() {
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome,
                            @RequestParam String email,
                            @RequestParam String senha,
                            @RequestParam String confirmarSenha,
                            Model model) {
        try {
            if (!senha.equals(confirmarSenha)) {
                throw new ValidacaoException("As senhas não conferem.");
            }
            if (senha.length() < 6) {
                throw new ValidacaoException("A senha deve ter ao menos 6 caracteres.");
            }
            String hash = passwordEncoder.encode(senha);
            usuarioService.cadastrar(nome, email, hash);
            return "redirect:/auth/login?cadastroOk";
        } catch (ValidacaoException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "auth/cadastro";
        }
    }
}
