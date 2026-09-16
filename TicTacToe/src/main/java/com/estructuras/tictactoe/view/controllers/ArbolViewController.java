package com.estructuras.tictactoe.view.controllers;

import java.util.HashMap;
import java.util.Map;

import com.estructuras.tictactoe.model.game.Simbolo;
import com.estructuras.tictactoe.model.game.Tablero;
import com.estructuras.tictactoe.view.NodoVisual;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class ArbolViewController {
    private static final double CARD_WIDTH = 160;
    private static final double CARD_HEIGHT = 150;
    private static final double H_GAP = 50;
    private static final double V_GAP = 190;

    private final Pane arbolPanel;
    private NodoVisual nodoVisualRaiz;
    private NodoVisual nodoActual;
    private final Map<String, NodoVisual> nodosPorEstado;
    private String ultimoEstadoSerializado;

    public ArbolViewController(Pane arbolPanel) {
        this.arbolPanel = arbolPanel;
        this.nodosPorEstado = new HashMap<>();
        this.nodoVisualRaiz = new NodoVisual("Inicio", Simbolo.V, null, new Tablero(), 0);
        this.nodoActual = this.nodoVisualRaiz;
        this.nodosPorEstado.put(serializarTablero(new Tablero()), this.nodoVisualRaiz);
        this.ultimoEstadoSerializado = serializarTablero(new Tablero());
        renderizar();
    }

    public void actualizarDesdeEstado(Tablero tablero, Simbolo turnoActual) {
        if (tablero == null) {
            return;
        }

        String estadoActual = serializarTablero(tablero);
        if (estadoActual.equals(ultimoEstadoSerializado)) {
            return;
        }

        if (nodoActual == null) {
            nodoActual = nodoVisualRaiz;
        }

        Simbolo jugadorDelNodo = (turnoActual == null || turnoActual == Simbolo.V)
            ? (nodoActual != null && nodoActual.getJugador() != null ? nodoActual.getJugador() : Simbolo.X)
            : turnoActual;

        NodoVisual nuevoNodo = new NodoVisual(
            "Estado " + (nodoVisualRaiz.getHijos().size() + 1),
            jugadorDelNodo,
            null,
            tablero.clone(),
            0
        );
        nodoActual.agregarHijo(nuevoNodo);
        nodoActual = nuevoNodo;
        nodosPorEstado.putIfAbsent(estadoActual, nuevoNodo);
        ultimoEstadoSerializado = estadoActual;

        renderizar();
    }

    public void limpiar() {
        this.nodoVisualRaiz = new NodoVisual("Inicio", Simbolo.V, null, new Tablero(), 0);
        this.nodoActual = this.nodoVisualRaiz;
        this.nodosPorEstado.clear();
        this.ultimoEstadoSerializado = serializarTablero(new Tablero());
        renderizar();
    }

    private void renderizar() {
        arbolPanel.getChildren().clear();

        if (nodoVisualRaiz == null) {
            return;
        }

        double anchoTotal = calcularAnchoSubarbol(nodoVisualRaiz);
        double xInicio = Math.max(20, (arbolPanel.getWidth() - anchoTotal) / 2);
        posicionarNodo(nodoVisualRaiz, xInicio, 20, Double.NaN, Double.NaN);
    }

    private void posicionarNodo(NodoVisual nodo, double xInicio, double y, double parentCenterX, double parentCenterY) {
        VBox nodoVisual = crearNodoVisual(nodo);
        double centerX = xInicio + (calcularAnchoSubarbol(nodo) / 2.0);
        nodoVisual.setLayoutX(centerX - (CARD_WIDTH / 2.0));
        nodoVisual.setLayoutY(y);
        arbolPanel.getChildren().add(nodoVisual);

        if (!Double.isNaN(parentCenterX) && !Double.isNaN(parentCenterY)) {
            Line linea = new Line(
                parentCenterX,
                parentCenterY,
                centerX,
                y + CARD_HEIGHT
            );
            linea.getStyleClass().add("linea-arbol");
            arbolPanel.getChildren().add(0, linea);
        }

        if (nodo.getHijos() == null || nodo.getHijos().isEmpty()) {
            return;
        }

        double totalHijos = 0;
        for (NodoVisual hijo : nodo.getHijos()) {

            
            totalHijos += calcularAnchoSubarbol(hijo);
        }
        totalHijos += H_GAP * (nodo.getHijos().size() - 1);

        double inicioHijo = xInicio + (calcularAnchoSubarbol(nodo) - totalHijos) / 2.0;
        double xActual = inicioHijo;

        for (NodoVisual hijo : nodo.getHijos()) {
            double anchoHijo = calcularAnchoSubarbol(hijo);
            posicionarNodo(hijo, xActual, y + V_GAP, centerX, y + CARD_HEIGHT);
            xActual += anchoHijo + H_GAP;
        }
    }

    private double calcularAnchoSubarbol(NodoVisual nodo) {
        if (nodo == null) {
            return CARD_WIDTH;
        }

        if (nodo.getHijos() == null || nodo.getHijos().isEmpty()) {
            return CARD_WIDTH;
        }

        double total = 0;
        for (NodoVisual hijo : nodo.getHijos()) {
            total += calcularAnchoSubarbol(hijo);
        }
        total += H_GAP * (nodo.getHijos().size() - 1);
        return Math.max(CARD_WIDTH, total);
    }

    private VBox crearNodoVisual(NodoVisual nodo) {
        VBox caja = new VBox(4);
        caja.setPadding(new Insets(6));
        caja.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        caja.setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        caja.setMinSize(CARD_WIDTH, CARD_HEIGHT);
        caja.setAlignment(Pos.TOP_LEFT);
        caja.getStyleClass().add("nodo-arbol");
        Label lblTitulo = new Label(nodo.getLabel() == null ? "Estado" : nodo.getLabel());
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-text-fill: #011627; -fx-font-size: 11px;");
        lblTitulo.setWrapText(true);
        lblTitulo.setMaxWidth(CARD_WIDTH - 12);

        Label lblJugador = new Label(
            nodo.getJugador() == null || nodo.getJugador() == Simbolo.V
                ? "Jugador: -"
                : "Jugador: " + nodo.getJugador()
        );
        lblJugador.setStyle("-fx-text-fill: #2EC4B6; -fx-font-weight: bold; -fx-font-size: 9px;");

        Label lblUtilidad = new Label("Utilidad: " + nodo.getUtilidad());
        lblUtilidad.setStyle("-fx-text-fill: #5b6475; -fx-font-size: 9px;");

        GridPane miniTablero = crearMiniTablero(nodo.getTablero());
        caja.getChildren().addAll(lblTitulo, lblJugador, lblUtilidad, miniTablero);
        return caja;
    }

    private GridPane crearMiniTablero(Tablero tablero) {
        GridPane mini = new GridPane();
        mini.setHgap(1);
        mini.setVgap(1);
        mini.setPrefWidth(50);
        mini.setPrefHeight(50);
        mini.setMaxWidth(50);
        mini.setMaxHeight(50);
        mini.setAlignment(Pos.CENTER);

        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                Label celda = new Label();
                celda.setPrefSize(14, 14);
                celda.setMinSize(14, 14);
                celda.setMaxSize(14, 14);
                celda.setAlignment(Pos.CENTER);
                celda.setStyle("-fx-background-color: #eef5fb; -fx-border-color: #d7e3ef; -fx-border-width: 1; -fx-font-weight: bold; -fx-font-size: 8px; -fx-text-fill: #011627;");

                Simbolo valor = tablero != null && tablero.getTablero()[fila][col] != null
                    ? tablero.getTablero()[fila][col]
                    : Simbolo.V;

                if (valor == Simbolo.X) {
                    celda.setText("X");
                    celda.setStyle(celda.getStyle() + "-fx-text-fill: #2EC4B6;");
                } else if (valor == Simbolo.O) {
                    celda.setText("O");
                    celda.setStyle(celda.getStyle() + "-fx-text-fill: #FF9F1C;");
                } else {
                    celda.setText(" ");
                }

                mini.add(celda, col, fila);
            }
        }

        return mini;
    }

    private String serializarTablero(Tablero tablero) {
        if (tablero == null) {
            return "null";
        }

        StringBuilder sb = new StringBuilder();
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                sb.append(tablero.getTablero()[fila][col].name());
                if (col < 2) {
                    sb.append('-');
                }
            }
            if (fila < 2) {
                sb.append('|');
            }
        }
        return sb.toString();
    }
}
