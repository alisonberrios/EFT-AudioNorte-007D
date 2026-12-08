package cl.duoc.audionorte.controller;
import cl.duoc.audionorte.dao.AudioDAO;
import cl.duoc.audionorte.dao.AudioNorteDAO;
import cl.duoc.audionorte.model.OrdenAudio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {

    @FXML private ComboBox cbmTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextArea afDescripcion;
    @FXML private TextField txtCantSesiones;
    @FXML private TextField txtEstado;
    @FXML private TextField txtCantPistas;
    @FXML private TextField txtFormato;
    @FXML private TextField txtGenero;
    @FXML private TextField txtEntrega;
    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnRecargar;
    @FXML private Button btnEliminar;
    @FXML private Button btnResumen;
    @FXML private TableView tabla;
    @FXML private TableColumn colCodigo;
    @FXML private TableColumn colTipo;
    @FXML private TableColumn colArtista;
    @FXML private TableColumn colEstado;
    @FXML private TableColumn colValor;

    private final ObservableList<OrdenAudio> datos = FXCollections.observableArrayList();
    private final AudioDAO dao = new AudioNorteDAO();
    private OrdenAudio enedicion;





}
