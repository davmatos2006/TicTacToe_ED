package com.estructuras.tictactoe.model.computer;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import com.estructuras.tictactoe.model.game.Movimiento;
import com.estructuras.tictactoe.model.game.Simbolo;
import com.estructuras.tictactoe.model.game.Tablero;

public class MiniMax implements Serializable {
    private static final long serialVersionUID = 1L;
    private Simbolo simboloComputadora;
    private Simbolo simboloHumano;

    private final int VICTORIA = 10_000;
    private final int DERROTA = -10_000;
    private final int EMPATE = 0;
    private final int PESO_LINEA = 100;
    private final int PESO_BLOQUEO = 150;
    private final int PESO_CENTRO = 10;

    private static int PROFUNDIDAD_MAXIMA = 2;

    public MiniMax(Simbolo simbolComputadora) {
      this.simboloComputadora = simbolComputadora;
      this.simboloHumano = (simbolComputadora == Simbolo.X) ? Simbolo.O : Simbolo.X;
    }

    /**
     * Recorre el arbol de estados recursivamente aplicando el algoritmo MiniMax.
     * Maximiza la utilidad en los niveles correspondientes a la computadora y la
     * minimiza en los niveles correspondientes al humano.
     * @param nodo nodo actual del arbol de estados
     * @param turnoActual simbolo del jugador que tiene el turno en este nivel
     * @param profundidad profundidad actual en el arbol de estados
     * @return utilidad calculada para el nodo actual
     */
    private int calcularUtilidad(NodoTablero nodo, Simbolo turnoActual, int profundidad) {
        if(nodo == null) {return 0;}



        Integer utilidadTerminal = evaluarEstadoTerminal(nodo.getEstadoTablero() , profundidad);
        if (utilidadTerminal != null) {
            nodo.setUtilidad(utilidadTerminal);
            return utilidadTerminal;
        }

        if ( nodo.getHijos() == null || nodo.getHijos().isEmpty() || profundidad >= PROFUNDIDAD_MAXIMA) {
            return calcularHeuristica(nodo);
        }

        if (turnoActual == simboloComputadora) {
            int mejor = Integer.MIN_VALUE;
            for (ArbolTablero hijo : nodo.getHijos()) {
                mejor = Math.max(
                    mejor,
                    calcularUtilidad(hijo.getRaiz(), simboloHumano, profundidad + 1)
                );
            }
            return mejor;
        }
        
        int peor = Integer.MAX_VALUE;
        for (ArbolTablero hijo : nodo.getHijos()) {
            peor = Math.min(
                peor,
                calcularUtilidad(hijo.getRaiz(), simboloComputadora, profundidad + 1)
            );
        }
        return peor;
    }

    /**
     * Calcula la heurística del tablero actual, evaluando líneas y el centro.
     * @param tablero
     * @return
     */
    private int calcularHeuristica(NodoTablero nodo) {
        int utilidad = 0;
        Tablero tablero = nodo.getEstadoTablero();

        // Evaluar líneas
        for (int i = 0; i < 3; i++) {
            utilidad += evaluarLinea(tablero, i, 0, 0, 1); // Filas
            utilidad += evaluarLinea(tablero, 0, i, 1, 0); // Columnas
        }
        utilidad += evaluarLinea(tablero, 0, 0, 1, 1); // Diagonal principal
        utilidad += evaluarLinea(tablero, 0, 2, 1, -1); // Diagonal secundaria

        // Evaluar centro
        if (tablero.getCasilla(1, 1) == simboloComputadora) {
            utilidad += PESO_CENTRO;
        } else if (tablero.getCasilla(1, 1) == simboloHumano) {
            utilidad -= PESO_CENTRO;
        }

        nodo.setUtilidad(utilidad); 
        return utilidad;
    }

