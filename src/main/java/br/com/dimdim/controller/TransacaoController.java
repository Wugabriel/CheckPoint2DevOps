package br.com.dimdim.controller;

import br.com.dimdim.model.Transacao;
import br.com.dimdim.repository.ClienteRepository;
import br.com.dimdim.repository.TransacaoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    @Autowired
    private TransacaoRepository transacaoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @GetMapping
    public List<Transacao> listarTodas() {
        return transacaoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transacao> buscarPorId(@PathVariable Long id) {
        return transacaoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Transacao>> listarPorCliente(@PathVariable Long clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transacaoRepository.findByClienteId(clienteId));
    }

    @PostMapping
    public ResponseEntity<Transacao> criar(@Valid @RequestBody Transacao transacao) {
        if (transacao.getCliente() == null || transacao.getCliente().getId() == null) {
            return ResponseEntity.badRequest().build();
        }
        return clienteRepository.findById(transacao.getCliente().getId()).map(cliente -> {
            transacao.setCliente(cliente);
            Transacao salva = transacaoRepository.save(transacao);
            return ResponseEntity.status(HttpStatus.CREATED).body(salva);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transacao> atualizar(@PathVariable Long id, @Valid @RequestBody Transacao transacaoAtualizada) {
        return transacaoRepository.findById(id).map(transacao -> {
            transacao.setValor(transacaoAtualizada.getValor());
            transacao.setDescricao(transacaoAtualizada.getDescricao());
            transacao.setTipo(transacaoAtualizada.getTipo());
            transacao.setStatus(transacaoAtualizada.getStatus());
            return ResponseEntity.ok(transacaoRepository.save(transacao));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!transacaoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        transacaoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
