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
@DiscriminatorValue("SERVICO")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class ItemServico extends Item {

    private Integer duracaoMinutos;

    @Override
    public CategoriaItem getCategoria() {
        return CategoriaItem.SERVICO;
    }

    @Override
    public Map<String, Object> getDetalhes() {
        return Collections.singletonMap("duracaoMinutos", duracaoMinutos);
    }

    @Override
    public void copiarDe(Item outro) {
        super.copiarDe(outro);
        if (outro instanceof ItemServico s) {
            this.duracaoMinutos = s.getDuracaoMinutos();
        }
    }
}