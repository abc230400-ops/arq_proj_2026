package com.trokr.controller;

import com.trokr.dto.PropostaRequestDTO;
import com.trokr.dto.PropostaResponseDTO;
import com.trokr.model.Proposta;
import com.trokr.service.PropostaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/propostas")
@RequiredArgsConstructor
public class PropostaController {

    private final PropostaService propostaService;

    @GetMapping
    public List<PropostaResponseDTO> listar() {
        return propostaService.listarTodas().stream()
                .map(PropostaResponseDTO::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public PropostaResponseDTO buscarPorId(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PropostaResponseDTO> criar(@Valid @RequestBody PropostaRequestDTO dto) {
        Proposta salva = propostaService.criar(dto.itemId(), dto.usuarioId(), dto.propostaAnteriorId());
        return ResponseEntity.status(HttpStatus.CREATED).body(PropostaResponseDTO.fromEntity(salva));
    }

    @PatchMapping("/{id}/rascunho")
    public PropostaResponseDTO irParaRascunho(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaRascunho(id));
    }

    @PatchMapping("/{id}/homologacao")
    public PropostaResponseDTO irParaHomologacao(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaHomologacao(id));
    }

    @PatchMapping("/{id}/ativa")
    public PropostaResponseDTO irParaAtiva(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaAtiva(id));
    }

    @PatchMapping("/{id}/em-analise")
    public PropostaResponseDTO irParaEmAnalise(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaEmAnalise(id));
    }

    @PatchMapping("/{id}/negociado")
    public PropostaResponseDTO irParaNegociado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaNegociado(id));
    }

    @PatchMapping("/{id}/recusado")
    public PropostaResponseDTO irParaRecusado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaRecusado(id));
    }

    @PatchMapping("/{id}/cancelado")
    public PropostaResponseDTO irParaCancelado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaCancelado(id));
    }

    @PatchMapping("/{id}/finalizado")
    public PropostaResponseDTO irParaFinalizado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaFinalizado(id));
    }

}