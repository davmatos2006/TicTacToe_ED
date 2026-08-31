package com.estructuras.tictactoe.model.computer;

import java.io.Serializable;
import java.io.IOException;
import java.io.ObjectInputStream;
import com.estructuras.tictactoe.model.game.Jugador;
import com.estructuras.tictactoe.model.game.Movimiento;
import com.estructuras.tictactoe.model.game.Simbolo;
import com.estructuras.tictactoe.model.game.Tablero;

public class JugadorComputador extends Jugador implements Serializable {
    private static final long serialVersionUID = 1L;
    private transient MiniMax miniMax;

    public JugadorComputador(Simbolo simbolo) {
        super(simbolo);
        this.miniMax = new MiniMax(simbolo);
    }

    private static final int PROFUNDIDAD_MAXIMA_TEMPRANA = 4;
    private static final int UMBRAL_BUSQUEDA_COMPLETA = 6;

    /**
     * Construye el arbol de estados posibles a partir del tablero actual
     * retorna el movimiento optimo para la computadora según el algoritmo MiniMax.
     * La profundidad de búsqueda se adapta al número de casillas vacías:
     * cuando quedan pocas se explora el árbol completo; cuando quedan muchas
     * se acota la profundidad para mantener un tiempo de respuesta aceptable.
     * @param tablero estado actual del tablero de juego
     * @return movimiento con mayor utilidad 
     */
    public Movimiento realizarMovimiento(Tablero tablero) {
        inicializarMiniMax();
        
        int profundidad = calcularProfundidad(tablero);

        ArbolTablero arbol = construirArbol(tablero, profundidad);

        return miniMax.obtenerMejorMovimiento(arbol.getRaiz(), getSimbolo());
    }

    private void inicializarMiniMax() {
        if (miniMax == null) {
            miniMax = new MiniMax(getSimbolo());
        }
    }

    private int calcularProfundidad(Tablero tablero) {
        int casillasVacias = tablero.getCasillasVacias().size();
        if (casillasVacias <= UMBRAL_BUSQUEDA_COMPLETA) {
            return casillasVacias;
        } else {
            return PROFUNDIDAD_MAXIMA_TEMPRANA; 
        }
    }

    private ArbolTablero construirArbol(Tablero tablero, int profundidad) {
        ArbolTablero arbol = new ArbolTablero();
        arbol.construirArbol(tablero, getSimbolo(), profundidad);
        return arbol;
    }

    /**
     * Método readObject para deserialización: recrea MiniMax si es necesario.
     */
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        this.miniMax = new MiniMax(getSimbolo());
    }
}
