package br.com.barbearia.controller;

import br.com.barbearia.model.Agendamento;
import br.com.barbearia.model.Usuario;
import br.com.barbearia.repository.AgendamentoRepository;
import br.com.barbearia.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/barbeiro")
public class BarbeiroController {

    private final AgendamentoRepository agendamentos;
    private final UsuarioRepository usuarios;

    public BarbeiroController(AgendamentoRepository agendamentos, UsuarioRepository usuarios) {
        this.agendamentos = agendamentos;
        this.usuarios = usuarios;
    }

    @GetMapping("/agenda")
    public String agenda(Authentication auth, Model model) {
        Usuario barbeiro = usuarios.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("nome", barbeiro.getNome());
        model.addAttribute("agendamentos", agendamentos.findByBarbeiroOrderByDataHoraAsc(barbeiro));
        return "barbeiro/agenda";
    }

    @PostMapping("/agenda/{id}/concluir")
    public String concluir(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        alterar(id, auth, Agendamento.Status.CONCLUIDO);
        ra.addFlashAttribute("ok", "Atendimento concluído.");
        return "redirect:/barbeiro/agenda";
    }

    @PostMapping("/agenda/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        alterar(id, auth, Agendamento.Status.CANCELADO);
        ra.addFlashAttribute("ok", "Agendamento cancelado.");
        return "redirect:/barbeiro/agenda";
    }

    private void alterar(Long id, Authentication auth, Agendamento.Status novoStatus) {
        Usuario barbeiro = usuarios.findByEmail(auth.getName()).orElseThrow();
        agendamentos.findById(id)
                .filter(a -> a.getBarbeiro().getId().equals(barbeiro.getId()))
                .filter(a -> a.getStatus() == Agendamento.Status.AGENDADO)
                .ifPresent(a -> {
                    a.setStatus(novoStatus);
                    agendamentos.save(a);
                });
    }
}