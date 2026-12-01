package com.trokr.controller;

import com.trokr.dto.UsuarioRequestDTO;
import com.trokr.dto.UsuarioResponseDTO;
import com.trokr.model.Usuario;
import com.trokr.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Usuários", description = 
"Cadastro e consulta de usuários")
@RestController

@ApiResponse(responseCode = "400", description = "Dados inválidos",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "Usuário não encontrado",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))

@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation (summary = "Listar todos os usuários", description =
     "Retorna uma lista de todos os usuários cadastrados no sistema.")
    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listarTodos().stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    @Operation (summary = "Buscar usuário por ID", description =
     "Retorna os detalhes de um usuário específico com base no seu ID.")
    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable Long id) {
        return UsuarioResponseDTO.fromEntity(usuarioService.buscarPorId(id));
    }

    @Operation (summary = "Criar usuário", description =
     "Cria um novo usuário no sistema.")
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setCidade(dto.cidade());

        Usuario salvo = usuarioService.criar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDTO.fromEntity(salvo));
    }

    @Operation (summary = "Atualizar usuário", description =
     "Atualiza os detalhes de um usuário existente com base no seu ID.")
    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario dadosAtualizados = new Usuario();
        dadosAtualizados.setNome(dto.nome());
        dadosAtualizados.setEmail(dto.email());
        dadosAtualizados.setCidade(dto.cidade());

        return UsuarioResponseDTO.fromEntity(usuarioService.atualizar(id, dadosAtualizados));
    }

    @Operation (summary = "Remover usuário", description =
     "Remove um usuário específico do sistema com base no seu ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        usuarioService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation (summary = "Buscar usuário por email", description =
     "Retorna os detalhes de um usuário específico com base no seu email.")
    @GetMapping("/buscar")
    public UsuarioResponseDTO buscarPorEmail(@RequestParam ("email") String email) {
        return UsuarioResponseDTO.fromEntity(usuarioService.buscarPorEmail(email));
    }

    @Operation (summary = "Buscar usuário por nome", description =
     "Retorna uma lista de usuários que correspondem ao nome informado.")
    @GetMapping("/buscar-nome")
    public List<UsuarioResponseDTO> buscarPorNome(@RequestParam("nome") String nome) {
        return usuarioService.listarPorNome(nome).stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }
}
