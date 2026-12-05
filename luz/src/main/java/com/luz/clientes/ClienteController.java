package com.luz.clientes;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClienteController {

	private final ClienteService clienteService;

	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	@GetMapping("/api/clientes")
	public List<Cliente> buscarPorNumeroServicio(@RequestParam String numeroServicio) {
		return clienteService.buscarPorNumeroServicio(numeroServicio, 10);
	}
}
