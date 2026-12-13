package cl.duoc.acordefino;

import cl.duoc.acordefino.controller.MainController;
import cl.duoc.acordefino.dao.InstrumentoDAOImp;
import cl.duoc.acordefino.dao.MusicoDAOImp;
import cl.duoc.acordefino.repository.AcordeFinoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase de inicio: arma el Repository con sus DAO concretos y carga la vista principal.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        AcordeFinoRepository repositorio = new AcordeFinoRepository(new InstrumentoDAOImp(), new MusicoDAOImp());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repositorio));

        Scene escena = new Scene(loader.load());
        stage.setTitle("AcordeFino — Reparación Musical");
        stage.setScene(escena);
        stage.show();
    }
}
