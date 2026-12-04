package com.mikrotik.hotspot;

import com.mikrotik.connection.RouterOSConnection;
import com.mikrotik.models.FichaDescripcion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HotspotUserAdminService {

	private final RouterOSConnection router;

	public HotspotUserAdminService(RouterOSConnection router) {
		this.router = router;
	}

	// Consultar todas las fichas
	public List<FichaDescripcion> consultarFichas() throws IOException {

		if (!router.isConnected()) {
			throw new IOException("No existe conexión con MikroTik.");
		}

		Set<String> usuariosActivos = new HashSet<>(consultarUsuariosActivos());

		List<List<String>> response = router.sendCommand("/ip/hotspot/user/print");

		List<FichaDescripcion> fichas = new ArrayList<>();

		for (List<String> registro : response) {

			String id = obtenerValor(registro, "=.id=");
			String codigo = obtenerValor(registro, "=name=");
			String perfil = obtenerValor(registro, "=profile=");			
			String comentario = obtenerValor(registro, "=comment=");

			String estado = usuariosActivos.contains(codigo) ? "En uso" : "Disponible";

			fichas.add(new FichaDescripcion(id, codigo, perfil, estado, comentario));
		}

		return fichas;
	}

	// Consultar usuarios conectados
	private List<String> consultarUsuariosActivos() throws IOException {

		List<List<String>> response = router.sendCommand("/ip/hotspot/active/print");

		List<String> usuarios = new ArrayList<>();

		for (List<String> registro : response) {

			String usuario = obtenerValor(registro, "=user=");

			if (!usuario.isEmpty()) {
				usuarios.add(usuario);
			}
		}

		return usuarios;
	}

	// Obtener una propiedad de un registro
	private String obtenerValor(List<String> registro, String propiedad) {

		for (String palabra : registro) {

			if (palabra.startsWith(propiedad)) {
				return palabra.substring(propiedad.length());
			}
		}

		return "";
	}

	// Eliminar ficha por ID interno de MikroTik
	public void eliminarFicha(String idMikrotik) throws IOException {

		if (!router.isConnected()) {
			throw new IOException("No existe conexión con MikroTik.");
		}

		if (idMikrotik == null || idMikrotik.isBlank()) {
			throw new IOException("El identificador de la ficha no es válido.");
		}

		List<List<String>> response = router.sendCommand("/ip/hotspot/user/remove", "=.id=" + idMikrotik);

		for (List<String> registro : response) {
			for (String palabra : registro) {

				if (palabra.startsWith("!trap") || palabra.startsWith("!fatal")) {

					throw new IOException("Error al eliminar ficha: " + palabra);
				}
			}
		}
	}
}
