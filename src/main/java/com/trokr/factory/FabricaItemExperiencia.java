package com.trokr.factory;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.exception.RegraNegocioException;
import com.trokr.model.CategoriaItem;
import com.trokr.model.Item;
import com.trokr.model.ItemExperiencia;
import com.trokr.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class FabricaItemExperiencia implements FabricaDeItem {

    @Override
    public CategoriaItem categoria() {
        return CategoriaItem.EXPERIENCIA;
    }

    @Override
    public Item criar(ItemRequestDTO dados, Usuario proprietario) {
        if (dados.nivel() == null) {
            throw new RegraNegocioException("ITEM_DADOS_INCOMPLETOS", "EXPERIENCIA exige nivel");
        }
        if (dados.pesoGramas() != null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPATIVEL", "pesoGramas não é compatível com EXPERIENCIA");
        }
        if (dados.duracaoMinutos() != null) {
            throw new RegraNegocioException("ITEM_CAMPO_INCOMPATIVEL",
                    "duracaoMinutos não é compatível com EXPERIENCIA");
        }
        return ItemExperiencia.builder()
                .nome(dados.nome())
                .tipo(dados.tipo())
                .descricao(dados.descricao())
                .usuarioProprietario(proprietario)
                .nivel(dados.nivel())
                .build();
    }
}