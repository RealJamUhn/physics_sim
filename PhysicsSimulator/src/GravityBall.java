import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.math.RoundingMode;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import java.math.*;

@SuppressWarnings("serial")
public class GravityBall extends JPanel {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 600;
    private BufferedImage image;
    private Graphics g;
    private Timer timer;
    private ArrayList<GBall> gball;
    int[][] starsX;
    int[][] starsY;
    double dt=5;
    double t=0;
    int objects;
    ArrayList<ArrayList<Integer>> trailx;
    ArrayList<ArrayList<Integer>> traily;
    ArrayList<ArrayList<Integer>> trailt;
    ArrayList<Color> trailcol;
    ArrayList<Integer> traildiam;
    int trep;
    BigDecimal[] unitNorm;
    BigDecimal[] momSum;
    BigDecimal[] vAvg;

    public GravityBall() {

        image =  new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        g = image.getGraphics();
        starsX=new int[11][11];
        starsY=new int[11][11];
        for(int r=0; r<starsX.length; r++) {
            for(int c=0; c<starsX[0].length; c++) {
                starsX[r][c]=(int)(Math.random()*600);
                starsY[r][c]=(int)(Math.random()*600);
            }
        }
        String object = JOptionPane.showInputDialog("Enter number of objects");
        objects=Integer.parseInt(object);
        trep = objects;
        BigDecimal[] mass= new BigDecimal[objects];
        int[] px=new int[objects];
        int[] py=new int[objects];
        int[] ivx= new int[objects];
        int[] ivy=new int[objects];
        int[] diameter=new int[objects];
        String[] planet=new String[objects];
        String[] trailcolor= new String[objects];
        gball = new ArrayList<>(objects);
        trailx = new ArrayList<>();
        traily = new ArrayList<>();
        trailt = new ArrayList<>();
        trailcol = new ArrayList<>();
        traildiam = new ArrayList<>();
        Color color = null;

        for(int i=0; i<objects; i++){

            trailx.add(new ArrayList<>());
            traily.add(new ArrayList<>());
            trailt.add(new ArrayList<>());
            mass[i] = new BigDecimal(JOptionPane.showInputDialog("Enter mass of object "+(i+1)));
            px[i] = Integer.parseInt(JOptionPane.showInputDialog("Enter X-Position of object "+(i+1)));
            py[i] = Integer.parseInt(JOptionPane.showInputDialog("Enter Y-Position of object "+(i+1)));
            ivx[i] = Integer.parseInt(JOptionPane.showInputDialog("Enter initial X-Velocity of object "+(i+1)));
            ivy[i] = Integer.parseInt(JOptionPane.showInputDialog("Enter initial Y-Velocity of object "+(i+1)));
            diameter[i] = Integer.parseInt(JOptionPane.showInputDialog("Enter diameter of object "+(i+1)));
            planet[i] = JOptionPane.showInputDialog("Enter celestial object of object "+(i+1));
            trailcolor[i] = JOptionPane.showInputDialog("Enter trail color of object "+(i+1));
        }
        for(int i=0; i<objects; i++) {

            try {
                color = (Color) Color.class.getField(trailcolor[i].toUpperCase()).get(null);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                System.err.println("Could not find predefined color: " + trailcolor[i]);
            }
            gball.add(i, new GBall(px[i], py[i], diameter[i], color, mass[i], BigDecimal.valueOf(ivx[i]), BigDecimal.valueOf(ivy[i]), planet[i].toLowerCase()+".png"));

            //gball[1] = new GBall(WIDTH, 200, 40, Color.GREEN, new BigDecimal("500000000000000000000"), BigDecimal.valueOf(-140), BigDecimal.valueOf(-130), "earth.png");
            //gball[2] = new GBall(0, 400, 70, Color.GREEN, new BigDecimal("500000000000000000000"), BigDecimal.valueOf(0), BigDecimal.valueOf(0), "sun.png");
            trailcol.add(i, color);
            traildiam.add(i, diameter[i]);
        }

        timer = new Timer(1, new TimerListener());
        timer.start();
    }

    private class TimerListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {

            g.setColor(Color.BLACK);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(Color.WHITE);
            for(int r=0; r<starsX.length; r++) {
                for(int c=0; c<starsX[0].length; c++) {
                    g.fillOval(starsX[r][c], starsY[r][c], 5, 5);
                }
            }

            for(int j=0; j<trep; j++) {
                for (int i = 0; i < trailx.get(j).size(); i++) {

                    g.setColor(trailcol.get(j));
                    g.fillOval(trailx.get(j).get(i), traily.get(j).get(i), traildiam.get(j) / 2, traildiam.get(j) / 2);
                }
            }

            double[][] gf= new double[objects][2];
            double[] netGx = new double[objects];
            double[] netGy = new double[objects];
            double[] ax=new double[objects];
            double[] ay=new double[objects];
            double netgx;
            double netgy;

