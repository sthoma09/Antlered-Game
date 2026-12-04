
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Stroke;

public class HidingSpot {

    private int x;
    private int y;
    private int width;
    private int height;

    private String type;

    public HidingSpot(int x, int y, int width,
                      int height, String type) {

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;

    }

    // Check whether the player is close enough to hide.

    public boolean isNear(Player player) {

        double centerX = x + width / 2.0;
        double centerY = y + height / 2.0;

        double distanceX = player.getCenterX() - centerX;
        double distanceY = player.getCenterY() - centerY;

        double distance = Math.sqrt(
            distanceX * distanceX +
            distanceY * distanceY
        );

        return distance < 75;

    }


    // Draw the appropriate hiding place.

    public void draw(Graphics2D g2) {

        switch (type) {

            case "trailer":
                drawTrailer(g2);
                break;

            case "outhouse":
                drawOuthouse(g2);
                break;

            case "bush":
                drawBush(g2);
                break;

        }

    }


    // Abandoned trailer.

	private void drawTrailer(Graphics2D g2) {
	
	    // Save original drawing settings
	    Stroke oldStroke = g2.getStroke();
	    RenderingHints oldHints = g2.getRenderingHints();
	
	    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
	            RenderingHints.VALUE_ANTIALIAS_ON);
	
	    // Camper body
	    g2.setColor(new Color(235, 230, 215));
	    g2.fillRect(x, y, width, height);
	
	    // Body outline
	    g2.setColor(Color.DARK_GRAY);
	    g2.setStroke(new BasicStroke(2));
	    g2.drawRect(x, y, width, height);
	
	    // Blue decorative stripe
	    g2.setColor(new Color(70, 130, 180));
	    int stripeY = y + height / 2;
	    int stripeHeight = Math.max(2, height / 10);
	
	    g2.fillRect(x + 1, stripeY,
	            width - 2, stripeHeight);
	
	    // Door - original design proportions
	    int doorWidth = Math.max(2, width / 5);
	    int doorHeight = (int)(height * 0.75);
	    int doorX = x + width * 15 / 100;
	    int doorY = y + height - doorHeight;
	
	    g2.setColor(new Color(210, 205, 190));
	    g2.fillRect(doorX, doorY, doorWidth, doorHeight);
	
	    g2.setColor(Color.DARK_GRAY);
	    g2.setStroke(new BasicStroke(1));
	    g2.drawRect(doorX, doorY, doorWidth, doorHeight);
	
	    // Door handle
	    int handleSize = Math.max(1, width / 50);
	
	    g2.fillOval(doorX + doorWidth - handleSize * 2,
	            doorY + doorHeight / 2,
	            handleSize, handleSize);
	
	    // Window
	    int winWidth = width / 4;
	    int winHeight = height / 4;
	    int winX = x + width * 52 / 100;
	    int winY = y + height / 5;
	
	    g2.setColor(new Color(173, 216, 230));
	    g2.fillRect(winX, winY, winWidth, winHeight);
	
	    g2.setColor(Color.DARK_GRAY);
	    g2.drawRect(winX, winY, winWidth, winHeight);
	
	    // Window divider
	    g2.drawLine(winX + winWidth / 2, winY,
	            winX + winWidth / 2, winY + winHeight);
	
	    // Trailer hitch
	    g2.setStroke(new BasicStroke(
	            Math.max(1, width / 80)));
	
	    int hitchY = y + height - height / 16;
	
	    g2.drawLine(x - width / 9, hitchY,
	            x, hitchY);
	
	    // Wheel
	    int wheelDiameter = Math.max(4, width * 65 / 400);
	    int wheelX = x + width / 2 - wheelDiameter / 2
	            + width * 30 / 400;
	    int wheelY = y + height - wheelDiameter / 2;
	
	    g2.setColor(Color.BLACK);
	    g2.fillOval(wheelX, wheelY,
	            wheelDiameter, wheelDiameter);
	
	    g2.setColor(Color.LIGHT_GRAY);
	    int hubInset = wheelDiameter * 17 / 65;
	
	    g2.fillOval(wheelX + hubInset,
	            wheelY + hubInset,
	            wheelDiameter - hubInset * 2,
	            wheelDiameter - hubInset * 2);
	
