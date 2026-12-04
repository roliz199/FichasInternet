package com.mikrotik.models;

public class Ficha {

	private final String pin;
	private final String estado;

	public Ficha(String pin, String estado) {
		this.pin = pin;
		this.estado = estado;
	}

	public String getPin() {
		return pin;
	}

	public String getEstado() {
		return estado;
	}
}
