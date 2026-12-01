package com.trokr.controller;

import com.trokr.dto.PropostaRequestDTO;
import com.trokr.dto.PropostaResponseDTO;
import com.trokr.model.Proposta;
import com.trokr.service.PropostaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag (name = "Propostas", description =
"Cadastro e consulta de propostas")
@RestController
@ApiResponse(responseCode = "404", description = "Não encontrado",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "409", description = "Ação não permitida no estado atual da proposta",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))
@RequestMapping("/propostas")
@RequiredArgsConstructor
public class PropostaController {

    private final PropostaService propostaService;

    @Operation (summary = "Listar todas as propostas", description =
     "Retorna uma lista de todas as propostas cadastradas no sistema.")
    @GetMapping
    public List<PropostaResponseDTO> listar() {
        return propostaService.listarTodas().stream()
                .map(PropostaResponseDTO::fromEntity)
                .toList();
    }

    @Operation (summary = "Buscar proposta por ID", description =
     "Retorna os detalhes de uma proposta específica com base no seu ID.")
    @GetMapping("/{id}")
    public PropostaResponseDTO buscarPorId(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.buscarPorId(id));
    }

    @Operation (summary = "Criar proposta", description =
     "Cria uma nova proposta no sistema.")
    @PostMapping
    public ResponseEntity<PropostaResponseDTO> criar(@Valid @RequestBody PropostaRequestDTO dto) {
        Proposta salva = propostaService.criar(dto.itemId(), dto.usuarioId(), dto.propostaAnteriorId());
        return ResponseEntity.status(HttpStatus.CREATED).body(PropostaResponseDTO.fromEntity(salva));
    }

    @Operation (summary = "Alterar status da proposta", description =
     "Altera o status de uma proposta específica com base no seu ID.")
    @PatchMapping("/{id}/rascunho")
    public PropostaResponseDTO irParaRascunho(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaRascunho(id));
    }

    @Operation (summary = "Ir para homologação", description =
     "Altera o status de uma proposta para 'Homologação' com base no seu ID.")
    @PatchMapping("/{id}/homologacao")
    public PropostaResponseDTO irParaHomologacao(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaHomologacao(id));
    }

    @Operation (summary = "Ir para ativa", description =
     "Altera o status de uma proposta para 'Ativa' com base no seu ID.")
    @PatchMapping("/{id}/ativa")
    public PropostaResponseDTO irParaAtiva(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaAtiva(id));
    }

    @Operation (summary = "Ir para em análise", description =
     "Altera o status de uma proposta para 'Em Análise' com base no seu ID.")
    @PatchMapping("/{id}/em-analise")
    public PropostaResponseDTO irParaEmAnalise(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaEmAnalise(id));
    }

    @Operation (summary = "Ir para negociado", description =
     "Altera o status de uma proposta para 'Negociado' com base no seu ID.")
    @PatchMapping("/{id}/negociado")
    public PropostaResponseDTO irParaNegociado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaNegociado(id));
    }

    @Operation (summary = "Ir para recusado", description =
     "Altera o status de uma proposta para 'Recusado' com base no seu ID.")
    @PatchMapping("/{id}/recusado")
    public PropostaResponseDTO irParaRecusado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaRecusado(id));
    }

    @Operation (summary = "Ir para cancelado", description =
     "Altera o status de uma proposta para 'Cancelado' com base no seu ID.")
    @PatchMapping("/{id}/cancelado")
    public PropostaResponseDTO irParaCancelado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaCancelado(id));
    }

    @Operation (summary = "Ir para finalizado", description =
     "Altera o status de uma proposta para 'Finalizado' com base no seu ID.")
    @PatchMapping("/{id}/finalizado")
    public PropostaResponseDTO irParaFinalizado(@PathVariable Long id) {
        return PropostaResponseDTO.fromEntity(propostaService.irParaFinalizado(id));
    }

}