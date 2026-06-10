import java.awt.Color;
import java.awt.Graphics;
import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.ImageIcon;

public class GBall {

    private double x;
    private double y;
    private double diameter;
    private double radius;
    private Color color;
    private BigDecimal mass;
    private BigDecimal vx;
    private BigDecimal vy;
    private String image;
    BigDecimal dt=BigDecimal.valueOf(5);

    public GBall(double aX, double aY, double aDiameter, Color aColor, BigDecimal aMass, BigDecimal aVx, BigDecimal aVy, String aImage) {
        x=aX-aDiameter/2;
        y=aY-aDiameter/2;
        diameter=aDiameter;
        color=aColor;
        mass=aMass;
        radius=diameter/2;
        vx=aVx;
        vy=aVy;
        image=aImage;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getDiameter() {
        return diameter;
    }

    public double getRadius() {
        return radius;
    }

    public Color getColor() {
        return color;
    }

    public BigDecimal getMass() {
        return mass;
    }

    public BigDecimal getVx() {
        return vx;
    }

    public BigDecimal getVy() {
        return vy;
    }

    public void setX(double x) {
        this.x=x;
    }

    public void setY(double y) {
        this.y=y;
    }

    public void setDiameter(double diameter) {
        this.diameter=diameter;
        this.radius=diameter/2;
    }

    public void setRadius(double radius) {
        this.radius=radius;
        this.diameter=radius*2;
    }

    public void setColor(Color color) {
        this.color=color;
    }

    public void setMass(BigDecimal mass) {
        this.mass=mass;
    }

    public void setVx(BigDecimal vx) {
        this.vx=vx;
    }

    public void setVy(BigDecimal vy) {
        this.vy=vy;
    }

    public static BigDecimal[] calculateVector(double x1, double x2, double y1, double y2, double diameter1, double diameter2) {

        double disx=(x2+diameter2/2)-(x1+diameter1/2);
        double disy=(y2+diameter2/2)-(y1+diameter1/2);
        BigDecimal distance = BigDecimal.valueOf(Math.sqrt(Math.pow(disx, 2)+Math.pow(disy,  2)));
        BigDecimal vecx=BigDecimal.valueOf(disx).divide(distance, 5, RoundingMode.HALF_EVEN);
        BigDecimal vecy=BigDecimal.valueOf(disy).divide(distance, 5, RoundingMode.HALF_EVEN);
        return new BigDecimal[]{vecx, vecy, distance};
    }

    public Boolean collideWith(double x2, double y2, double diameter2){

        double distance = Math.sqrt(Math.pow((x2+diameter2/2)-(x+diameter/2), 2)+Math.pow((y2+diameter2/2)-(y+diameter/2), 2));
        double sumDiam = diameter2/2+diameter/2;
        if(distance<=sumDiam){
            return true;
        }
        return false;
    }

    public void draw(Graphics g) {

        if (image==null){
            g.setColor(Color.GREEN);
            g.fillOval((int)x, (int)y, (int)diameter, (int)diameter);
        }else{
            ImageIcon planet = new ImageIcon(image);
            g.drawImage(planet.getImage(), (int) x, (int) y, (int) diameter, (int) diameter, null);
        }
    }
    BigDecimal gforcex;
    BigDecimal gforcey;

    public double[] GMove(double x2, double y2, BigDecimal m1, BigDecimal m2, double diameter2) {

        BigDecimal[] vector = calculateVector(x, x2, y, y2, diameter, diameter2);
        BigDecimal gparam = (BigDecimal.valueOf(6.674 * Math.pow(10, -11)).multiply(m2).multiply(m1)).divide((vector[2].multiply(BigDecimal.valueOf(1000))).pow(2), 100, RoundingMode.HALF_EVEN);
        gforcex = gparam.multiply(vector[0]);
        gforcey = gparam.multiply(vector[1]);
        double[] g = {gforcex.doubleValue(), gforcey.doubleValue()};
        return g;
    }
}