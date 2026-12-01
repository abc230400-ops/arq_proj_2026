package com.trokr.dto;

import com.trokr.model.CategoriaItem;
import com.trokr.model.NivelExperiencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Dados de entrada para criar/atualizar um Item.
 * O item precisa informar o id do usuário dono no corpo da requisição,
 * já que ainda não existe autenticação para inferir isso a partir de quem
 * está logado.
 */
public record ItemRequestDTO(

               @Schema(description = "Nome do item", example = "Bicicleta aro 26")
                @NotBlank(message = "nome é obrigatório") String nome,

                @Schema(description = "Tipo do item", example = "Bicicleta")
                @NotBlank(message = "tipo é obrigatório") String tipo,

                @Schema(description = "Descrição do item", example = "Bicicleta em ótimo estado, pouco usada")
                @NotBlank(message = "descricao é obrigatória") String descricao,

                @Schema(description = "Id do usuário dono do item", example = "1")
                @NotNull(message = "usuarioId é obrigatório") Long usuarioId,

                @Schema(description = "Categoria do item (não pode mudar depois de criado)", example = "PRODUTO")
                @NotNull(message = "categoria é obrigatória") CategoriaItem categoria,

                @Schema(description = "Nível de experiência (só para EXPERIENCIA)")
                NivelExperiencia nivel,

                @Schema(description = "Duração em minutos (só para SERVICO)")
                @Positive(message = "duracaoMinutos tem que ser maior que zero") Integer duracaoMinutos,

                @Schema(description = "Peso em gramas (só para PRODUTO)", example = "12000")
                @Positive(message = "pesoGramas tem que ser maior que zero") Integer pesoGramas
                /** eles usam o @Positive pra não receber numeros negativos ou zero, 
                pois se isso acontecer o produto ou serviço nao existiria e daria erro 400 */
        ) {

}
