package com.trokr.service;

import com.trokr.exception.RecursoNaoEncontradoException;
import com.trokr.model.Item;
import com.trokr.model.Proposta;
import com.trokr.model.StatusProposta;
import com.trokr.model.Usuario;
import com.trokr.model.state.ContraProposta.EstadoRascunhoContra;
import com.trokr.repository.PropostaRepository;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trokr.event.TrocaConcluidaEvent;

@Service
@RequiredArgsConstructor
@Transactional

public class PropostaService {

    private final PropostaRepository propostaRepository;
    private final ItemService itemService;
    private final UsuarioService usuarioService;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${trokr.demo.atraso-ms:0}")
    private long atrasoDemo;

    public List<Proposta> listarTodas() {
        return propostaRepository.findAll();
    }

    public Proposta buscarPorId(Long id) {
        return propostaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "PROPOSTA_NAO_ENCONTRADA", "Proposta não encontrada com id " + id));
    }

    public Proposta criar(Long itemId, Long usuarioId, Long propostaAnteriorId) {
        Item item = itemService.buscarPorId(itemId);
        Usuario usuario = usuarioService.buscarPorId(usuarioId);

        Proposta proposta = new Proposta();
        proposta.setItem(item);
        proposta.setUsuario(usuario);

        if (propostaAnteriorId != null) {
            Proposta anterior = buscarPorId(propostaAnteriorId);
            proposta.setPropostaAnterior(anterior);
            proposta.setStatus(StatusProposta.RASCUNHO_CONTRA);
            proposta.setEstadoContra(new EstadoRascunhoContra());
            proposta.setEstadoAtual(null);
        }

        return propostaRepository.save(proposta);
    }

    public Proposta irParaRascunho(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaRascunho();
        return propostaRepository.save(proposta);
    }

    public Proposta irParaHomologacao(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaHomologacao();
        return propostaRepository.save(proposta);
    }

    public Proposta irParaAtiva(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaAtiva();
        return propostaRepository.save(proposta);
    }

    public Proposta irParaEmAnalise(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaEmAnalise();
        return propostaRepository.save(proposta);
    }

    public Proposta irParaNegociado(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaNegociado();

        if (proposta.isContraproposta()) {
            Proposta original = proposta.getPropostaAnterior();
            original.irParaNegociado();
            propostaRepository.save(original);
        }

        return propostaRepository.save(proposta);
    }

    public Proposta irParaRecusado(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaRecusado();
        return propostaRepository.save(proposta);
    }

    public Proposta irParaCancelado(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaCancelado();
        return propostaRepository.save(proposta);
    }

    public Proposta irParaFinalizado(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.irParaFinalizado();
        atrasoDeDemonstracao(); // Simula atraso de demonstração, se configurado
        if (proposta.isContraproposta()) {
            Proposta original = proposta.getPropostaAnterior();
            original.irParaFinalizado();
            propostaRepository.save(original);
        }
        Proposta salva = propostaRepository.save(proposta);

        if (proposta.isContraproposta()) {
            recusarConcorrentes(proposta);

            eventPublisher.publishEvent(new TrocaConcluidaEvent(
                    proposta.getId(),
                    proposta.getItem().getId(),
                    proposta.getPropostaAnterior().getUsuario().getId(),
                    proposta.getUsuario().getId(),
                    LocalDateTime.now()));
        }

        return salva;
    }

    private void recusarConcorrentes(Proposta aceita) {
        Long propostaOriginalId = aceita.getPropostaAnterior().getId();
        List<Proposta> concorrentes = propostaRepository.findByPropostaAnteriorId(propostaOriginalId);

        for (Proposta concorrente : concorrentes) {
            if (!concorrente.getId().equals(aceita.getId())
                    && concorrente.getStatus() != StatusProposta.RECUSADO
                    && concorrente.getStatus() != StatusProposta.CANCELADO_CONTRA) {
                concorrente.irParaRecusado();
                propostaRepository.save(concorrente);
            }
        }
    }

    private void atrasoDeDemonstracao() {
        if (atrasoDemo > 0) {
            try {
                Thread.sleep(atrasoDemo);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

}