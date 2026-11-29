package com.trokr.factory;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.exception.RegraNegocioException;
import com.trokr.model.CategoriaItem;
import com.trokr.model.Item;
import com.trokr.model.ItemProduto;
import com.trokr.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class FabricaItemProduto implements FabricaDeItem {

    @Override
    public CategoriaItem categoria() {
        return CategoriaItem.PRODUTO;
    }

    @Override
    public Item criar(ItemRequestDTO dados, Usuario proprietario) {
        if (dados.pesoGramas() == null) {
            throw new RegraNegocioException("ITEM_DADOS_INCOMPLETOS", "PRODUTO exige pesoGramas");
        }
        if (dados.duracaoMinutos() != null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPATIVEL", "duracaoMinutos não é compatível com PRODUTO");
        }
        if (dados.nivel() != null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPATIVEL", "nivel não é compatível com PRODUTO");
        }
        return ItemProduto.builder()
                .nome(dados.nome())
                .tipo(dados.tipo())
                .descricao(dados.descricao())
                .usuarioProprietario(proprietario)
                .pesoGramas(dados.pesoGramas())
                .build();
    }
}