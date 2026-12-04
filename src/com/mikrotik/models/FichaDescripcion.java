
package com.mikrotik.models;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class FichaDescripcion {

	private final String idMikrotik;

	private final BooleanProperty seleccionada = new SimpleBooleanProperty(false);

	private final StringProperty codigo = new SimpleStringProperty();
	private final StringProperty perfil = new SimpleStringProperty();
	private final StringProperty estado = new SimpleStringProperty();
	private final StringProperty comentario = new SimpleStringProperty();

	public FichaDescripcion(String idMikrotik, String codigo, String perfil, String estado,
			String comentario) {

		this.idMikrotik = idMikrotik;
		this.codigo.set(codigo == null ? "" : codigo);
		this.perfil.set(perfil == null ? "" : perfil);
		this.estado.set(estado == null ? "" : estado);		
		this.comentario.set(comentario == null ? "" : comentario);
	}

	public String getIdMikrotik() {
		return idMikrotik;
	}

	public boolean isSeleccionada() {
		return seleccionada.get();
	}

	public void setSeleccionada(boolean value) {
		seleccionada.set(value);
	}

	public BooleanProperty seleccionadaProperty() {
		return seleccionada;
	}

	public String getCodigo() {
		return codigo.get();
	}

	public StringProperty codigoProperty() {
		return codigo;
	}

	public String getPerfil() {
		return perfil.get();
	}

	public StringProperty perfilProperty() {
		return perfil;
	}

	public String getEstado() {
		return estado.get();
	}

	public StringProperty estadoProperty() {
		return estado;
	}

	public String getComentario() {
		return comentario.get();
	}

	public StringProperty comentarioProperty() {
		return comentario;
	}
}
