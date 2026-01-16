package com.tp6.main;

import com.tp6.config.HibernateUtil;
import com.tp6.controller.DashboardController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application JavaFX.
 *
 * La méthode main(...) appelle launch(...) qui déclenche le cycle de vie JavaFX :
 *   - init()   : initialisation (optionnelle)
 *   - start()  : création de la première Scene et affichage du Stage
 *   - stop()   : nettoyage avant la fermeture (ici on ferme Hibernate).
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Création du contrôleur responsable du tableau de bord
        DashboardController controller = new DashboardController();

        // La Scene est l'arbre graphique principal d'une fenêtre JavaFX
        Scene scene = controller.createMainScene(primaryStage);

        primaryStage.setTitle("TP6 - Gestion de bibliothèque (Hibernate / JavaFX)");
        primaryStage.setScene(scene);
        primaryStage.setWidth(1000);
        primaryStage.setHeight(600);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Méthode appelée automatiquement à la fermeture de la fenêtre.
        // On en profite pour fermer la SessionFactory d'Hibernate.
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

