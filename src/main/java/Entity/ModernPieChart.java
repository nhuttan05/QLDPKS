package Entity;


import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public class ModernPieChart extends JPanel {
    
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public static class ModelPieChart {
        String name;
        double value;
        Color color;

        public ModelPieChart(String name, double value, Color color) {
            this.name = name;
            this.value = value;
            this.color = color;
        }
    }

    private List<ModelPieChart> models;

    public ModernPieChart() {
        models = new ArrayList<>();
        setOpaque(false);
        setBackground(Color.WHITE);
    }

    public void addData(String name, double value, Color color) {
        models.add(new ModelPieChart(name, value, color));
        repaint();
    }
    
    public void clearData() {
        models.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        
        double totalValue = 0;
        for (ModelPieChart m : models) {
            totalValue += m.value;
        }

        int size = Math.min(width, height) - 20; 
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        double startAngle = 90;

        for (ModelPieChart m : models) {
            double angle = (totalValue == 0) ? 0 : (m.value / totalValue) * 360;
            g2.setColor(m.color);
            g2.fill(new Arc2D.Double(x, y, size, size, startAngle, angle, Arc2D.PIE));
            startAngle += angle;
        }

        int innerSize = (int) (size * 0.55);
        int innerX = x + (size - innerSize) / 2;
        int innerY = y + (size - innerSize) / 2;
        
        g2.setColor(getBackground()); 
        g2.fill(new Ellipse2D.Double(innerX, innerY, innerSize, innerSize));

        g2.setColor(Color.GRAY);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String totalText = "Cơ cấu";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(totalText, innerX + (innerSize - fm.stringWidth(totalText))/2, innerY + innerSize/2 + 5);

        g2.dispose();
    }
}
