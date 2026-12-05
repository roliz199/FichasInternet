
package com.mikrotik.models;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class FichaDescripcion {

    private final String idMikrotik;

    private final BooleanProperty seleccionada =
            new SimpleBooleanProperty(false);

    private final StringProperty codigo =
            new SimpleStringProperty();

    private final StringProperty perfil =
            new SimpleStringProperty();

    private final StringProperty estado =
            new SimpleStringProperty();

    private final StringProperty tiempo =
            new SimpleStringProperty();

    private final StringProperty precio =
            new SimpleStringProperty();

    private final StringProperty comentario =
            new SimpleStringProperty();


    // ==========================================
    // CONSTRUCTOR ORIGINAL (SE CONSERVA)
    // ==========================================

    public FichaDescripcion(
            String idMikrotik,
            String codigo,
            String perfil,
            String estado,
            String comentario) {

        this.idMikrotik = idMikrotik;

        this.codigo.set(codigo == null ? "" : codigo);
        this.perfil.set(perfil == null ? "" : perfil);
        this.estado.set(estado == null ? "" : estado);
        this.comentario.set(comentario == null ? "" : comentario);
    }


    // ==========================================
    // CONSTRUCTOR CON TIEMPO
    // ==========================================

    public FichaDescripcion(
            String idMikrotik,
            String codigo,
            String perfil,
            String estado,
            String tiempo,
            String comentario) {

        this(idMikrotik, codigo, perfil, estado, comentario);

        this.tiempo.set(tiempo == null ? "" : tiempo);
    }


    // ==========================================
    // NUEVO CONSTRUCTOR CON PRECIO
    // ==========================================

    public FichaDescripcion(
            String idMikrotik,
            String codigo,
            String perfil,
            String estado,
            String tiempo,
            String precio,
            String comentario) {

        this(idMikrotik, codigo, perfil, estado, tiempo, comentario);

        this.precio.set(precio == null ? "" : precio);
    }


    // ==========================================
    // ID MIKROTIK
    // ==========================================

    public String getIdMikrotik() {
        return idMikrotik;
    }


    // ==========================================
    // SELECCIONADA
    // ==========================================

    public boolean isSeleccionada() {
        return seleccionada.get();
    }

    public void setSeleccionada(boolean value) {
        seleccionada.set(value);
    }

    public BooleanProperty seleccionadaProperty() {
        return seleccionada;
    }


    // ==========================================
    // CODIGO
    // ==========================================

    public String getCodigo() {
        return codigo.get();
    }

    public StringProperty codigoProperty() {
        return codigo;
    }


    // ==========================================
    // PERFIL
    // ==========================================

    public String getPerfil() {
        return perfil.get();
    }

    public StringProperty perfilProperty() {
        return perfil;
    }


    // ==========================================
    // ESTADO
    // ==========================================

    public String getEstado() {
        return estado.get();
    }

    public StringProperty estadoProperty() {
        return estado;
    }


    // ==========================================
    // TIEMPO
    // ==========================================

    public String getTiempo() {
        return tiempo.get();
    }

    public void setTiempo(String value) {
        tiempo.set(value == null ? "" : value);
    }

    public StringProperty tiempoProperty() {
        return tiempo;
    }


    // ==========================================
    // PRECIO
    // ==========================================

    public String getPrecio() {
        return precio.get();
    }

    public void setPrecio(String value) {
        precio.set(value == null ? "" : value);
    }

    public StringProperty precioProperty() {
        return precio;
    }


    // ==========================================
    // COMENTARIO
    // ==========================================

    public String getComentario() {
        return comentario.get();
    }

    public StringProperty comentarioProperty() {
        return comentario;
    }

}