	    // Restore drawing settings
	    g2.setStroke(oldStroke);
	    g2.setRenderingHints(oldHints);
	}


	
	//Outhouse
	
	private void drawOuthouse(Graphics2D g2) {
	
	    // Save original drawing settings
	    Stroke oldStroke = g2.getStroke();
	    RenderingHints oldHints = g2.getRenderingHints();
	
	    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
	            RenderingHints.VALUE_ANTIALIAS_ON);
	
	    // Main wooden body
	    g2.setColor(new Color(139, 90, 43));
	    g2.fillRect(x, y, width, height);
	
	    // Body outline
	    g2.setColor(new Color(70, 40, 15));
	    g2.setStroke(new BasicStroke(
	            Math.max(1, width / 60)));
	    g2.drawRect(x, y, width, height);
	
	    // Slanted metal roof
	    int overhang = Math.max(2, width * 15 / 180);
	    int roofLift = Math.max(2, height * 20 / 315);
	
	    Polygon roof = new Polygon();
	
	    roof.addPoint(x - overhang, y + height * 10 / 315);
	    roof.addPoint(x + width + overhang, y - roofLift);
	    roof.addPoint(x + width + overhang, y - height * 5 / 315);
	    roof.addPoint(x - overhang, y + height * 25 / 315);
	
	    g2.setColor(new Color(90, 90, 95));
	    g2.fillPolygon(roof);
	
	    g2.setColor(Color.BLACK);
	    g2.setStroke(new BasicStroke(
	            Math.max(1, width / 90)));
	    g2.drawPolygon(roof);
	
	    // Door - original design proportions
	    int doorWidth = width * 3 / 4;
	    int doorHeight = (int)(height * 5.8 / 7.0);
	
	    int doorX = x + (width - doorWidth) / 2;
	    int doorY = y + height - doorHeight;
	
	    g2.setColor(new Color(160, 110, 60));
	    g2.fillRect(doorX, doorY, doorWidth, doorHeight);
	
	    g2.setColor(new Color(70, 40, 15));
	    g2.setStroke(new BasicStroke(1));
	    g2.drawRect(doorX, doorY, doorWidth, doorHeight);
	
	    // Vertical wooden planks
	    g2.setStroke(new BasicStroke(1));
	
	    g2.drawLine(
	            doorX + doorWidth / 3, doorY,
	            doorX + doorWidth / 3, doorY + doorHeight);
	
	    g2.drawLine(
	            doorX + (2 * doorWidth) / 3, doorY,
	            doorX + (2 * doorWidth) / 3,
	            doorY + doorHeight);
	
	    // Crescent moon cutout
	    int moonSize = Math.max(3, width * 36 / 180);
	
	    int moonX = doorX + doorWidth / 2 - moonSize / 2;
	    int moonY = doorY + height * 30 / 315;
	
	    Area moon = new Area(
	            new Ellipse2D.Double(
	                    moonX, moonY, moonSize, moonSize));
	
	    moon.subtract(new Area(
	            new Ellipse2D.Double(
	                    moonX + moonSize * 10.0 / 36,
	                    moonY - moonSize * 4.0 / 36,
	                    moonSize * 34.0 / 36,
	                    moonSize * 34.0 / 36)));
	
	    g2.setColor(new Color(40, 25, 10));
	    g2.fill(moon);
	
	    // Door latch
	    g2.setColor(Color.DARK_GRAY);
	
	    int latchWidth = Math.max(2, width * 12 / 180);
	    int latchHeight = Math.max(1, height * 6 / 315);
	
	    g2.fillRect(
	            doorX + doorWidth - latchWidth,
	            doorY + doorHeight / 2,
	            latchWidth, latchHeight);
	
	    // Door hinges
	    int hingeWidth = Math.max(2, width * 15 / 180);
	    int hingeHeight = Math.max(1, height * 8 / 315);
	
	    g2.fillRect(doorX,
	            doorY + height * 40 / 315,
	            hingeWidth, hingeHeight);
	
	    g2.fillRect(doorX,
	            doorY + doorHeight - height * 50 / 315,
	            hingeWidth, hingeHeight);
	
	    // Restore original drawing settings
	    g2.setStroke(oldStroke);
	    g2.setRenderingHints(oldHints);
	}










    // Dense bushes.

    private void drawBush(Graphics2D g2) {

        // Shadow.

        g2.setColor(new Color(0, 0, 0, 80));

        g2.fillOval(x, y + height - 10,
                    width, 20);

        // Dark outer leaves.

        g2.setColor(new Color(8, 42, 20));

        g2.fillOval(x, y + 10, width, height - 5);

        // Main foliage.

        g2.setColor(new Color(19, 75, 32));

        g2.fillOval(x + 5, y, width - 10, height - 8);

        // Individual clusters.

        g2.setColor(new Color(35, 100, 42));

        g2.fillOval(x + 5, y + 12, width / 2, height / 2);

        g2.fillOval(x + width / 2 - 5, y + 8,
                    width / 2, height / 2);

        g2.fillOval(x + width / 4, y + height / 3,
                    width / 2, height / 2);

        // Darker leaves for depth.

        g2.setColor(new Color(12, 55, 24));

        g2.fillOval(x + width / 3, y + height / 3,
                    width / 3, height / 2);

    }


    public String getType() {

        return type;

    }

}

