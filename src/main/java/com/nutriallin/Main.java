package com.nutriallin;


import com.nutriallin.dao.InicializadorBD;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.SincronizacionAutomaticaSupabase;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage ventana) throws Exception {


        // Creamos las tablas SQLite si no existen
        InicializadorBD.crearTablas();


        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/login.fxml"));
        Scene escena = new Scene(cargador.load());
        ConfiguracionApp.aplicar(escena);

        ventana.setTitle("NutriAllin");
        ventana.getIcons().add(new Image(getClass().getResourceAsStream("/img/icono_nutriallin.png")));
        ventana.setScene(escena);
        ventana.setMaximized(true);
        ventana.show();

        SincronizacionAutomaticaSupabase.iniciar();
    }

    @Override
    public void stop() {
        SincronizacionAutomaticaSupabase.detener();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
