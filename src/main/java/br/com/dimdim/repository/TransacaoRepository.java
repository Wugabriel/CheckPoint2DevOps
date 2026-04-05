package br.com.dimdim.repository;

import br.com.dimdim.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByClienteId(Long clienteId);
    List<Transacao> findByTipo(String tipo);
    List<Transacao> findByStatus(String status);
}
