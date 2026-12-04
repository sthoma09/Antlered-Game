
import java.util.ArrayList;
import java.util.Random;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

import java.awt.geom.Path2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

import java.util.HashSet;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel
        implements ActionListener  {
	
	private boolean interactionKeyDown = false;
	private ArrayList<HidingSpot> hidingSpots = new ArrayList<>();
	private ArrayList<ForestKey> keys = new ArrayList<>();
	private ForestKey carriedKey = null;
	private String keyMessage = "Find a key.";

	private String activeHidingSpot = null;
	private SoundManager soundManager = new SoundManager();
	private boolean prowlingSoundPlaying = false;

    private static final int SCREEN_WIDTH = 900;
    private static final int SCREEN_HEIGHT = 600;

    private Player player;
    private Creature creature;

    private Set<Integer> pressedKeys = new HashSet<>();

    private Timer gameTimer;
    
    private boolean gameOver = false;
    private boolean carStarted = false;
    private boolean gameWon = false;

    // Tree positions in our forest.

    private static final int[][] TREES = {

        {75, 90}, {180, 65}, {310, 95},
        {650, 80}, {800, 110},

        {90, 250}, {220, 230}, {720, 250},
        {840, 320},

        {90, 450}, {230, 500}, {680, 470},
        {820, 520},

        {330, 570}, {580, 570},
        {760, 390}, {140, 370},

        {320, 350}, {590, 340}, {700, 160}

    };


    public GamePanel() {

        setPreferredSize(
            new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT)
        );

        setBackground(new Color(24, 65, 39));

        setFocusable(true);

        setupKeyBindings();

        // Clear held keys if the game loses focus.

        addFocusListener(new FocusAdapter() {

            @Override
            public void focusLost(FocusEvent e) {

                pressedKeys.clear();

                interactionKeyDown = false;

            }

        });

        // Create player near the center of the map.

        player = new Player(438, 288);
        creature = new Creature(700, 200);
        
     // Create hiding locations.

        hidingSpots.add(new HidingSpot(120, 145, 30, 46, "outhouse"));

        hidingSpots.add(new HidingSpot(620, 365, 70, 22, "trailer"));

        // Bushes scattered throughout the forest.

        hidingSpots.add(
            new HidingSpot(340, 135, 65, 45, "bush")
        );

        hidingSpots.add(
            new HidingSpot(500, 470, 75, 50, "bush")
        );

        hidingSpots.add(
            new HidingSpot(790, 380, 70, 45, "bush")
        );

        hidingSpots.add(
            new HidingSpot(285, 420, 80, 50, "bush")
        );

        hidingSpots.add(
            new HidingSpot(465, 65, 70, 45, "bush")
        );
        
        createKeys();

        // Run the game approximately 60 times per second.

        gameTimer = new Timer(16, this);

        gameTimer.start();

    }


    // Draw everything in the game.

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawForestGround(g2);
        drawPath(g2);
        drawTrees(g2);
        drawHidingSpots(g2);
        drawKeys(g2);
        drawCar(g2, 750, 455, 120, 80);

        creature.draw(g2);
        player.draw(g2);

        // Darken everything outside the player's visibility.
        drawDarkness(g2);

        // Keep the HUD visible.
        drawHUD(g2);
        

	if (gameOver) {
	    g2.setColor(new Color(0, 0, 0, 190));
	    g2.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
	
	    // Main game-over message
	    g2.setColor(Color.RED);
	    g2.setFont(new Font("Serif", Font.BOLD, 48));
	    g2.drawString("IT FOUND YOU", 270, 260);
	
	    // Secondary message
	    g2.setColor(Color.WHITE);
	    g2.setFont(new Font("Serif", Font.ITALIC, 20));
	    g2.drawString("The forest is no longer safe.", 300, 300);
	
	    // Restart instructions
	    g2.setColor(new Color(190, 190, 190));
	    g2.setFont(new Font("Arial", Font.PLAIN, 16));
	    g2.drawString("Press R to try again", 365, 345);
	}
	
	if (gameWon) {

	    g2.setColor(new Color(0, 0, 0, 190));
	    g2.fillRect(
	        0, 0, SCREEN_WIDTH, SCREEN_HEIGHT
	    );

	    g2.setColor(new Color(230, 220, 170));
	    g2.setFont(
	        new Font("Serif", Font.BOLD, 52)
	    );

	    g2.drawString("YOU ESCAPED", 245, 260);

	    g2.setColor(Color.WHITE);
	    g2.setFont(
	        new Font("SansSerif", Font.PLAIN, 20)
	    );

	    g2.drawString(
	        "You made it out of the forest.",
	        290, 310
	    );
	}
        g2.dispose();

    }
    
    private void drawHidingSpots(Graphics2D g2) {

        for (HidingSpot spot : hidingSpots) {

            spot.draw(g2);

        }

    }


    // Draw forest floor.

    private void drawForestGround(Graphics2D g2) {

        g2.setColor(new Color(29, 73, 38));

        g2.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // Small patches of grass.

        g2.setColor(new Color(48, 91, 48));

        for (int y = 20; y < SCREEN_HEIGHT; y += 45) {

            for (int x = 20; x < SCREEN_WIDTH; x += 53) {

                int offset = ((x * 7 + y * 3) % 19) - 9;

                g2.drawLine(
                    x + offset, y,
                    x + offset + 4, y - 5
                );

            }

        }

    }


    // Draw a winding dirt path.

    private void drawPath(Graphics2D g2) {

        Path2D path = new Path2D.Double();

        path.moveTo(460, 610);

        path.curveTo(
            500, 510,
            370, 430,
            445, 320
        );

        path.curveTo(
            520, 220,
            390, 120,
            450, -10
        );

        g2.setStroke(
            new BasicStroke(
                100,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            )
        );

        g2.setColor(new Color(92, 75, 51));

        g2.draw(path);

    }


    // Draw trees around the forest.

    private void drawTrees(Graphics2D g2) {

        for (int[] tree : TREES) {

            int x = tree[0];
            int y = tree[1];

            // Tree trunk.

            g2.setColor(new Color(62, 39, 24));

            g2.fillRoundRect(
                x - 5, y - 3,
                10, 24,
                6, 6
            );

            // Dark outer foliage.

            g2.setColor(new Color(10, 45, 27));

            g2.fillOval(
                x - 22, y - 28,
                44, 44
            );

            // Inner foliage.

            g2.setColor(new Color(19, 70, 35));

            g2.fillOval(
                x - 18, y - 34,
                36, 36
            );

            // Highlight.

            g2.setColor(new Color(40, 95, 48));

            g2.fillOval(
                x - 12, y - 28,
                20, 16
            );

        }

    }


    // Draw basic game information.

	private void drawHUD(Graphics2D g2) {
	
	    g2.setColor(new Color(0, 0, 0, 160));
	
	    g2.fillRoundRect(
	        10, 10, 270, 145,
	        8, 8
	    );
	
	    g2.setColor(new Color(235, 235, 220));
	
	    g2.setFont(
	        new Font("SansSerif", Font.BOLD, 17)
	    );
	
	    g2.drawString("Antlered", 30, 43);
	
	    g2.setFont(
	        new Font("SansSerif", Font.PLAIN, 13)
	    );
	
	    if (player.isHidden()) {
	
	        g2.setColor(new Color(130, 210, 140));
	
	        g2.drawString(
	            "HIDDEN: " + activeHidingSpot.toUpperCase(),
	            30, 68
	        );
	
	        g2.drawString(
	            "PRESS E TO LEAVE",
	            30, 90
	        );
	
	    } else {
	
	        g2.drawString(
	            "WASD / ARROW KEYS TO MOVE",
	            30, 68
	        );
	
	        g2.drawString(
	            "PRESS E NEAR A HIDING PLACE",
	            30, 90
	        );
	
	    }
	 // Key information.
	    g2.setColor(new Color(235, 210, 120));

	    g2.drawString(
	        carriedKey == null
	            ? "KEY: NONE"
	            : "KEY: CARRIED (Q TO DROP)",
	        30, 112
	    );

	    g2.setColor(Color.WHITE);

	    g2.drawString(keyMessage, 30, 135);
	}
	
	private void drawDarkness(Graphics2D g2) {

	    // Size of the visible area around the player.
	    int visibilityRadius = 120;

	    // Create a black area covering the entire screen.
	    Area darkness = new Area(
	        new Rectangle2D.Double(
	            0, 0, SCREEN_WIDTH, SCREEN_HEIGHT
	        )
	    );

	    // Create the visible circle around the player.
	    Area visibleArea = new Area(
	        new Ellipse2D.Double(
	            player.getCenterX() - visibilityRadius,
	            player.getCenterY() - visibilityRadius,
	            visibilityRadius * 2,
	            visibilityRadius * 2
	        )
	    );

	    // Remove the visible circle from the darkness.
	    darkness.subtract(visibleArea);

	    // Draw the remaining black area.
	    g2.setColor(Color.BLACK);
	    g2.fill(darkness);
	}
	

	private void setupKeyBindings() {
	
	    // Movement keys.
	
	    bindMovementKey("pressed W", "moveUp", KeyEvent.VK_W, true);
	    bindMovementKey("released W", "stopUp", KeyEvent.VK_W, false);
	
	    bindMovementKey("pressed S", "moveDown", KeyEvent.VK_S, true);
	    bindMovementKey("released S", "stopDown", KeyEvent.VK_S, false);
	
	    bindMovementKey("pressed A", "moveLeft", KeyEvent.VK_A, true);
	    bindMovementKey("released A", "stopLeft", KeyEvent.VK_A, false);
	
	    bindMovementKey("pressed D", "moveRight", KeyEvent.VK_D, true);
	    bindMovementKey("released D", "stopRight", KeyEvent.VK_D, false);
	
	    // Arrow keys.
	
	    bindMovementKey("pressed UP", "moveArrowUp", KeyEvent.VK_UP, true);
	    bindMovementKey("released UP", "stopArrowUp", KeyEvent.VK_UP, false);
	
	    bindMovementKey("pressed DOWN", "moveArrowDown", KeyEvent.VK_DOWN, true);
	    bindMovementKey("released DOWN", "stopArrowDown", KeyEvent.VK_DOWN, false);
	
	    bindMovementKey("pressed LEFT", "moveArrowLeft", KeyEvent.VK_LEFT, true);
	    bindMovementKey("released LEFT", "stopArrowLeft", KeyEvent.VK_LEFT, false);
	
	    bindMovementKey("pressed RIGHT", "moveArrowRight", KeyEvent.VK_RIGHT, true);
	    bindMovementKey("released RIGHT", "stopArrowRight", KeyEvent.VK_RIGHT, false);
	
	    // Hiding interaction.
	
	    InputMap input = getInputMap(
	        JComponent.WHEN_IN_FOCUSED_WINDOW
	    );
	
	    ActionMap actions = getActionMap();
	
	    input.put(
	        KeyStroke.getKeyStroke("pressed E"),
	        "interact"
	    );
	
	    input.put(
	        KeyStroke.getKeyStroke("released E"),
	        "stopInteract"
	    );
	
	    actions.put("interact", new AbstractAction() {
	
	        @Override
	        public void actionPerformed(ActionEvent e) {
	
	        	if (!gameOver && !gameWon && !interactionKeyDown) {
	
	                interactionKeyDown = true;
	
	                toggleHiding();
	
	            }
	
	        }
	
	    });
	
	    actions.put("stopInteract", new AbstractAction() {
	
	        @Override
	        public void actionPerformed(ActionEvent e) {
	
	            interactionKeyDown = false;
	
	        }
	
	    });

	    input.put(
	    	    KeyStroke.getKeyStroke("pressed Q"),
	    	    "dropKey"
	    	);

	    	actions.put("dropKey", new AbstractAction() {

	    	    @Override
	    	    public void actionPerformed(ActionEvent e) {

	    	        if (!gameOver) {
	    	            dropKey();
	    	        }
	    	    }
	    	});
	    input.put(KeyStroke.getKeyStroke("pressed R"), "restart");

	    actions.put("restart", new AbstractAction() {
	        @Override
	        public void actionPerformed(ActionEvent e) {
	            if (gameOver) {
	                restartGame();
	            }
	        }
	    });
	
	}
	
	
	// Connect a keyboard key to a movement action.
	
	private void bindMovementKey(
	        String keyStroke,
	        String actionName,
	        int keyCode,
	        boolean pressed) {
	
	    InputMap input = getInputMap(
	        JComponent.WHEN_IN_FOCUSED_WINDOW
	    );
	
	    ActionMap actions = getActionMap();
	
	    input.put(
	        KeyStroke.getKeyStroke(keyStroke),
	        actionName
	    );
	
	    actions.put(actionName, new AbstractAction() {
	
	        @Override
	        public void actionPerformed(ActionEvent e) {
	
	            if (pressed) {
	
	                pressedKeys.add(keyCode);
	
	            } else {
	
	                pressedKeys.remove(keyCode);
	
	            }
	
	        }
	
	    });
	
	}
	
	
	// Handle hiding and unhiding.
	private void toggleHiding() {

	    // Leave a hiding spot if currently hidden.
	    if (player.isHidden()) {
	        player.setHidden(false);
	        activeHidingSpot = null;
	        return;
	    }

	    // Check whether the player is near the car.
	    double carDistance = Math.hypot(
	        player.getCenterX() - 808,
	        player.getCenterY() - 499
	    );

	    if (carDistance < 65) {

	        if (carStarted) {
	            keyMessage = "The car is already running.";
	            repaint();
	            return;
	        }

	        if (carriedKey == null) {
	            keyMessage = "You need a key to start the car.";
	            repaint();
	            return;
	        }

	        // Check whether the carried key works.
	        if (carriedKey.correct) {

	            carriedKey = null;
	            carStarted = true;
	            gameWon = true;
	            soundManager.stop();
	            prowlingSoundPlaying = false;
	            soundManager.playOnce("sounds/car_escape.mp3");

	            keyMessage = "The engine starts! You escaped.";

	        } else {

	            // Incorrect keys are consumed too.
	            carriedKey = null;

	            keyMessage = "Wrong key! It has been used up.";
	        }

	        repaint();
	        return;
	    }

	    // Check for nearby keys.
	    for (int i = 0; i < keys.size(); i++) {

	        ForestKey key = keys.get(i);

	        double distance = Math.hypot(
	            player.getCenterX() - (key.x + 14),
	            player.getCenterY() - (key.y + 6)
	        );

	        if (distance < 35) {

	            if (carriedKey != null) {
	                keyMessage = "Hands full! Press Q to drop your key.";
	                repaint();
	                return;
	            }

	            carriedKey = key;
	            keys.remove(i);

	            keyMessage = "Key picked up!";
	            repaint();
	            return;
	        }
	    }

	    // Check for nearby hiding places.
	    for (HidingSpot spot : hidingSpots) {

	        if (spot.isNear(player)) {

	            player.setHidden(true);
	            activeHidingSpot = spot.getType();
	            break;
	        }
	    }
	}

	private void dropKey() {

	    if (carriedKey == null) {
	        return;
	    }

	    // Drop the key just below the player.
	    carriedKey.x = (int) player.getCenterX() - 14;
	    carriedKey.y = (int) player.getCenterY() + 18;

	    // Put it back into the forest.
	    keys.add(carriedKey);

	    carriedKey = null;

	    keyMessage = "Key dropped.";

	    repaint();
	}


    // Update the game.

    @Override
    public void actionPerformed(ActionEvent e) {
    	
    	if (gameOver || gameWon) {
    	    repaint();
    	    return;
    	}
    	
    	if (!prowlingSoundPlaying) {
    	    soundManager.playLoop("sounds/creature_prowl.mp3");
    	    prowlingSoundPlaying = true;
    	}

        double moveX = 0;
        double moveY = 0;

        // Horizontal movement.

        if (pressedKeys.contains(KeyEvent.VK_A) ||
            pressedKeys.contains(KeyEvent.VK_LEFT)) {

            moveX -= 1;

        }

        if (pressedKeys.contains(KeyEvent.VK_D) ||
            pressedKeys.contains(KeyEvent.VK_RIGHT)) {

            moveX += 1;

        }

        // Vertical movement.

        if (pressedKeys.contains(KeyEvent.VK_W) ||
            pressedKeys.contains(KeyEvent.VK_UP)) {

            moveY -= 1;

        }

        if (pressedKeys.contains(KeyEvent.VK_S) ||
            pressedKeys.contains(KeyEvent.VK_DOWN)) {

            moveY += 1;

        }

        // Prevent diagonal movement from being faster.

        if (moveX != 0 && moveY != 0) {

            double length = Math.sqrt(
                moveX * moveX + moveY * moveY
            );

            moveX /= length;
            moveY /= length;

        }

        if (!player.isHidden()) {

            player.move(
                moveX,
                moveY,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            );

        }
        
        creature.update(player, SCREEN_WIDTH, SCREEN_HEIGHT);
        
     // Check whether the creature catches the player.
        if (!player.isHidden()) {

            double distanceX = player.getCenterX() - (creature.getX() + 21);
            double distanceY = player.getCenterY() - (creature.getY() + 24);

            double distance = Math.sqrt(
                distanceX * distanceX + distanceY * distanceY
            );

            if (distance < 25) {
                gameOver = true;
                soundManager.stop();
                prowlingSoundPlaying = false;
                soundManager.playOnce("sounds/death_scream.mp3");
            }
        }

        repaint();

    }
    

	private void drawCar(Graphics2D g2, int x, int y,
	                     int carWidth, int carHeight) {
	
	    Graphics2D carG = (Graphics2D) g2.create();
	
	    // Scale the original design to fit the game
	    carG.translate(x, y);
	    carG.scale(carWidth / 600.0, carHeight / 400.0);
	
	    carG.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
	            RenderingHints.VALUE_ANTIALIAS_ON);
	
	    // Lower car body
	    carG.setColor(new Color(220, 40, 40));
	    carG.fillRoundRect(100, 190, 380, 65, 25, 25);
	
	    carG.setColor(new Color(90, 15, 15));
	    carG.drawRoundRect(100, 190, 380, 65, 25, 25);
	
	    // Cabin / roof
	    int[] roofX = {160, 215, 365, 420};
	    int[] roofY = {190, 125, 125, 190};

	    carG.setColor(new Color(220, 40, 40));
	    carG.fillPolygon(roofX, roofY, 4);

	    carG.setColor(new Color(90, 15, 15));
	    carG.drawPolygon(roofX, roofY, 4);

	    // Rear window
	    int[] rearWinX = {175, 220, 285, 285};
	    int[] rearWinY = {180, 140, 140, 180};

	    carG.setColor(new Color(100, 155, 180));
	    carG.fillPolygon(rearWinX, rearWinY, 4);

	    carG.setColor(Color.DARK_GRAY);
	    carG.drawPolygon(rearWinX, rearWinY, 4);

	    // Front window
	    int[] frontWinX = {295, 360, 405, 295};
	    int[] frontWinY = {140, 140, 180, 180};

	    carG.setColor(new Color(100, 155, 180));
	    carG.fillPolygon(frontWinX, frontWinY, 4);

	    carG.setColor(Color.DARK_GRAY);
	    carG.drawPolygon(frontWinX, frontWinY, 4);
	
	    // Headlight
	    if (carStarted) {

	        carG.setColor(new Color(255, 245, 150));
	        carG.fillOval(455, 192, 35, 40);

	        carG.setColor(Color.WHITE);
	        carG.fillRoundRect(465, 202, 15, 20, 8, 8);

	    } else {

	        carG.setColor(new Color(255, 230, 100));
	        carG.fillRoundRect(465, 202, 15, 20, 8, 8);
	    }
	
	    // Taillight
	    carG.setColor(new Color(180, 10, 10));
	    carG.fillRoundRect(100, 202, 12, 22, 6, 6);
	
	    // Door handle
	    carG.setColor(Color.DARK_GRAY);
	    carG.fillRoundRect(275, 208, 25, 6, 4, 4);
	
	    // Wheels
	    drawCarWheel(carG, 155, 250, 65);
	    drawCarWheel(carG, 365, 250, 65);
	
	    carG.dispose();
	}
	
	private void drawCarWheel(Graphics2D g2,
	                          int x, int y, int diameter) {
	
	    // Tire
	    g2.setColor(new Color(30, 30, 30));
	    g2.fillOval(x, y, diameter, diameter);
	
	    // Rim
	    int rimSize = diameter / 2;
	    int offset = (diameter - rimSize) / 2;
	
	    g2.setColor(Color.LIGHT_GRAY);
	    g2.fillOval(x + offset, y + offset,
	            rimSize, rimSize);
	
	    // Center hubcap
	    int hubSize = diameter / 6;
	    int hubOffset = (diameter - hubSize) / 2;
	
	    g2.setColor(Color.DARK_GRAY);
	    g2.fillOval(x + hubOffset, y + hubOffset,
	            hubSize, hubSize);
	}
	
	private void createKeys() {
	    keys.clear();

	    Random random = new Random();

	    int correctKey = random.nextInt(5);

	    for (int i = 0; i < 5; i++) {

	        int x;
	        int y;
	        boolean validPosition;

	        do {
	            x = random.nextInt(810) + 35;
	            y = random.nextInt(510) + 35;

	            validPosition = true;

	            // Keep keys away from the starting player.
	            double playerDistance = Math.hypot(
	                x - 438, y - 288
	            );

	            if (playerDistance < 90) {
	                validPosition = false;
	            }

	            // Keep keys away from the car.
	            double carDistance = Math.hypot(
	                x - 810, y - 495
	            );

	            if (carDistance < 90) {
	                validPosition = false;
	            }

	            // Keep keys separated from one another.
	            for (ForestKey key : keys) {
	                double distance = Math.hypot(
	                    x - key.x, y - key.y
	                );

	                if (distance < 100) {
	                    validPosition = false;
	                    break;
	                }
	            }

	        } while (!validPosition);

	        keys.add(new ForestKey(
	            x, y, i == correctKey
	        ));
	    }
	}
	private void drawKeys(Graphics2D g2) {

	    for (ForestKey key : keys) {
	        key.draw(g2);
	    }
	}
	
	private static class ForestKey {

	    int x;
	    int y;
	    boolean correct;

	    ForestKey(int x, int y, boolean correct) {
	        this.x = x;
	        this.y = y;
	        this.correct = correct;
	    }

	    void draw(Graphics2D g2) {

	        java.awt.Stroke oldStroke = g2.getStroke();

	        g2.setColor(new Color(190, 145, 35));
	        g2.setStroke(new BasicStroke(3));

	        // Key ring.
	        g2.drawOval(x, y, 12, 12);

	        // Key shaft.
	        g2.drawLine(x + 12, y + 6, x + 28, y + 6);

	        // Key teeth.
	        g2.drawLine(x + 22, y + 6, x + 22, y + 11);
	        g2.drawLine(x + 28, y + 6, x + 28, y + 10);

	        g2.setStroke(oldStroke);
	    }
	}


    private void restartGame() {
        player = new Player(438, 288);
        creature = new Creature(700, 200);
        gameOver = false;
        gameWon = false;
        carStarted = false;
        carriedKey = null;
        keyMessage = "Find a key.";
        activeHidingSpot = null;
        pressedKeys.clear();
        createKeys();
        repaint();
    }
   

}

