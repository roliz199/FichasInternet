package com.mikrotik;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class loginApp extends Application{

	  @Override
	    public void start(Stage stage) throws Exception {
		  var recurso = getClass().getResource("/fxml/Login.fxml");

		  System.out.println("Ruta FXML: " + recurso);

		  if (recurso == null) {
		      throw new RuntimeException(
		              "No se encontró Login.fxml. Revisa la carpeta resources."
		      );
		  }

		  FXMLLoader loader = new FXMLLoader(recurso);

	        Scene scene = new Scene(loader.load());

	        stage.setTitle("MikroTik HotSpot Manager");
	        stage.setScene(scene);
	        stage.setResizable(false);
	        stage.show();
	    }

	    public static void main(String[] args) {
	        launch(args);
	    }
	    
}
