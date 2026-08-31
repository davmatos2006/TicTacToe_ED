package com.estructuras.tictactoe.model.computer;

import com.estructuras.tictactoe.model.game.*;

public class ArbolTablero {

  private NodoTablero raiz;

    /**
     * Constructor vacío.
     * Permite crear un árbol que posteriormente tendrá una raíz.
     */
    public ArbolTablero() {
        this.raiz = null;
    }

    /**
     * Constructor que recibe la raíz del árbol.
     *
     * @param raiz nodo raíz
     */
    public ArbolTablero(NodoTablero raiz) {
        this.raiz = raiz;
    }

    /**
     * Construye el árbol de estados posibles a partir
     * del tablero actual.
     *
     * @param tableroActual estado actual del tablero
     * @param turnoActual símbolo del jugador que debe mover
     * @param profundidad cantidad de niveles a generar
     */
    public void construirArbol(Tablero tableroActual, Simbolo turnoActual, int profundidad) {

        if (! validarConfiguracion(tableroActual, turnoActual, profundidad)) {
            throw new IllegalArgumentException("Configuración inválida para construir el árbol");
        }

        raiz = new NodoTablero(tableroActual.clone());

        construirDesdeNodo(
            raiz,
            turnoActual,
            profundidad
        );
    }

    /**
     * Construye recursivamente los subárboles de un nodo.
     */
    private void construirDesdeNodo(
            NodoTablero nodo,
            Simbolo turnoActual,
            int profundidad) {

        Tablero tablero = nodo.getEstadoTablero();

        if (profundidad <= 0) {
            return;
        }

        if (esEstadoTerminal(nodo)) {
            return;
        }

        for (Integer[] posicion : tablero.getCasillasVacias()) {

            int fila = posicion[0];
            int columna = posicion[1];

            NodoTablero nuevoNodo = crearNodo(fila, columna, turnoActual, tablero);

            
            ArbolTablero subArbol =
                new ArbolTablero(nuevoNodo);

            nodo.agregarHijo(subArbol);

            Simbolo siguienteTurno = obtenerSiguienteSimbolo(turnoActual);

            construirDesdeNodo(
                nuevoNodo,
                siguienteTurno,
                profundidad - 1
            );
        }
    }

    /**
     * Crea un nuevo nodo a partir de un movimiento en el tablero.
     *
     * @param fila fila del movimiento
     * @param columna columna del movimiento
     * @param turnoActual símbolo del jugador que realiza el movimiento
     * @param tablero estado actual del tablero
     * @return nuevo nodo con el estado actualizado del tablero
     */
    private NodoTablero crearNodo(int fila, int columna, Simbolo turnoActual, Tablero tablero) {
        Tablero copyTablero = tablero.clone();
        Movimiento movimiento = new Movimiento(fila, columna, turnoActual);
        copyTablero.realizarMovimiento(movimiento);
        NodoTablero nuevoNodo = new NodoTablero(copyTablero);
        nuevoNodo.setMovimiento(movimiento);
        return nuevoNodo;
        
    } 

    

    /**
     * Determina si un nodo es terminal, es decir, si el juego ha terminado
     * ya sea por victoria de un jugador o empate.
     * @param nodo
     * @return
     */
    private boolean esEstadoTerminal(NodoTablero nodo) {
        Tablero tablero = nodo.getEstadoTablero();
        return tablero.esGanador(Simbolo.X)
                || tablero.esGanador(Simbolo.O)
                || tablero.esEmpate();
    }

    /**
     * Valida la configuración del árbol antes de construirlo.
     *
     * @param tablero estado actual del tablero
     * @param turnoActual símbolo del jugador que debe mover
     * @param profundidad cantidad de niveles a generar
     * @return true si la configuración es válida, false en caso contrario
     */
    private boolean validarConfiguracion(Tablero tablero, Simbolo turnoActual, int profundidad) {
        if (tablero == null) {
            throw new IllegalArgumentException("El tablero no puede ser null");
        }
        if (turnoActual == null || turnoActual == Simbolo.V) {
            throw new IllegalArgumentException("El turno debe ser X u O");
        }
        if (profundidad < 0) {
            throw new IllegalArgumentException("La profundidad no puede ser negativa");
        }
        return true;
    }

    /**
     * Retorna el símbolo correspondiente al siguiente turno.
     */
    private Simbolo obtenerSiguienteSimbolo(Simbolo simbolo) {

        if (simbolo == Simbolo.X) {
            return Simbolo.O;
        }

        return Simbolo.X;
    }


    public NodoTablero getRaiz() {
        return raiz;
    }
}
