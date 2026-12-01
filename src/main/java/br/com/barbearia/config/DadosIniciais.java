package br.com.barbearia.config;

import br.com.barbearia.model.Servico;
import br.com.barbearia.model.Usuario;
import br.com.barbearia.model.Usuario.Perfil;
import br.com.barbearia.repository.ServicoRepository;
import br.com.barbearia.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final ServicoRepository servicos;
    private final PasswordEncoder encoder;

    public DadosIniciais(UsuarioRepository usuarios, ServicoRepository servicos, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.servicos = servicos;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() == 0) {
            usuarios.save(new Usuario("Administrador", "admin@barbearia.com", encoder.encode("admin123"), "(84) 90000-0000", Perfil.ADMIN));
            usuarios.save(new Usuario("João", "joao@barbearia.com", encoder.encode("barbeiro123"), "(84) 91111-1111", Perfil.BARBEIRO));
            usuarios.save(new Usuario("Junin", "junin@barbearia.com", encoder.encode("barbeiro123"), "(84) 92222-2222", Perfil.BARBEIRO));
            usuarios.save(new Usuario("Cliente Teste", "cliente@teste.com", encoder.encode("cliente123"), "(84) 93333-3333", Perfil.CLIENTE));
        }
        if (servicos.count() == 0) {
            servicos.save(new Servico("Corte de cabelo", new BigDecimal("30.00")));
            servicos.save(new Servico("Barba", new BigDecimal("20.00")));
            servicos.save(new Servico("Corte + Barba", new BigDecimal("45.00")));
            servicos.save(new Servico("Sobrancelha", new BigDecimal("10.00")));
        }
    }
}