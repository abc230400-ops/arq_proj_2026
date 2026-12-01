package com.trokr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Dados de entrada para criar uma Proposta.
 * O usuarioId identifica quem está criando a proposta (ou a contraproposta).
 */
public record PropostaRequestDTO(

        @Schema(description = "Id do item desejado", example = "1")
        @NotNull(message = "itemId é obrigatório")
        Long itemId,

        @Schema(description = "Id do usuário que está criando a proposta", example = "2")
        @NotNull(message = "usuarioId é obrigatório")
        Long usuarioId,

        @Schema(description = "Id da proposta anterior. Só preencher se for uma contraproposta")
        Long propostaAnteriorId // opcional: se vier preenchido, é uma contraproposta
){        
}