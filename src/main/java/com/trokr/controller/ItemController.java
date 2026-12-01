package com.trokr.controller;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.dto.ItemResponseDTO;
import com.trokr.model.Item;
import com.trokr.service.ItemService;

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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag (name = "Itens", description =
"Cadastro e consulta de itens")
@RestController

@ApiResponse(responseCode = "400", description = "Dados inválidos",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "Item ou usuário não encontrado",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "422", description = "Regra de negócio violada",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))

@RequestMapping("/itens")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @Operation (summary = "Listar todos os itens", description =
     "Retorna uma lista de todos os itens cadastrados no sistema.")
    @GetMapping
    public List<ItemResponseDTO> listar() {
        return itemService.listarTodos().stream()
                .map(ItemResponseDTO::fromEntity)
                .toList();
    }

    @Operation (summary = "Buscar item por ID", description =
     "Retorna os detalhes de um item específico com base no seu ID.")
    @GetMapping("/{id}")
    public ItemResponseDTO buscarPorId(@PathVariable Long id) {
        return ItemResponseDTO.fromEntity(itemService.buscarPorId(id));
    }

    @Operation (summary = "Criar item", description =
     "Cria um novo item no sistema.")
    @PostMapping
    public ResponseEntity<ItemResponseDTO> criar(@Valid @RequestBody ItemRequestDTO dto) {
        Item salvo = itemService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ItemResponseDTO.fromEntity(salvo));
    }

    @Operation (summary = "Atualizar item", description =
     "Atualiza os detalhes de um item existente com base no seu ID.")
    @PutMapping("/{id}")
    public ItemResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody ItemRequestDTO dto) {
        return ItemResponseDTO.fromEntity(itemService.atualizar(id, dto));
    }

    @Operation (summary = "Remover item", description =
     "Remove um item específico do sistema com base no seu ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        itemService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation (summary = "Buscar item por nome", description =
     "Retorna uma lista de itens que correspondem ao nome informado.")
    @GetMapping("/buscar")
    public List<ItemResponseDTO> listarPorNome(@RequestParam("nome") String nome) {
        return itemService.listarPorNome(nome).stream()
                .map(ItemResponseDTO::fromEntity)
                .toList();
    }
    
    @Operation (summary = "Buscar item por tipo", description =
     "Retorna uma lista de itens que correspondem ao tipo informado.")
    @GetMapping("/buscar-tipo")
    public List<ItemResponseDTO> listarPorTipo(@RequestParam("tipo") String tipo) {
        return itemService.listarPorTipo(tipo).stream()
                .map(ItemResponseDTO::fromEntity)
                .toList();
    }

    @Operation (summary = "Buscar itens por usuário proprietário", description =
     "Retorna uma lista de itens que pertencem a um usuário específico.")
    @GetMapping("/buscar-itens-usuario/{id}")
    public List<ItemResponseDTO> listarPorProprietario(@PathVariable Long id) {
        return itemService.listarPorUsuarioProprietario(id).stream()
                .map(ItemResponseDTO::fromEntity)
                .toList();
    }

}
