package com.estructuras.tictactoe.view;

import java.util.ArrayList;
import java.util.List;

import com.estructuras.tictactoe.model.game.Movimiento;
import com.estructuras.tictactoe.model.game.Simbolo;
import com.estructuras.tictactoe.model.game.Tablero;

public class NodoVisual {
    private final String label;
    private final Movimiento movimiento;
    private final Tablero tablero;
    private final int utilidad;
    private final Simbolo jugador;
    private List<NodoVisual> hijos;

    public NodoVisual( ) {
        this.label = null;
        this.movimiento = null;
        this.tablero = new Tablero();
        this.utilidad = 0;
        this.jugador = Simbolo.V;
        hijos = new ArrayList<>();
    }

    public NodoVisual(String label, Simbolo jugador, Movimiento movimiento, Tablero tablero, int utilidad) {
        this.label = label;
        this.movimiento = movimiento;
        this.tablero = tablero;
        this.utilidad = utilidad;
        this.jugador = jugador;
        hijos = new ArrayList<>();
    }

    public String getLabel() {
        return label;
    }
    public Movimiento getMovimiento() {
        return movimiento;
    }
    public Tablero getTablero() {
        return tablero;
    }
    public int getUtilidad() {
        return utilidad;
    }
    public Simbolo getJugador() {
        return jugador;
    }
    public List<NodoVisual> getHijos() {
        return hijos;
    }
    public void agregarHijo(NodoVisual hijo) {
        if (hijo != null) {
            hijos.add(hijo);
        }
    }
    public NodoVisual elimimarHijo(NodoVisual hijo) {
        if (hijo != null && hijos.contains(hijo)) {
            hijos.remove(hijo);
            return hijo;
        }
        return null;
    }
}
