package com.trokr.factory;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.exception.RegraNegocioException;
import com.trokr.model.CategoriaItem;
import com.trokr.model.Item;
import com.trokr.model.ItemServico;
import com.trokr.model.Usuario;

import org.springframework.stereotype.Component;

@Component
public class FabricaItemServico implements FabricaDeItem {

    @Override
    public CategoriaItem categoria() {
        return CategoriaItem.SERVICO;
    }

    @Override
    public Item criar(ItemRequestDTO dados, Usuario proprietario) {
        if (dados.nivel() != null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPATIVEL", "nivel não é compativel com SERVICO");
        }
        if (dados.pesoGramas() != null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPATIVEL", "pesoGramas não é compatível com SERVICO");
        }
        if (dados.duracaoMinutos() == null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPLETOS", "SERVICO exige duracaoMinutos");
        }
        
        return ItemServico.builder()
                .nome(dados.nome())
                .tipo(dados.tipo())
                .descricao(dados.descricao())
                .usuarioProprietario(proprietario)
                .duracaoMinutos(dados.duracaoMinutos())
                .build();
    }
}