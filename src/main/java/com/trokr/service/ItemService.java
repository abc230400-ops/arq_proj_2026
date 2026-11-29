package com.trokr.service;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.exception.RecursoNaoEncontradoException;
import com.trokr.exception.RegraNegocioException;
import com.trokr.factory.CatalogoDeFabricasDeItem;
import com.trokr.model.Item;
import com.trokr.model.Usuario;
import com.trokr.repository.ItemRepository;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final CatalogoDeFabricasDeItem catalogo;
    private final ItemRepository itemRepository;
    private final UsuarioService usuarioService;

    public List<Item> listarTodos() {
        return itemRepository.findAll();
    }

    public Item buscarPorId(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "ITEM_NAO_ENCONTRADO", "Item não encontrado com id " + id));
    }

    public Item criar(ItemRequestDTO dto) {
        Usuario dono = usuarioService.buscarPorId(dto.usuarioId());
        Item item = catalogo.criar(dto, dono);
        return itemRepository.save(item);
    }

    public Item atualizar(Long id, ItemRequestDTO dto) {
        Item existente = buscarPorId(id);
        Usuario dono = usuarioService.buscarPorId(dto.usuarioId());

        if (existente.getCategoria() != dto.categoria()) {
            throw new RegraNegocioException("ITEM_CATEGORIA_IMUTAVEL",
                    "Não é permitido alterar a categoria de um item");
        }

        Item novo = catalogo.criar(dto, dono); // a fábrica valida as regras
        existente.copiarDe(novo);
        return itemRepository.save(existente);
    }

    public void remover(Long id) {
        Item item = buscarPorId(id);
        itemRepository.delete(item);
    }

    public List<Item> listarPorNome(String nome) {
        return itemRepository.findByNomeContainingIgnoreCase(nome);
    }

    public List<Item> listarPorTipo(String tipo) {
        return itemRepository.findByTipoIgnoreCase(tipo);
    }

    public List<Item> listarPorUsuarioProprietario(Long usuarioId) {
        return itemRepository.findByUsuarioProprietarioId(usuarioId);
    }
}
