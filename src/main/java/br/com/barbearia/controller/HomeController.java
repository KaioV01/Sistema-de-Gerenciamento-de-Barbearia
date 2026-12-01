package br.com.barbearia.controller;

import br.com.barbearia.model.Usuario;
import br.com.barbearia.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public HomeController(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        for (GrantedAuthority a : auth.getAuthorities()) {
            if (a.getAuthority().equals("ROLE_ADMIN")) return "redirect:/admin/agenda";
            if (a.getAuthority().equals("ROLE_BARBEIRO")) return "redirect:/barbeiro/agenda";
        }
        return "redirect:/cliente/agendar";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() {
        return "acesso-negado";
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String nome,
                            @RequestParam String email,
                            @RequestParam(defaultValue = "") String telefone,
                            @RequestParam String senha,
                            Model model, RedirectAttributes ra) {
        email = email.trim().toLowerCase();
        String erro = null;
        if (nome.isBlank()) {
            erro = "Informe o nome.";
        } else if (senha.length() < 6) {
            erro = "A senha deve ter pelo menos 6 caracteres.";
        } else if (usuarios.existsByEmail(email)) {
            erro = "Já existe uma conta com esse e-mail.";
        }

        if (erro != null) {
            model.addAttribute("erro", erro);
            return "registro";
        }

        usuarios.save(new Usuario(nome.trim(), email, encoder.encode(senha), telefone.trim(), Usuario.Perfil.CLIENTE));
        ra.addFlashAttribute("ok", "Conta criada! Faça login para continuar.");
        return "redirect:/login";
    }
}