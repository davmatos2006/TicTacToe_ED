package com.estructuras.tictactoe.model.computer;

import java.io.Serializable;
import java.util.List;
import com.estructuras.tictactoe.model.game.Movimiento;
import com.estructuras.tictactoe.model.game.Simbolo;
import com.estructuras.tictactoe.model.game.Tablero;

public class MiniMax implements Serializable {
    private static final long serialVersionUID = 1L;
    private Simbolo simboloComputadora;
    private Simbolo simboloHumano;
    private int GANADOR_COMPUTADORA = 1;
    private int GANADOR_HUMANO = -1;
    private int EMPATE = 0;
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
     * @return utilidad calculada para el nodo actual
     */
    private int calcularUtilidad(NodoTablero nodo, Simbolo turnoActual) {
        if(nodo == null) {return 0;}

        Integer utilidadTerminal = evaluarEstadoTerminal(nodo.getEstadoTablero());
        if (utilidadTerminal != null) {
            return utilidadTerminal;
        }
        return evaluarNoTerminal(nodo, turnoActual);
    }

    /**
     * Evalúa si el tablero actual es un estado terminal (ganador o empate).
     * @param tablero estado actual del tablero
     * @return utilidad correspondiente al estado terminal, o null si no lo es
     */
    private Integer evaluarEstadoTerminal( Tablero tablero) {
        if(tablero.esGanador(simboloComputadora)) {
          return GANADOR_COMPUTADORA;
        } else if(tablero.esGanador(simboloHumano)) {
          return GANADOR_HUMANO;
        } else if(tablero.esEmpate()) {
          return EMPATE;
        }
        return null; // No es un estado terminal
    }

    private Integer evaluarNoTerminal(NodoTablero nodo, Simbolo turnoActual) {
        if(nodo == null) {return 0;}

        List<ArbolTablero> listaHijos = nodo.getHijos();
        if (listaHijos.isEmpty()) {
          return 0;
        }

        if(turnoActual == simboloComputadora) {
          int utilidadMax = Integer.MIN_VALUE;
          for(ArbolTablero hijo : listaHijos) {
            int utilidadHijo = calcularUtilidad(hijo.getRaiz(), simboloHumano);
            if( utilidadHijo > utilidadMax) { utilidadMax = utilidadHijo; }
          }
            return utilidadMax;
        }

        if(turnoActual == simboloHumano) {
          int utilidadMin = Integer.MAX_VALUE;
          for(ArbolTablero hijo : listaHijos) {
            int utilidadHijo = calcularUtilidad(hijo.getRaiz(), simboloComputadora);
            if( utilidadHijo < utilidadMin) { utilidadMin = utilidadHijo; }
          }
          return utilidadMin;
        }
        return 0;

    }

    /**
     * Recorre los hijos de la raiz del arbol de estados y selecciona el movimiento que
     * maximiza la utilidad para el jugador segun el algoritmo.
     * @param nodo nodo actual del arbol de estados
     * @param simboloJugador simboloJugador simbolo del jugador que desea el mejor movimiento
     * @return movimiento con mayor utilidad
     */
    public Movimiento obtenerMejorMovimiento (NodoTablero nodo, Simbolo simboloJugador) {
      if(nodo == null) {return null;}

      int utilidadMax = Integer.MIN_VALUE;
      Movimiento mejorMovimiento = null;
      Simbolo simboloOponente = (simboloJugador == Simbolo.X) ? Simbolo.O : Simbolo.X;

      List<ArbolTablero> listaHijos = nodo.getHijos();
      for(ArbolTablero hijo : listaHijos) {
        int utilidad = calcularUtilidad(hijo.getRaiz(), simboloOponente);
        if(utilidad > utilidadMax) {
          utilidadMax = utilidad;
          mejorMovimiento = hijo.getRaiz().getMovimiento();
        }
      }
      System.out.println("Mejor movimiento: " + mejorMovimiento.toString());
      return mejorMovimiento;
    }
    
    /**
     * Obtiene el mejor movimiento para el jugador especificado a partir del tablero actual.
     * @return mejor movimiento para el jugador especificado
     */
    public static Movimiento obtenerMejorMovimiento(Tablero tablero, Simbolo simboloJugador) {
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
