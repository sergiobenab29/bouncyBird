package io.github.sergiobenab29.bouncybird;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;


public class Main extends ApplicationAdapter {
    public enum GameState {
        READY,
        RUNNING,
        GAME_OVER
    }
    
    SpriteBatch batch;
    
    Texture birdTexture;
    Texture backgroundTexture;
    
    Texture pipeSpriteSheet;
    TextureRegion pipeBodyRegion;
    TextureRegion pipeTopCapRegion;
    TextureRegion pipeBottomCapRegion;
    
    float ballX = 100;
    float ballY = 300;
    float ballRadius = 20;

    float velocityY = 0; 
    float gravity = -900;
    float groundY = ballRadius;
    float scrollSpeedX = -200;
    
    List<Pipe> pipes;
    float pipeTimer;
    final float PIPE_SPAWN_INTERVAL = 2f;
    Random random;

    int score = 0;
    int highScore = 0;
    GameState currentState = GameState.READY;
    BitmapFont font;


    @Override
    public void create() {
        batch = new SpriteBatch();
        
        birdTexture = new Texture("bouncyBird.png");
        backgroundTexture = new Texture("background.png");
        
        pipeSpriteSheet = new Texture("pipes.png");
        
        int pipeX = 0; 
        int segmentWidth = 32; 
        int segmentHeight = 16; 

        pipeTopCapRegion = new TextureRegion(pipeSpriteSheet, pipeX, 0, segmentWidth, segmentHeight); 
        
        int adjustedBodyY = segmentHeight + 3;
        int adjustedBodyHeight = segmentHeight - 6;
        pipeBodyRegion = new TextureRegion(pipeSpriteSheet, pipeX, adjustedBodyY, segmentWidth, adjustedBodyHeight); 
        
        pipeBottomCapRegion = new TextureRegion(pipeSpriteSheet, pipeX, adjustedBodyY, segmentWidth, adjustedBodyHeight);
        

        pipes = new ArrayList<>();
        random = new Random();
        font = new BitmapFont(); 
        font.setColor(Color.WHITE); 
        font.getData().setScale(2);
        
        velocityY = 0; 
        
        spawnNewPipe();
    }
    
    private void spawnNewPipe() {
        float screenHeight = Gdx.graphics.getHeight();
        float maxBottomHeight = screenHeight - Pipe.PIPE_GAP_SIZE - 50; 
        float minBottomHeight = 50f; 
        
        float randomHeight = minBottomHeight + random.nextFloat() * (maxBottomHeight - minBottomHeight);
        
        Pipe newPipe = new Pipe(Gdx.graphics.getWidth(), randomHeight, pipeBodyRegion, pipeTopCapRegion, pipeBottomCapRegion);
        pipes.add(newPipe);
        
        pipeTimer = 0; 
    }
    
    private void resetGame() {
        if (score > highScore) {
            highScore = score;
        }
        
        ballX = 100;
        ballY = 300;
        velocityY = 0;
        pipes.clear();
        score = 0;
        
        spawnNewPipe();
    }
    

    @Override
    public void render () {
        ScreenUtils.clear(0.3f, 0.7f, 1.0f, 1.0f); 
        float deltaTime = Gdx.graphics.getDeltaTime();
        
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (currentState == GameState.READY || currentState == GameState.GAME_OVER) {
                currentState = GameState.RUNNING;
            }
            
            if (currentState == GameState.RUNNING) {
                velocityY = 300;
            }
        }
        
        switch (currentState) {
            case RUNNING:
                velocityY += gravity * deltaTime;
                ballY += velocityY * deltaTime;
                
                pipeTimer += deltaTime;
                if (pipeTimer >= PIPE_SPAWN_INTERVAL) {
                    spawnNewPipe();
                }

                for (int i = pipes.size() - 1; i >= 0; i--) {
                    Pipe pipe = pipes.get(i);
                    
                    pipe.update(deltaTime, scrollSpeedX); 

                    if (!pipe.scored && (pipe.x + Pipe.PIPE_WIDTH < ballX)) {
                        score++;
                        pipe.scored = true;
                    }

                    if (pipe.collides(ballX, ballY, ballRadius) || ballY < groundY) {
                        currentState = GameState.GAME_OVER;
                        resetGame();
                        break;
                    }

                    if (pipe.x < -Pipe.PIPE_WIDTH) {
                        pipes.remove(i);
                    }
                }
                break;

            case READY:
                break;

            case GAME_OVER:
                break;
        }
        
        if (ballY <= groundY) {
            ballY = groundY; 
            velocityY = 0;
        }

        
        batch.begin();
        
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        
        for (Pipe pipe : pipes) {
            pipe.draw(batch);
        }
        
        float birdWidth = ballRadius * 2;
        float birdHeight = ballRadius * 2;
        float birdX = ballX - ballRadius;
        float birdY = ballY - ballRadius;
        
        batch.draw(birdTexture, birdX, birdY, birdWidth, birdHeight);
        
        font.draw(batch, "Score: " + score, 10, Gdx.graphics.getHeight() - 10);
        font.draw(batch, "High Score: " + highScore, 10, Gdx.graphics.getHeight() - 50);

        if (currentState == GameState.READY) {
            font.draw(batch, "Tap to Start", Gdx.graphics.getWidth() / 2 - 80, Gdx.graphics.getHeight() / 2 + 50);
        } else if (currentState == GameState.GAME_OVER) {
            font.draw(batch, "GAME OVER! Tap to Restart", Gdx.graphics.getWidth() / 2 - 180, Gdx.graphics.getHeight() / 2 + 50);
        }
        
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        birdTexture.dispose();
        backgroundTexture.dispose();
        pipeSpriteSheet.dispose();
    }
}