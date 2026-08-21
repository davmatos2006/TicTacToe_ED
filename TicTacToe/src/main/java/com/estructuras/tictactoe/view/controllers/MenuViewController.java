package com.estructuras.tictactoe.view.controllers;


import com.estructuras.tictactoe.controllers.PartidaController;
import com.estructuras.tictactoe.model.game.Estadistica;
import com.estructuras.tictactoe.view.Navegacion;
import com.estructuras.tictactoe.view.Navegacion;
import com.sun.source.doctree.EscapeTree;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MenuViewController implements Initializable{

    // El nombre de la variable DEBE coincidir exactamente con el fx:id del XML
    @FXML
    private Button btnNuevaPartida;

    @FXML
    private Button btnCargarPartida;
    
    @FXML private Label lblGanX;
    @FXML private Label lblGanO;
    @FXML private Label lblEmpate;

    // El nombre del método DEBE coincidir exactamente con el onAction del XML
    @FXML
    private void iniciarNuevaPartida(ActionEvent event) {
        System.out.println("Clic detectado: Preparando nueva partida...");
        Navegacion.avanzar(event, this, "Seleccion.fxml");
    }

    @FXML
    private void cargarPartidaGuardada(ActionEvent event) {
        System.out.println("Clic detectado: Abriendo menú de guardados...");
        Navegacion.avanzar(event, this, "CargaView.fxml");
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        actualizarEstadistica();
    }
    
    
    public void actualizarEstadistica() {
        Estadistica estadistica = Estadistica.getInstance();
       lblGanX.setText("Ganados por X: " + estadistica.getVictoriasX());
        lblGanO.setText("Ganados por O: " + estadistica.getVictoriasO());
        lblEmpate.setText("Empates : " + estadistica.getEmpate()); 
    }

}
