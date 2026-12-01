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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/balcao")
public class BalcaoController {

    private final AgendamentoRepository agendamentos;
    private final ServicoRepository servicos;
    private final UsuarioRepository usuarios;

    public BalcaoController(AgendamentoRepository agendamentos, ServicoRepository servicos,
                            UsuarioRepository usuarios) {
        this.agendamentos = agendamentos;
        this.servicos = servicos;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String formulario(Authentication auth, Model model) {
        Usuario logado = usuarios.findByEmail(auth.getName()).orElseThrow();
        Long barbeiroLogadoId = logado.getPerfil() == Usuario.Perfil.BARBEIRO ? logado.getId() : null;

        model.addAttribute("clientes", usuarios.findByPerfil(Usuario.Perfil.CLIENTE));
        model.addAttribute("servicos", servicos.findAll());
        model.addAttribute("barbeiros", usuarios.findByPerfil(Usuario.Perfil.BARBEIRO));
        model.addAttribute("barbeiroLogadoId", barbeiroLogadoId);
        model.addAttribute("minimo", LocalDateTime.now().withSecond(0).withNano(0).toString());
        return "balcao";
    }

    @PostMapping
    public String agendar(@RequestParam Long clienteId,
                          @RequestParam Long servicoId,
                          @RequestParam Long barbeiroId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataHora,
                          Authentication auth, RedirectAttributes ra) {
        Usuario cliente = usuarios.findById(clienteId)
                .filter(u -> u.getPerfil() == Usuario.Perfil.CLIENTE)
                .orElse(null);
        Servico servico = servicos.findById(servicoId).orElse(null);
        Usuario barbeiro = usuarios.findById(barbeiroId)
                .filter(u -> u.getPerfil() == Usuario.Perfil.BARBEIRO)
                .orElse(null);

        if (cliente == null || servico == null || barbeiro == null) {
            ra.addFlashAttribute("erro", "Cliente, serviço ou barbeiro inválido.");
            return "redirect:/balcao";
        }
        if (dataHora.isBefore(LocalDateTime.now())) {
            ra.addFlashAttribute("erro", "Não é possível agendar no passado.");
            return "redirect:/balcao";
        }
        if (agendamentos.existsByBarbeiroAndDataHoraAndStatus(barbeiro, dataHora, Agendamento.Status.AGENDADO)) {
            ra.addFlashAttribute("erro", "Esse barbeiro já tem um cliente nesse horário. Escolha outro.");
            return "redirect:/balcao";
        }

        agendamentos.save(new Agendamento(cliente, barbeiro, servico, dataHora));
        ra.addFlashAttribute("ok", "Agendamento realizado para " + cliente.getNome() + ".");

        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin/agenda" : "redirect:/barbeiro/agenda";
    }
}