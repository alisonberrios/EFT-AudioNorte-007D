package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.dao.ArtistaDAO;
import cl.duoc.audionorte.dao.AudioDAO;
import cl.duoc.audionorte.dao.AudioNorteDAO;
import cl.duoc.audionorte.dao.PersistenciaException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.Optional;

public class MainController {

    @FXML private ComboBox<String> cbmTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextArea afDescripcion;
    @FXML private TextField txtCantSesiones;
    @FXML private ComboBox<String> cbmEstado;
    @FXML private TextField txtCantPistas;
    @FXML private ComboBox<String> cbmFormato;
    @FXML private ComboBox<String> cbmGenero;
    @FXML private ComboBox<String> cbmEntrega;
    @FXML private TextField txtArtista;
    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnRecargar;
    @FXML private Button btnEliminar;
    @FXML private Button btnResumen;
    @FXML private TableView<OrdenAudio> tabla;
    @FXML private TableColumn<OrdenAudio, String> colCodigo;
    @FXML private TableColumn<OrdenAudio, String> colTipo;
    @FXML private TableColumn<OrdenAudio, String> colArtista;
    @FXML private TableColumn<OrdenAudio, String> colEstado;
    @FXML private TableColumn<OrdenAudio, Number> colValor;

    private final ObservableList<OrdenAudio> datos = FXCollections.observableArrayList();
    private final AudioDAO dao = new AudioNorteDAO();
    private final ArtistaDAO artistaDAO = new ArtistaDAO();
    private OrdenAudio enEdicion;

    @FXML
    private void initialize() {
        configurarCombos();
        configurarPlaceholders();
        configurarTabla();
        actualizarCampos();
        cargarDatos();
    }

    private void configurarCombos() {
        cbmTipo.setItems(FXCollections.observableArrayList("Grabacion", "Mezcla"));
        cbmTipo.getSelectionModel().selectFirst();
        cbmTipo.valueProperty().addListener((observado, anterior, actual) -> actualizarCampos());

        cbmEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cbmEstado.getSelectionModel().selectFirst();

        cbmFormato.setItems(FXCollections.observableArrayList("Mono", "Estereo"));
        cbmGenero.setItems(FXCollections.observableArrayList("Voz", "Instrumental"));
        cbmEntrega.setItems(FXCollections.observableArrayList("Digital", "Masterizada"));
    }

