
import java.awt.Color;
import java.awt.Graphics2D;

public class Player {

    private double x;
    private double y;

    private static final int SIZE = 26;

    private static final double SPEED = 2.0;
    
    private boolean hidden = false;

    public Player(double startX, double startY) {

        x = startX;
        y = startY;

    }

    public void move(double directionX, double directionY,
                     int worldWidth, int worldHeight) {

        x += directionX * SPEED;
        y += directionY * SPEED;

        // Keep the player inside the game window.

        x = Math.max(0, Math.min(x, worldWidth - SIZE));

        y = Math.max(0, Math.min(y, worldHeight - SIZE));

    }

    public void draw(Graphics2D g2) {
    	
    	if (hidden) {

    	    return;

    	}

        int drawX = (int) x;
        int drawY = (int) y;

        // Draw player's body.

        g2.setColor(new Color(35, 78, 115));

        g2.fillRoundRect(drawX + 3, drawY + 8,
                         20, 17, 8, 8);

        // Draw player's head.

        g2.setColor(new Color(232, 194, 154));

        g2.fillOval(drawX + 6, drawY, 14, 14);

        

    }
    
    public boolean isHidden() {

        return hidden;

    }

    public void setHidden(boolean hidden) {

        this.hidden = hidden;

    }

    public double getCenterX() {

        return x + SIZE / 2.0;

    }

    public double getCenterY() {

        return y + SIZE / 2.0;

    }
}



