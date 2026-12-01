package br.com.barbearia.controller;

import br.com.barbearia.repository.ServicoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/servicos")
public class ServicoController {

    private final ServicoRepository servicos;

    public ServicoController(ServicoRepository servicos) {
        this.servicos = servicos;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicos", servicos.findAll());
        return "servicos";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @RequestParam String nome,
                         @RequestParam BigDecimal preco,
                         RedirectAttributes ra) {
        if (nome.isBlank() || preco.signum() <= 0) {
            ra.addFlashAttribute("erro", "Informe um nome e um preço maior que zero.");
            return "redirect:/servicos";
        }
        servicos.findById(id).ifPresent(s -> {
            s.setNome(nome.trim());
            s.setPreco(preco);
            servicos.save(s);
        });
        ra.addFlashAttribute("ok", "Serviço atualizado.");
        return "redirect:/servicos";
    }
}