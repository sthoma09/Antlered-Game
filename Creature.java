
import java.util.Random;
import java.awt.Color;
import java.awt.Graphics2D;

public class Creature {

    private double x;
    private double y;

    private static final int WIDTH = 42;
    private static final int HEIGHT = 48;
    
    private double directionX;
    private double directionY;

    private int directionTimer;

    private static final double SPEED = 0.7;

    private Random random = new Random();
    
    private boolean chasing = false;

    private static final double CHASE_SPEED = 1.2;
    private static final double DETECTION_RANGE = 180;
    private static final double LOSE_RANGE = 280;

    public Creature(double startX, double startY) {
        x = startX;
        y = startY;
    }


	public void draw(Graphics2D g2) {
	
	    int drawX = (int) x;
	    int drawY = (int) y;
	
	    // Thicker antlers
	    g2.setColor(new Color(105, 85, 62));
	    g2.setStroke(new java.awt.BasicStroke(4));
	
	    // Left antler
	    g2.drawLine(drawX + 12, drawY + 12, drawX + 2, drawY - 8);
	    g2.drawLine(drawX + 2, drawY - 8, drawX - 10, drawY - 15);
	    g2.drawLine(drawX + 2, drawY - 8, drawX + 1, drawY - 22);
	    g2.drawLine(drawX + 2, drawY - 8, drawX - 13, drawY - 5);
	
	    // Right antler
	    g2.drawLine(drawX + 30, drawY + 12, drawX + 40, drawY - 8);
	    g2.drawLine(drawX + 40, drawY - 8, drawX + 52, drawY - 15);
	    g2.drawLine(drawX + 40, drawY - 8, drawX + 41, drawY - 22);
	    g2.drawLine(drawX + 40, drawY - 8, drawX + 55, drawY - 5);
	
	    // Ears
	    g2.setColor(new Color(55, 35, 27));
	    g2.fillOval(drawX + 2, drawY + 5, 12, 7);
	    g2.fillOval(drawX + 29, drawY + 5, 12, 7);
	
	    // Four legs
	    g2.setColor(new Color(38, 27, 22));
	    g2.fillRoundRect(drawX + 6, drawY + 29, 7, 20, 3, 3);
	    g2.fillRoundRect(drawX + 15, drawY + 30, 7, 19, 3, 3);
	    g2.fillRoundRect(drawX + 27, drawY + 29, 7, 20, 3, 3);
	    g2.fillRoundRect(drawX + 35, drawY + 30, 7, 19, 3, 3);
	
	    // Hooves
	    g2.setColor(Color.BLACK);
	    g2.fillRect(drawX + 5, drawY + 45, 9, 4);
	    g2.fillRect(drawX + 14, drawY + 45, 9, 4);
	    g2.fillRect(drawX + 26, drawY + 45, 9, 4);
	    g2.fillRect(drawX + 34, drawY + 45, 9, 4);
	
	    // Main body
	    g2.setColor(new Color(75, 48, 33));
	    g2.fillOval(drawX + 5, drawY + 17, 36, 23);
	
	    // Raised shoulders
	    g2.setColor(new Color(88, 56, 37));
	    g2.fillOval(drawX + 8, drawY + 12, 22, 24);
	
	    // Long neck
	    g2.fillRoundRect(drawX + 20, drawY + 5, 15, 25, 7, 7);
	
	    // Long moose muzzle
	    g2.setColor(new Color(48, 32, 25));
	    g2.fillOval(drawX + 23, drawY + 14, 20, 13);
	
	    // Nose
	    g2.setColor(new Color(25, 19, 17));
	    g2.fillOval(drawX + 37, drawY + 18, 7, 7);
	
	    // Glowing eyes
	    g2.setColor(new Color(220, 25, 10));
	    g2.fillOval(drawX + 20, drawY + 10, 4, 4);
	
	    g2.setColor(new Color(255, 80, 20));
	    g2.fillOval(drawX + 21, drawY + 11, 2, 2);
	
	    // Reset drawing thickness
	    g2.setStroke(new java.awt.BasicStroke(1));
	}
	
	private void chooseDirection() {

	    // Choose how long to travel before changing direction.
	    directionTimer = 60 + random.nextInt(120);

	    // Sometimes stop and stand still.
	    if (random.nextInt(5) == 0) {
	        directionX = 0;
	        directionY = 0;
	        return;
	    }

	    // Choose a random direction.
	    double angle = random.nextDouble() * Math.PI * 2;

	    directionX = Math.cos(angle);
	    directionY = Math.sin(angle);
	}
	

	public void update(Player player, int worldWidth, int worldHeight) {
	
	    // Find the distance between the creature and player.
	    double creatureCenterX = x + WIDTH / 2.0;
	    double creatureCenterY = y + HEIGHT / 2.0;
	
	    double distanceX = player.getCenterX() - creatureCenterX;
	    double distanceY = player.getCenterY() - creatureCenterY;
	
	    double distance = Math.sqrt(
	        distanceX * distanceX + distanceY * distanceY
	    );
	
	    // Hiding makes the creature lose the player.
	    if (player.isHidden()) {
	        chasing = false;
	    }
	
	    // Start chasing when the player gets close.
	    else if (!chasing && distance < DETECTION_RANGE) {
	        chasing = true;
	    }
	
	    // Stop chasing when the player gets far away.
	    else if (chasing && distance > LOSE_RANGE) {
	        chasing = false;
	        directionTimer = 0;
	    }
	
	    // CHASING BEHAVIOR
	    if (chasing) {
	
	        // Normalize direction so diagonal movement isn't faster.
	        if (distance > 0) {
	            double moveX = distanceX / distance;
	            double moveY = distanceY / distance;
	
	            x += moveX * CHASE_SPEED;
	            y += moveY * CHASE_SPEED;
	        }
	
	    }
	
	    // WANDERING BEHAVIOR
	    else {
	
	        if (directionTimer <= 0) {
	            chooseDirection();
	        }
	
	        x += directionX * SPEED;
	        y += directionY * SPEED;
	
	        directionTimer--;
	    }
	
	    // Keep creature inside the game window.
	    if (x < 10 || x > worldWidth - WIDTH - 10 ||
	        y < 25 || y > worldHeight - HEIGHT - 10) {
	
	        x = Math.max(10, Math.min(x, worldWidth - WIDTH - 10));
	        y = Math.max(25, Math.min(y, worldHeight - HEIGHT - 10));
	
	        directionTimer = 0;
	    }
	}
	
	public double getX() {
	    return x;
	}

	public double getY() {
	    return y;
	}


}
