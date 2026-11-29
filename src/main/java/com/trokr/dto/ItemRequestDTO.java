package com.trokr.dto;

import com.trokr.model.CategoriaItem;
import com.trokr.model.NivelExperiencia;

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

                @NotBlank(message = "nome é obrigatório") String nome,

                @NotBlank(message = "tipo é obrigatório") String tipo,

                @NotBlank(message = "descricao é obrigatória") String descricao,

                @NotNull(message = "usuarioId é obrigatório") Long usuarioId,

                @NotNull(message = "categoria é obrigatória") CategoriaItem categoria,

                NivelExperiencia nivel,

                @Positive(message = "duracaoMinutos tem que ser maior que zero") Integer duracaoMinutos,

                @Positive (message = "pesoGramas tem que ser maior que zero") Integer pesoGramas
                /** eles usam o @Positive pra não receber numeros negativos ou zero, 
                pois se isso acontecer o produto ou serviço nao existiria e daria erro 400 */
        ) {

}
