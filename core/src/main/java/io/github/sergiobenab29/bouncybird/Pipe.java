package io.github.sergiobenab29.bouncybird;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Pipe {
    public static final int PIPE_WIDTH = 50;
    public static final int PIPE_GAP_SIZE = 150;

    float x;
    float bottomPipeHeight;
    public boolean scored = false;
    
    // The three regions required for tiling
    TextureRegion pipeBodyRegion;
    TextureRegion pipeTopCapRegion;
    TextureRegion pipeBottomCapRegion;

    // CONSTRUCTOR WITH 5 ARGUMENTS (This is the one Main.java is looking for)
    public Pipe(float x, float bottomPipeHeight, TextureRegion pipeBodyRegion, TextureRegion pipeTopCapRegion, TextureRegion pipeBottomCapRegion) {
        this.x = x;
        this.bottomPipeHeight = bottomPipeHeight;
        this.pipeBodyRegion = pipeBodyRegion;
        this.pipeTopCapRegion = pipeTopCapRegion;
        this.pipeBottomCapRegion = pipeBottomCapRegion;
    }
    
    public void draw(SpriteBatch batch) {
        float screenHeight = Gdx.graphics.getHeight();
        
        float capHeight = pipeTopCapRegion.getRegionHeight();
        float bodyHeight = pipeBodyRegion.getRegionHeight();
        
        
        // --- BOTTOM PIPE (Ground up) ---
        float currentY = 0;
        float bodyEndHeight = bottomPipeHeight - capHeight;
        
        // 1. Draw the Body (Tiles from Y=0 up to Cap position)
        while (currentY < bodyEndHeight) {
            batch.draw(pipeBodyRegion, x, currentY, PIPE_WIDTH, bodyHeight);
            currentY += bodyHeight;
        }
        
        // Draw the last partial segment 
        if (bodyEndHeight > 0 && currentY > bodyEndHeight - bodyHeight) {
             batch.draw(pipeBodyRegion, x, currentY - bodyHeight, PIPE_WIDTH, bodyEndHeight - (currentY - bodyHeight));
        }

        // 2. Draw the Cap (The top end of the bottom pipe)
        batch.draw(pipeTopCapRegion, x, bodyEndHeight, PIPE_WIDTH, capHeight);


        // --- TOP PIPE (Ceiling down) ---
        
        float topPipeY = bottomPipeHeight + PIPE_GAP_SIZE;
        float topPipeHeight = screenHeight - topPipeY;
        
        // 3. Draw the Cap (The bottom of the top pipe, facing the gap)
        TextureRegion flippedCap = new TextureRegion(pipeTopCapRegion);
        flippedCap.flip(false, true); 
        batch.draw(flippedCap, x, topPipeY, PIPE_WIDTH, capHeight);
        
        // 4. Draw the Body (Tiles from Cap position up to the top of the screen)
        float bodyStartHeight = topPipeY + capHeight;
        currentY = bodyStartHeight;
        
        while (currentY < screenHeight) {
            batch.draw(pipeBodyRegion, x, currentY, PIPE_WIDTH, bodyHeight);
            currentY += bodyHeight;
        }
    }
    
    public void update(float deltaTime, float scrollSpeedX) {
        this.x += scrollSpeedX * deltaTime;
    }
    
    public boolean collides(float ballX, float ballY, float ballRadius) {
        float ballLeft = ballX - ballRadius;
        float ballRight = ballX + ballRadius;
        float ballBottom = ballY - ballRadius;
        float ballTop = ballY + ballRadius;

        float pipeLeft = x;
        float pipeRight = x + PIPE_WIDTH;
        boolean xOverlap = (ballRight > pipeLeft) && (ballLeft < pipeRight);
        
        if (xOverlap) {
            boolean bottomPipeCollision = ballBottom < bottomPipeHeight;

            float topPipeY = bottomPipeHeight + PIPE_GAP_SIZE;
            boolean topPipeCollision = ballTop > topPipeY;

            return bottomPipeCollision || topPipeCollision;
        }
        
        return false;
    }
}