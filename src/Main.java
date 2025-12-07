import com.budget.DATABASE;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        DATABASE Database = null;
        Database.connecter();
        Database.creerTables();


        Database.ajouterUtilisateur("user1", "Jean Dupont", "jean@email.com");
        Database.ajouterUtilisateur("user2", "Marie Martin", "marie@email.com");


        Database.voirUtilisateurs();

        FXMLLoader fxmlloader = new FXMLLoader(getClass().getResource("object.fxml"));
        Scene scene = new Scene(fxmlloader.load());
        stage.setTitle("Mon Application javaFX");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}