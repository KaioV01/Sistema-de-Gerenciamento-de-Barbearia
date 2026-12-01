package br.com.barbearia.repository;

import br.com.barbearia.model.Agendamento;
import br.com.barbearia.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    List<Agendamento> findAllByOrderByDataHoraAsc();
    List<Agendamento> findByClienteOrderByDataHoraAsc(Usuario cliente);
    List<Agendamento> findByBarbeiroOrderByDataHoraAsc(Usuario barbeiro);
    boolean existsByBarbeiroAndDataHoraAndStatus(Usuario barbeiro, LocalDateTime dataHora, Agendamento.Status status);
}