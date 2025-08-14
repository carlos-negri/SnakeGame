package com.mycompany.snake;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import java.util.Random;
import javax.swing.*;

public class GamePanel extends JPanel implements ActionListener {
    
    static final int SCREEN_WIDTH = 600; //largura da tela
    static final int SCREEN_HEIGHT = 600; //altura da tela
    static final int UNIT_SIZE = 25; //tamanho dos objetos
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT)/UNIT_SIZE; //quantos objetos cabem pelo tamanho da tela
    static final int DELAY = 75; //"velocidade" do jogo
    final int x[] = new int[GAME_UNITS]; //coordenadas do eixo x
    final int y[] = new int[GAME_UNITS]; // coordenadas do eixo y
    int bodyParts = 6; //tamanho da cobra (ui)
    int applesEaten;
    int appleX; // coordenada do eixo X randomica pra cada vez que a cobra comer uma maçã
    int appleY;
    char direction = 'R'; //direçao que a cobra começa o jogo
    boolean running = false;
    Timer timer;
    Random random;
    
    
    
    GamePanel(){
        random= new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT)); // definir o tamanho inicial da tela do jogo
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }
    public void startGame(){
        newApple(); // quando começa o jogo, cria uma maçã
        running = true; //pq inicializa como falso
        timer = new Timer(DELAY,this); // o this ta ali pq tamo usando o ActionListener
        timer.start();
    }
    
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }
    public void draw(Graphics g){
        
        if(running)  {
            for(int i=0;i<SCREEN_HEIGHT/UNIT_SIZE;i++){
                g.drawLine(i*UNIT_SIZE,0,i*UNIT_SIZE,SCREEN_HEIGHT);
                g.drawLine(0,i*UNIT_SIZE,SCREEN_HEIGHT,i*UNIT_SIZE);
            }

            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE,UNIT_SIZE);

            //criar um for pra iterar as partes do corpo da cobra
            for(int i = 0; i < bodyParts; i++){
                if(i==0){ //se for a cabeça, ou o "começo" da cobra (por isso o 0)
                    g.setColor(Color.green);
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
                else{
                    g.setColor(new Color(45,180,0));
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
            }
            g.setColor(Color.red);
            g.setFont(new Font("Ink Free",Font.BOLD,40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Placar: "+applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Placar: "+applesEaten))/2, g.getFont().getSize());
        }
        else{
            gameOver(g);
        }
    }
    
    public void newApple(){
        appleX = random.nextInt((int)(SCREEN_WIDTH/UNIT_SIZE))*UNIT_SIZE;
        appleY = random.nextInt((int)(SCREEN_HEIGHT/UNIT_SIZE))*UNIT_SIZE; // p ficar coerente e equilibrado
    }
    
    
    public void move(){
        for(int i=bodyParts; i>0; i--){
            x[i] = x[i-1];
            y[i] = y[i-1];
        }
        switch(direction){
            case 'U':
                y[0] = y[0] - UNIT_SIZE; //p ir pra proxima posiçao pra cima
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE; //p ir pra proxima posiçao p baixo
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE; //p ir pra proxima posiçao p esquerda
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE; //p ir pra proxima posiçao
                break;
        }
        
    }
    public void checkApple(){
        if((x[0] == appleX && y[0]==appleY)){
            bodyParts++;
            applesEaten++;

            newApple();
        }
    }
    public void checkCollisions(){
        //confere se cabeça bate no corpo
        for (int i = bodyParts; i>0;i--){
            if ((x[0] == x[i] && y[0]==y[i])) {
                running = false;
            }
        }
        if(x[0] < 0){
            running = false;
        }
        if(x[0] > SCREEN_WIDTH){
            running = false;
        }
         if(y[0] < 0){
            running = false;
        }
        if(y[0] > SCREEN_HEIGHT){
            running = false;
        }
        if(!running){
            timer.stop();
        } 
        
    }
    
    public void gameOver(Graphics g) {
    // tela de fim de jogo
    g.setColor(Color.red);
    g.setFont(new Font("Ink Free", Font.BOLD, 75));
    FontMetrics metrics1 = getFontMetrics(g.getFont());
    g.drawString("Fim de jogo", (SCREEN_WIDTH - metrics1.stringWidth("Fim de jogo")) / 2, SCREEN_HEIGHT / 2);

    g.setColor(Color.red);
    g.setFont(new Font("Ink Free", Font.BOLD, 40));
    FontMetrics metrics2 = getFontMetrics(g.getFont());
    g.drawString("Placar: " + applesEaten, (SCREEN_WIDTH - metrics2.stringWidth("Placar: " + applesEaten)) / 2, g.getFont().getSize());

}
    
    @Override
    public void actionPerformed(ActionEvent e){
        if(running){
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }
    
    public class MyKeyAdapter extends KeyAdapter{
        @Override
        public void keyPressed(KeyEvent e){
            switch(e.getKeyCode()){
                case KeyEvent.VK_LEFT:
                    if(direction != 'R'){ //p garantir que eles nao vao colidir consigo mesmos
                        direction = 'L';
                        break;
                    }
                case KeyEvent.VK_RIGHT:
                    if(direction != 'L'){ //p garantir que eles nao vao colidir consigo mesmos
                        direction = 'R';
                        break;
                    }
                case KeyEvent.VK_UP:
                    if(direction != 'D'){ //p garantir que eles nao vao colidir consigo mesmos
                        direction = 'U';
                        break;
                    }
                case KeyEvent.VK_DOWN:
                    if(direction != 'U'){ //p garantir que eles nao vao colidir consigo mesmos
                        direction = 'D';
                        break;
                    }
                 
            }
        }
    }
    
}
