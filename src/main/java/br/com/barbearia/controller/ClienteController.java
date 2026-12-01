package br.com.barbearia.controller;

import br.com.barbearia.model.Agendamento;
import br.com.barbearia.model.Servico;
import br.com.barbearia.model.Usuario;
import br.com.barbearia.repository.AgendamentoRepository;
import br.com.barbearia.repository.ServicoRepository;
import br.com.barbearia.repository.UsuarioRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    private final AgendamentoRepository agendamentos;
    private final ServicoRepository servicos;
    private final UsuarioRepository usuarios;

    public ClienteController(AgendamentoRepository agendamentos, ServicoRepository servicos,
                             UsuarioRepository usuarios) {
        this.agendamentos = agendamentos;
        this.servicos = servicos;
        this.usuarios = usuarios;
    }

    @GetMapping("/agendar")
    public String formulario(Model model) {
        model.addAttribute("servicos", servicos.findAll());
        model.addAttribute("barbeiros", usuarios.findByPerfil(Usuario.Perfil.BARBEIRO));
        model.addAttribute("minimo", LocalDateTime.now().withSecond(0).withNano(0).toString());
        return "cliente/agendar";
    }

    @PostMapping("/agendar")
    public String agendar(@RequestParam Long servicoId,
                          @RequestParam Long barbeiroId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataHora,
                          Authentication auth, RedirectAttributes ra) {
        Usuario cliente = usuarios.findByEmail(auth.getName()).orElseThrow();
        Servico servico = servicos.findById(servicoId).orElse(null);
        Usuario barbeiro = usuarios.findById(barbeiroId)
                .filter(u -> u.getPerfil() == Usuario.Perfil.BARBEIRO)
                .orElse(null);

        if (servico == null || barbeiro == null) {
            ra.addFlashAttribute("erro", "Serviço ou barbeiro inválido.");
            return "redirect:/cliente/agendar";
        }
        if (dataHora.isBefore(LocalDateTime.now())) {
            ra.addFlashAttribute("erro", "Não é possível agendar no passado.");
            return "redirect:/cliente/agendar";
        }
        if (agendamentos.existsByBarbeiroAndDataHoraAndStatus(barbeiro, dataHora, Agendamento.Status.AGENDADO)) {
            ra.addFlashAttribute("erro", "Esse barbeiro já tem um cliente nesse horário. Escolha outro.");
            return "redirect:/cliente/agendar";
        }

        agendamentos.save(new Agendamento(cliente, barbeiro, servico, dataHora));
        ra.addFlashAttribute("ok", "Agendamento realizado com sucesso!");
        return "redirect:/cliente/meus";
    }

    @GetMapping("/meus")
    public String meus(Authentication auth, Model model) {
        Usuario cliente = usuarios.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("agendamentos", agendamentos.findByClienteOrderByDataHoraAsc(cliente));
        return "cliente/meus";
    }

    @PostMapping("/meus/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Usuario cliente = usuarios.findByEmail(auth.getName()).orElseThrow();
        agendamentos.findById(id)
                .filter(a -> a.getCliente().getId().equals(cliente.getId()))
                .filter(a -> a.getStatus() == Agendamento.Status.AGENDADO)
                .ifPresent(a -> {
                    a.setStatus(Agendamento.Status.CANCELADO);
                    agendamentos.save(a);
                });
        ra.addFlashAttribute("ok", "Agendamento cancelado.");
        return "redirect:/cliente/meus";
    }
}