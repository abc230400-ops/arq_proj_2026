package com.trokr.controller;

import com.trokr.notificacao.SimulacaoNotificacao;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag (name = "Demo Notificação", description =
"Endpoints de demonstração para simulação de notificações")
@RestController
@RequestMapping("/demo/notificacao")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "trokr.demo.endpoints", havingValue = "true")
public class DemoNotificacaoController {

    private final SimulacaoNotificacao simulacao;

    @Operation (summary = "Simular queda do sistema", description =
     "Simula a queda do sistema, tornando-o fora do ar.")
    @PatchMapping("/fora-do-ar")
    public void derrubar() {
        simulacao.derrubar();
    }

    @Operation (summary = "Simular religamento do sistema", description =
     "Simula o religamento do sistema, tornando-o novamente disponível.")
    @PatchMapping("/no-ar")
    public void religar() {
        simulacao.religar();
    }
}