            outerloop:
            for(int i=0; i<objects; i++) {
                if(gball.get(i)!=null) {
                    for (int j = 0; j < objects; j++) {
                        if(gball.get(j)!=null) {
                            if (j != i) {

                                gf[j] = gball.get(i).GMove(gball.get(j).getX(), gball.get(j).getY(), gball.get(i).getMass(), gball.get(j).getMass(), gball.get(j).getDiameter());
                                netGx[i] += gf[j][0];
                                netGy[i] += gf[j][1];
                            }
                        }
                    }
                    MathContext mc
                            = new MathContext(10);
                    for (int j = 0; j < objects; j++) {
                        if(gball.get(j)!=null) {
                            if (j != i) {
                                if (gball.get(i).collideWith(gball.get(j).getX(), gball.get(j).getY(), gball.get(j).getDiameter())) {
                                    if (gball.get(i).getDiameter() >= gball.get(j).getDiameter()) {
                                        unitNorm = GBall.calculateVector(gball.get(i).getX(), gball.get(j).getX(), gball.get(i).getY(), gball.get(j).getY(), gball.get(i).getDiameter(), gball.get(j).getDiameter());
                                        momSum = new BigDecimal[]{gball.get(i).getMass().multiply(gball.get(i).getVx()).add(gball.get(j).getMass().multiply(gball.get(j).getVx())), gball.get(i).getMass().multiply(gball.get(i).getVy()).add(gball.get(j).getMass().multiply(gball.get(j).getVy()))};
                                        vAvg = new BigDecimal[]{momSum[0].divide(gball.get(i).getMass().add(gball.get(j).getMass()), 100, RoundingMode.HALF_EVEN), momSum[1].divide(gball.get(i).getMass().add(gball.get(j).getMass()), 100, RoundingMode.HALF_EVEN)};
                                        BigDecimal scalar = vAvg[0].multiply(unitNorm[0]).add(vAvg[1].multiply(unitNorm[1]));
                                        gball.get(i).setVx(unitNorm[0].multiply(scalar));
                                        gball.get(i).setVy(unitNorm[1].multiply(scalar));
                                        gball.get(i).setMass(gball.get(i).getMass().add(gball.get(j).getMass()));
                                        gball.set(j, null);
                                    } else {
                                        unitNorm = GBall.calculateVector(gball.get(j).getX(), gball.get(i).getX(), gball.get(j).getY(), gball.get(i).getY(), gball.get(j).getDiameter(), gball.get(i).getDiameter());
                                        momSum = new BigDecimal[]{gball.get(j).getMass().multiply(gball.get(j).getVx()).add(gball.get(i).getMass().multiply(gball.get(i).getVx())), gball.get(j).getMass().multiply(gball.get(j).getVy()).add(gball.get(i).getMass().multiply(gball.get(i).getVy()))};
                                        vAvg = new BigDecimal[]{momSum[0].divide(gball.get(j).getMass().add(gball.get(i).getMass()), 100, RoundingMode.HALF_EVEN), momSum[1].divide(gball.get(j).getMass().add(gball.get(i).getMass()), 100, RoundingMode.HALF_EVEN)};
                                        BigDecimal scalar = vAvg[0].multiply(unitNorm[0]).add(vAvg[1].multiply(unitNorm[1]));
                                        gball.get(j).setVx(unitNorm[0].multiply(scalar));
                                        gball.get(j).setVy(unitNorm[1].multiply(scalar));
                                        gball.get(j).setMass(gball.get(j).getMass().add(gball.get(i).getMass()));
                                        gball.set(i, null);
                                        break outerloop;
                                    }
                                }
                            }
                        }
                    }
                    if (netGx.length != 0) {
                        netgx = netGx[i];
                        netgy = netGy[i];
                    } else {
                        netgx = 0;
                        netgy = 0;
                    }
                    ax[i] = netgx / gball.get(i).getMass().doubleValue();
                    ay[i] = netgy / gball.get(i).getMass().doubleValue();
                    gball.get(i).setVx(BigDecimal.valueOf(gball.get(i).getVx().doubleValue() + ax[i] * dt / 2));
                    gball.get(i).setVy(BigDecimal.valueOf(gball.get(i).getVy().doubleValue() + ay[i] * dt / 2));
                    gball.get(i).setX(gball.get(i).getX() + ((gball.get(i).getVx().doubleValue()) * dt) / 1000);
                    gball.get(i).setY(gball.get(i).getY() + ((gball.get(i).getVy().doubleValue()) * dt) / 1000);
                    gball.get(i).draw(g);
                }
            }
            for(int i=0; i<trep; i++) {
                if(gball.get(i)!=null) {
                    trailx.get(i).add((int) (gball.get(i).getX() + gball.get(i).getDiameter() / 4));
                    traily.get(i).add((int) (gball.get(i).getY() + gball.get(i).getDiameter() / 4));
                    trailt.get(i).add((int) t);
                }
                if(trailx.get(i).size()!=0&&t-trailt.get(i).get(0)>=2000){
                    trailt.get(i).remove(0);
                    trailx.get(i).remove(0);
                    traily.get(i).remove(0);
                }
            }

            t+=dt;
            repaint();
        }
    }

    public void paintComponent(Graphics g) {
        g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Gravity Ball");
        frame.setSize(WIDTH, HEIGHT);
        frame.setLocation(0, 0);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new GravityBall());
        frame.setVisible(true);
    }
}