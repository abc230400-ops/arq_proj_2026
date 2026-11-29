package com.trokr.dto;

import com.trokr.model.CategoriaItem;
import com.trokr.model.Item;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Dados de saída de um Item. Os dados do dono são achatados aqui
 * (usuarioId/usuarioNome) para manter o DTO simples, em vez de criar mais
 * uma classe aninhada só para isso.
 */
public record ItemResponseDTO(
        Long id,
        String nome,
        String tipo,
        String descricao,
        Long usuarioId,
        String usuarioNome,
        LocalDateTime dataCriacao,
        CategoriaItem categoria,
        Map<String, Object> detalhes) {

    public static ItemResponseDTO fromEntity(Item item) {
        return new ItemResponseDTO(
                item.getId(),
                item.getNome(),
                item.getTipo(),
                item.getDescricao(),
                item.getUsuarioProprietario().getId(),
                item.getUsuarioProprietario().getNome(),
                item.getDataCriacao(),
                item.getCategoria(),
                item.getDetalhes()
        );
    }
}
