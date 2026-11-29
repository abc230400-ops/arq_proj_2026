package com.trokr.model;

import java.util.Collections;
import java.util.Map;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("PRODUTO")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class ItemProduto extends Item {

    private Integer pesoGramas;

    @Override
    public CategoriaItem getCategoria() {
        return CategoriaItem.PRODUTO;
    }

    @Override
    public Map<String, Object> getDetalhes() {
        return Collections.singletonMap("pesoGramas", pesoGramas);
    }

    @Override
    public void copiarDe(Item outro) {
        super.copiarDe(outro);
        if (outro instanceof ItemProduto p) {
            this.pesoGramas = p.getPesoGramas();
        }
    }
}