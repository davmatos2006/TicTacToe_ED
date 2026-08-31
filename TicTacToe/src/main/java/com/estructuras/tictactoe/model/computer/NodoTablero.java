package com.estructuras.tictactoe.model.computer;


import java.util.ArrayList;
import java.util.List;

import com.estructuras.tictactoe.model.game.Movimiento;
import com.estructuras.tictactoe.model.game.Tablero;

public class NodoTablero {
    private Tablero estadoTablero;
    private List<ArbolTablero> hijos;
    private Movimiento movimiento;

    public NodoTablero(Tablero estadoTablero) {
        this.estadoTablero = estadoTablero;
        this.hijos = new ArrayList<>();
        this.movimiento = null;
    }

    /**
     * Agrega un subárbol como hijo de este nodo.
     *
     * @param hijo subárbol que se agregará
     */
    public void agregarHijo(ArbolTablero hijo) {
        if (hijo != null) {
            hijos.add(hijo);
        }
    }


    public List<ArbolTablero> getHijos() {
        return hijos;
    }


    public Tablero getEstadoTablero() {
        return estadoTablero;
    }


    public Movimiento getMovimiento() {
      return movimiento;
    }

    public void setMovimiento(Movimiento movimiento) {
      this.movimiento = movimiento;
    }
}
