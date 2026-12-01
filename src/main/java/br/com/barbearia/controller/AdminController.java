package br.com.barbearia.controller;

import br.com.barbearia.model.Agendamento;
import br.com.barbearia.model.Servico;
import br.com.barbearia.model.Usuario;
import br.com.barbearia.repository.AgendamentoRepository;
import br.com.barbearia.repository.ServicoRepository;
import br.com.barbearia.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AgendamentoRepository agendamentos;
    private final ServicoRepository servicos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public AdminController(AgendamentoRepository agendamentos, ServicoRepository servicos,
                           UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.agendamentos = agendamentos;
        this.servicos = servicos;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @GetMapping("/agenda")
    public String agenda(Model model) {
        List<Agendamento> lista = agendamentos.findAllByOrderByDataHoraAsc();
        BigDecimal faturamento = lista.stream()
                .filter(a -> a.getStatus() == Agendamento.Status.CONCLUIDO)
                .map(a -> a.getServico().getPreco())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("agendamentos", lista);
        model.addAttribute("faturamento", faturamento);
        return "admin/agenda";
    }

    @PostMapping("/agenda/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes ra) {
        agendamentos.findById(id).ifPresent(a -> {
            if (a.getStatus() == Agendamento.Status.AGENDADO) {
                a.setStatus(Agendamento.Status.CANCELADO);
                agendamentos.save(a);
            }
        });
        ra.addFlashAttribute("ok", "Agendamento cancelado.");
        return "redirect:/admin/agenda";
    }

    @GetMapping("/servicos")
    public String listarServicos(Model model) {
        model.addAttribute("servicos", servicos.findAll());
        return "admin/servicos";
    }

    @PostMapping("/servicos")
    public String salvarServico(@RequestParam String nome, @RequestParam BigDecimal preco, RedirectAttributes ra) {
        if (nome.isBlank() || preco.signum() <= 0) {
            ra.addFlashAttribute("erro", "Informe um nome e um preço maior que zero.");
        } else {
            servicos.save(new Servico(nome.trim(), preco));
            ra.addFlashAttribute("ok", "Serviço cadastrado.");
        }
        return "redirect:/admin/servicos";
    }

    @PostMapping("/servicos/{id}/excluir")
    public String excluirServico(@PathVariable Long id, RedirectAttributes ra) {
        try {
            servicos.deleteById(id);
            ra.addFlashAttribute("ok", "Serviço excluído.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: o serviço já foi usado em agendamentos.");
        }
        return "redirect:/admin/servicos";
    }

    @GetMapping("/barbeiros")
    public String listarBarbeiros(Model model) {
        model.addAttribute("barbeiros", usuarios.findByPerfil(Usuario.Perfil.BARBEIRO));
        return "admin/barbeiros";
    }

    @PostMapping("/barbeiros")
    public String salvarBarbeiro(@RequestParam String nome,
                                 @RequestParam String email,
                                 @RequestParam(defaultValue = "") String telefone,
                                 @RequestParam String senha,
                                 RedirectAttributes ra) {
        email = email.trim().toLowerCase();
        if (nome.isBlank()) {
            ra.addFlashAttribute("erro", "Informe o nome.");
        } else if (senha.length() < 6) {
            ra.addFlashAttribute("erro", "A senha deve ter pelo menos 6 caracteres.");
        } else if (usuarios.existsByEmail(email)) {
            ra.addFlashAttribute("erro", "Já existe uma conta com esse e-mail.");
        } else {
            usuarios.save(new Usuario(nome.trim(), email, encoder.encode(senha), telefone.trim(), Usuario.Perfil.BARBEIRO));
            ra.addFlashAttribute("ok", "Barbeiro cadastrado.");
        }
        return "redirect:/admin/barbeiros";
    }

    @PostMapping("/barbeiros/{id}/excluir")
    public String excluirBarbeiro(@PathVariable Long id, RedirectAttributes ra) {
        try {
            usuarios.findById(id)
                    .filter(u -> u.getPerfil() == Usuario.Perfil.BARBEIRO)
                    .ifPresent(usuarios::delete);
            ra.addFlashAttribute("ok", "Barbeiro excluído.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: o barbeiro possui agendamentos.");
        }
        return "redirect:/admin/barbeiros";
    }
}