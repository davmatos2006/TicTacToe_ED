/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.estructuras.tictactoe.model.game;

/**
 *
 * @author CltControl
 */
public class Estadistica {
    private int victoriasO;
    private int victoriasX;
    private int empate;
    private static Estadistica instance;

    private Estadistica() {
        victoriasO = 0;
        victoriasX = 0;
        empate = 0;
        instance = this;
    }
    
    public static Estadistica getInstance() {
        if (instance == null) 
            instance = new Estadistica();
        return instance;
    }
    
    
    public void registrarVictoria(Simbolo sim) {
        switch (sim) {
            case X: 
                victoriasX++;
                break;
            case O:
                victoriasO++;
                break;
            case V:
            default:
                empate++;
                break;
        }
    }
    
    public void incrementarEmpate() {
        empate++;
    }

    public int getVictoriasO() {
        return victoriasO;
    }

    public int getVictoriasX() {
        return victoriasX;
    }  

    public int getEmpate() {
        return empate;
    }
    
    
}