    /**
     * Evalúa una línea (fila, columna o diagonal) y calcula su contribución a la utilidad.
     * Para crear :
     * Fila = startRow = i, startCol = 0, rowIncrement = 0, colIncrement = 1
     * Columna = startRow = 0, startCol = i, rowIncrement =1, colIncrement = 0
     * Diagonal principal = startRow = 0, startCol = 0, rowIncrement = 1, colIncrement = 1
     * Diagonal secundaria = startRow = 0, startCol = 2, rowIncrement = 1, colIncrement = -1
     * @param tablero
     * @param startRow
     * @param startCol
     * @param rowIncrement
     * @param colIncrement
     * @return
     */
    private int evaluarLinea(Tablero tablero, int startRow, int startCol, int rowIncrement, int colIncrement) {
        int countComputadora = 0;
        int countHumano = 0;

        for (int i = 0; i < 3; i++) {
          int row = (startRow + i * rowIncrement) % 3;
          int col = (startCol + i * colIncrement) % 3;
          Simbolo casilla = tablero.getCasilla(row, col);
          if (casilla == simboloComputadora) {
              countComputadora++;
          } else if (casilla == simboloHumano) {
              countHumano++;
          }
        }

        if (countComputadora > 0 && countHumano > 0) {
            return 0; 
        } else if (countComputadora > 0) {
            return PESO_LINEA * countComputadora;
        } else if (countHumano > 0) {
            return -PESO_BLOQUEO * countHumano;
        }
        return 0; 
    }

    /**
     * Evalúa si el tablero actual es un estado terminal (ganador o empate).
     * @param tablero estado actual del tablero
     * @param profundidad profundidad actual en el árbol de estados
     * @return utilidad correspondiente al estado terminal, o null si no lo es
     */
    private Integer evaluarEstadoTerminal( Tablero tablero, int profundidad) {
        if(tablero.esGanador(simboloComputadora)) {
          return VICTORIA - profundidad;
        } else if(tablero.esGanador(simboloHumano)) {
          return DERROTA + profundidad;
        } else if(tablero.esEmpate()) {
          return EMPATE;
        }
        return null; // No es un estado terminal
    }


    /**
     * Recorre los hijos de la raiz del arbol de estados y selecciona el movimiento que
     * maximiza la utilidad para el jugador segun el algoritmo.
     * @param nodo nodo actual del arbol de estados
     * @return movimiento con mayor utilidad
     */
    public Movimiento obtenerMejorMovimiento (NodoTablero nodo, Simbolo simboloJugador) {
      if(nodo == null  || nodo.getHijos() == null || nodo.getHijos().isEmpty()) {return null;}

      int utilidadMax = Integer.MIN_VALUE;
      Movimiento mejorMovimiento = null;
      Simbolo oponente = (simboloJugador == Simbolo.X) ? Simbolo.O : Simbolo.X;

      List<ArbolTablero> listaHijos = nodo.getHijos();
      for(ArbolTablero hijo : listaHijos) {
        int utilidad = calcularUtilidad(hijo.getRaiz(), oponente, 1);
        if ( utilidad == VICTORIA - 1) { // Si se encuentra un movimiento que garantiza la victoria inmediata, se retorna.
          return hijo.getRaiz().getMovimiento();
        }
        if(utilidad > utilidadMax) {
          utilidadMax = utilidad;
          mejorMovimiento = hijo.getRaiz().getMovimiento();
        }
      }
      return mejorMovimiento;
    }



    /**
     * Obtiene el mejor movimiento para el jugador especificado a partir del tablero actual.
     * @return mejor movimiento para el jugador especificado
     */
    public static Movimiento obtenerMejorMovimientoHumano(Tablero tablero, Simbolo simboloJugador) {
        ArbolTablero arbol = new ArbolTablero(); 
        arbol.construirArbol(tablero, simboloJugador, PROFUNDIDAD_MAXIMA);

        NodoTablero raizArbol = arbol.getRaiz();

        if (raizArbol == null) {
            return null; 
        }
        
        MiniMax miniMaxEvaluador = new MiniMax(simboloJugador);
        
        return miniMaxEvaluador.obtenerMejorMovimiento(raizArbol, simboloJugador);
    }
}
