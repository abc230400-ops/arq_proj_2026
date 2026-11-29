package com.trokr.factory;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.model.CategoriaItem;
import com.trokr.model.Item;
import com.trokr.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CatalogoDeFabricasDeItem {

    private final Map<CategoriaItem, FabricaDeItem> fabricas;

    public CatalogoDeFabricasDeItem(List<FabricaDeItem> listaDeFabricas) {
        this.fabricas = listaDeFabricas.stream()
                .collect(Collectors.toMap(FabricaDeItem::categoria, f -> f));
    }

    public Item criar(ItemRequestDTO dados, Usuario proprietario) {
        return fabricas.get(dados.categoria()).criar(dados, proprietario);
    }
}