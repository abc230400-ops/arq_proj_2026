package com.trokr.model;

import java.util.Collections;
import java.util.Map;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("EXPERIENCIA")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class ItemExperiencia extends Item {

    @Enumerated(EnumType.STRING)
    private NivelExperiencia nivel;

    @Override
    public CategoriaItem getCategoria() {
        return CategoriaItem.EXPERIENCIA;
    }

    @Override
    public Map<String, Object> getDetalhes() {
        return Collections.singletonMap("nivel", nivel);
    }
    // usa o Collections.singletonMap pra que os itens antigos não deem erro, pois
    // ele aceita valores nulos

    @Override
    public void copiarDe(Item outro) {
        super.copiarDe(outro);
        if (outro instanceof ItemExperiencia e) {
            this.nivel = e.getNivel();
        }
    }
}