    private void configurarPlaceholders() {
        txtCodigo.setPromptText("Ej: AUD-0001");
        txtArtista.setPromptText("Ej: ENT-0001 o nombre");
        afDescripcion.setPromptText("Descripción de la orden");
        txtCantSesiones.setPromptText("1 - 100");
        txtCantPistas.setPromptText("1 - 500");
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colArtista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getArtista().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularValor()));
        tabla.setItems(datos);
    }

    private void actualizarCampos() {
        String tipo = cbmTipo.getValue();
        boolean esGrabacion = "Grabacion".equals(tipo);
        boolean esMezcla = "Mezcla".equals(tipo);

        txtCantPistas.setDisable(!esGrabacion);
        cbmFormato.setDisable(!esGrabacion);
        if (!esGrabacion) {
            txtCantPistas.clear();
            cbmFormato.getSelectionModel().clearSelection();
        } else if (cbmFormato.getValue() == null) {
            cbmFormato.getSelectionModel().selectFirst();
        }

        cbmGenero.setDisable(!esMezcla);
        cbmEntrega.setDisable(!esMezcla);
        if (!esMezcla) {
            cbmGenero.getSelectionModel().clearSelection();
            cbmEntrega.getSelectionModel().clearSelection();
        } else {
            if (cbmGenero.getValue() == null) {
                cbmGenero.getSelectionModel().selectFirst();
            }
            if (cbmEntrega.getValue() == null) {
                cbmEntrega.getSelectionModel().selectFirst();
            }
        }
    }

    @FXML
    private void onAgregar() {
        try {
            OrdenAudio orden = construirOrdenDesdeFormulario();
            if (enEdicion == null) {
                dao.insertar(orden);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden registrada correctamente.");
            } else {
                dao.actualizar(orden);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden actualizada correctamente.");
            }
            limpiarFormulario();
            cargarDatos();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación / Persistencia", e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error inesperado", e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        OrdenAudio seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbmTipo.setValue(seleccionada.getTipo());
        actualizarCampos();

        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true);
        cbmTipo.setDisable(true);

        txtArtista.setText(seleccionada.getArtista().getCodigo());
        afDescripcion.setText(seleccionada.getDescripcion());
        txtCantSesiones.setText(String.valueOf(seleccionada.getCantidadSesiones()));
        cbmEstado.setValue(seleccionada.getEstado());

        if (seleccionada instanceof Grabacion g) {
            txtCantPistas.setText(String.valueOf(g.getCantidadPistas()));
            cbmFormato.setValue(capitalizar(g.getFormatoGrabacion()));
        } else if (seleccionada instanceof Mezcla m) {
            cbmGenero.setValue(capitalizar(m.getGeneroMezcla()));
            cbmEntrega.setValue(capitalizar(m.getTipoEntrega()));
        }

        btnAgregar.setText("Guardar");
    }

    @FXML
    private void onRecargar() {
        limpiarFormulario();
        cargarDatos();
    }

    @FXML
    private void onEliminar() {
        OrdenAudio seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro de eliminar la orden " + seleccionada.getCodigo() + "?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionada.getCodigo());
                if (enEdicion != null && enEdicion.getCodigo().equals(seleccionada.getCodigo())) {
                    limpiarFormulario();
                }
                cargarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Orden eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onResumen() {
        OrdenAudio seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            String detalle = seleccionada.obtenerResumen()
                    + "\n\nArtista: " + seleccionada.getArtista()
                    + "\nEstado: " + seleccionada.getEstado()
                    + "\nSesiones: " + seleccionada.getCantidadSesiones()
                    + "\nDescripción: " + seleccionada.getDescripcion();
            mostrarResumenDialogo("Resumen de Solicitud " + seleccionada.getCodigo(), detalle);
            return;
        }

        if (datos.isEmpty()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Resumen General", "No hay solicitudes registradas.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        double total = 0;
        for (OrdenAudio orden : datos) {
            sb.append(orden.obtenerResumen())
                    .append(" | Artista: ").append(orden.getArtista().getNombre())
                    .append(" | Estado: ").append(orden.getEstado())
                    .append("\n");
            total += orden.calcularValor();
        }
        sb.append("\nTotal de solicitudes: ").append(datos.size());
        sb.append("\nValor acumulado: $").append((long) total);
        mostrarResumenDialogo("Resumen General de Solicitudes", sb.toString());
    }

    private void cargarDatos() {
        try {
            datos.setAll(dao.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    private OrdenAudio construirOrdenDesdeFormulario() {
        String tipo = cbmTipo.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de orden.");
        }

        String codigo = textoLimpio(txtCodigo).toUpperCase();
        String descripcion = textoLimpio(afDescripcion);
        String estado = cbmEstado.getValue();
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un estado.");
        }

        int cantidadSesiones;
        try {
            cantidadSesiones = Integer.parseInt(textoLimpio(txtCantSesiones));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad de sesiones debe ser un número entero.");
        }

        String criterioArtista = textoLimpio(txtArtista);
        if (criterioArtista.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el código o nombre del artista.");
        }
        Artista artista = buscarArtista(criterioArtista);
        if (artista == null) {
            throw new IllegalArgumentException("No se encontró ningún artista registrado con: " + criterioArtista);
        }

        if ("Grabacion".equals(tipo)) {
            int pistas;
            try {
                pistas = Integer.parseInt(textoLimpio(txtCantPistas));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de pistas debe ser un número entero.");
            }
            if (cbmFormato.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar un formato de grabación.");
            }
            String formato = cbmFormato.getValue().toLowerCase();
            return new Grabacion(codigo, descripcion, cantidadSesiones, estado, artista, pistas, formato);
        } else if ("Mezcla".equals(tipo)) {
            if (cbmGenero.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar un género de mezcla.");
            }
            if (cbmEntrega.getValue() == null) {
                throw new IllegalArgumentException("Debe seleccionar un tipo de entrega.");
            }
            String genero = cbmGenero.getValue().toLowerCase();
            String entrega = cbmEntrega.getValue().toLowerCase();
            return new Mezcla(codigo, descripcion, cantidadSesiones, estado, artista, genero, entrega);
        }

        throw new IllegalArgumentException("Tipo de orden no válido.");
    }

    private Artista buscarArtista(String criterio) {
        Artista porCodigo = artistaDAO.buscarPorCodigo(criterio.toUpperCase());
        if (porCodigo != null) {
            return porCodigo;
        }
        for (Artista a : artistaDAO.obtenerTodos()) {
            if (a.getCodigo().equalsIgnoreCase(criterio)
                    || a.getNombre().equalsIgnoreCase(criterio)
                    || a.toString().equalsIgnoreCase(criterio)) {
                return a;
            }
        }
        return null;
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtCodigo.setDisable(false);
        cbmTipo.setDisable(false);
        btnAgregar.setText("Agregar");

        txtCodigo.clear();
        txtArtista.clear();
        afDescripcion.clear();
        txtCantSesiones.clear();
        cbmEstado.getSelectionModel().selectFirst();
        txtCantPistas.clear();
        cbmTipo.getSelectionModel().selectFirst();
        actualizarCampos();
        tabla.getSelectionModel().clearSelection();
    }

    private String capitalizar(String valor) {
        if (valor == null || valor.isEmpty()) {
            return valor;
        }
        return Character.toUpperCase(valor.charAt(0)) + valor.substring(1).toLowerCase();
    }

    private String textoLimpio(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private String textoLimpio(TextArea campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private void mostrarResumenDialogo(String titulo, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);

        TextArea area = new TextArea(contenido);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefColumnCount(45);
        area.setPrefRowCount(10);

        alerta.getDialogPane().setContent(area);
        alerta.showAndWait();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
