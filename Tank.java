import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.transform.Rotate;

import java.util.ArrayList;
import java.util.Random;

public class Tank {
    private double tankX;
    private double tankY;
    private final double SPEED=6;
    private double angle;
    private String tankDirection;
    private Image tankImage;
    private Image tankImage1;
    private Image tankImage2;
    private long lastFrameChangeTime = 0;
    private boolean toggleImage = false;
    public Tank(double x,double y){
        tankX=x;
        tankY=y;
        tankDirection ="right";
        tankImage1=new Image("assets/yellowTank1.png");
        tankImage2=new Image("assets/yellowTank2.png");
        tankImage=tankImage1;
    }
    public void moveTank(String direction, SolidBrick solidBrick,ArrayList<EnemyTank> enemyTanks){
        //method that makes the tank go in the direction of the pressed button
        double tempX = tankX;
        double tempY = tankY;

        this.tankDirection = direction;

        //Updates x-y coordinates according to direction
        if(direction.equals("up")){
            angle=270;
            tempY-=SPEED;
        }else if(direction.equals("down")){
            angle=90;
            tempY+=SPEED;
        }else if(direction.equals("left")){
            angle=180;
            tempX-=SPEED;
        }else if(direction.equals("right")){
            angle=0;
            tempX+=SPEED;
        }

        //If there is no collision with walls or enemy tanks, it can move forward.
        if(!solidBrick.checkCollision(tempX,tempY,tankImage.getWidth(),tankImage.getHeight())&&
                ! checkCollisionWithEnemyTanks(tempX,tempY,enemyTanks)){
            tankX = tempX;
            tankY =tempY;
        }
    }
    public boolean checkCollisionWithEnemyTanks(double x, double y, ArrayList<EnemyTank> enemyTanks) {
        //Checks if the tank collides with the enemyTank
        for (EnemyTank enemy : enemyTanks) {
            if (x < enemy.getEnemyTankX() + 35 &&
                    x + this.getWidth() > enemy.getEnemyTankX() &&
                    y < enemy.getEnemyTankY() + 35 &&
                    y + this.getHeight() > enemy.getEnemyTankY()) {
                return true;
            }
        }
        return false;
    }
    public void drawTank(GraphicsContext graphicsContext){
        //Turns and draws the tank according to the direction of travel of the tank
        long currentTime = System.currentTimeMillis();
        //periodically replaces the tankImage with one of two tank images, making the tank appear to shake
        if (currentTime - lastFrameChangeTime > 100) {
            toggleImage = !toggleImage;
            tankImage = toggleImage ? tankImage1 : tankImage2;
            lastFrameChangeTime = currentTime;
        }
        double centerX=tankX+tankImage.getWidth()/2;
        double centerY=tankY+tankImage.getHeight()/2;

        graphicsContext.save();
        rotateTank(graphicsContext,angle,centerX,centerY);
        graphicsContext.drawImage(tankImage,tankX,tankY,35,35);
        graphicsContext.restore();
    }
    public void resetPositionOfTank(double x, double y) {
        //returns the tank to its starting position
        this.tankX = x;
        this.tankY = y;
        this.tankDirection ="right";
        this.angle=0;
    }
    private void rotateTank(GraphicsContext gc, double angle,double x,double y){
        //Turns the tank according to the direction of travel of the tank
        Rotate rotate= new Rotate(angle,x,y);
        gc.setTransform(rotate.getMxx(),rotate.getMyx(),rotate.getMxy(),rotate.getMyy(),rotate.getTx(),rotate.getTy());
    }
    public double getTankX() { return tankX;}
    public double getTankY() { return tankY;}
    public double getWidth(){ return tankImage.getWidth(); }
    public double getHeight(){return tankImage.getHeight();}
    public String getTankDirection() {return tankDirection;}

}
class SolidBrick{
    private Image solidBrickImage;
    private int[] bricksXCoordinates= {480, 500, 520, 540, 560, 580, 600, 620, 640, 660, 680, 700,
            220, 220, 220, 220, 220, 220, 220, 220, 220, 220, 220, 220, 220,
            240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240, 240,
            340, 340, 340, 340, 340, 340, 340, 340, 340, 340, 340,
            360, 360, 360, 360, 360, 360, 360, 360, 360, 360, 360,
            960, 960, 960, 960, 960, 960, 960, 960, 960, 960, 960, 960, 960,
            940, 940, 940, 940, 940, 940, 940, 940, 940, 940, 940, 940, 940,
            820, 820, 820, 820, 820, 820, 820, 820, 820, 820, 820,
            800, 800, 800, 800, 800, 800, 800, 800, 800, 800, 800,
            0, 20, 40, 60, 80, 100, 120, 140, 160, 180, 200, 220, 240, 260, 280, 300, 320, 340, 360, 380,
            400, 420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640, 660, 680, 700, 720, 740, 760, 780,
            800, 820, 840, 860, 880, 900, 920, 940, 960, 980, 1000, 1020, 1040, 1060, 1080, 1100, 1120, 1140, 1160, 1180,
            0, 20, 40, 60, 80, 100, 120, 140, 160, 180, 200, 220, 240, 260, 280, 300, 320, 340, 360, 380,
            400, 420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640, 660, 680, 700, 720, 740, 760, 780,
            800, 820, 840, 860, 880, 900, 920, 940, 960, 980, 1000, 1020, 1040, 1060, 1080, 1100, 1120, 1140, 1160, 1180,
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 0, 0,
            1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180,
            1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180, 1180,
            1180, 1180, 1180};
    private int[] bricksYCoordinates={300, 300, 300, 300, 300, 300, 300, 300, 300, 300, 300, 300,
            400, 420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            400, 420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            400, 420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            400, 420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640,
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880,
            880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880,
            880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880, 880,
            20, 40, 60, 80, 100, 120, 140, 160, 180, 200, 220, 240, 260, 280, 300, 320, 340, 360, 380, 400,
            420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640, 660, 680, 700, 720, 740, 760, 780, 800,
            820, 840, 860,
            20, 40, 60, 80, 100, 120, 140, 160, 180, 200, 220, 240, 260, 280, 300, 320, 340, 360, 380, 400,
            420, 440, 460, 480, 500, 520, 540, 560, 580, 600, 620, 640, 660, 680, 700, 720, 740, 760, 780, 800,
            820, 840, 860};
    public SolidBrick(){
        solidBrickImage=new Image("assets/wall.png");
    }
    public void drawSolidBrick(GraphicsContext graphicsContext){
        //draws walls on canvas
        for(int i=0; i<bricksXCoordinates.length;i++){
            graphicsContext.drawImage(solidBrickImage,bricksXCoordinates[i],bricksYCoordinates[i],20,20);
        }
    }
    public boolean checkCollision(double x,double y,double width,double height){
        //Checks if an object is hitting the walls
        for(int i=0; i<bricksXCoordinates.length;i++){
            double brickX = bricksXCoordinates[i];
            double brickY = bricksYCoordinates[i];
            double brickWidth = 20;
            double brickHeight=20;

            if(x < brickX + brickWidth &&  x + width > brickX &&  y < brickY + brickHeight &&  y + height > brickY){
                return true;
            }
        }
        return false;
    }
}
class Bullet{
    private Image bulletImage;
    private double bulletX,bulletY;
    private final double SPEED=1.8;
    private String direction="right";
    public Bullet(double x, double y,String direction){
        bulletX=x;
        bulletY = y;
        this.direction = direction;
        bulletImage=new Image("assets/bullet.png");
    }
    public void moveBullet() {
        //moves the projectile at constant speed in the direction in which it is thrown
        switch (direction) {
            case "up":
                bulletY -= SPEED;
                break;
            case "down":
                bulletY += SPEED;
                break;
            case "left":
                bulletX -= SPEED;
                break;
            case "right":
                bulletX += SPEED;
                break;
        }
    }
    public void drawBullet(GraphicsContext graphicsContext){
        //draws the bullet by turning it in the direction it is thrown
        double centerX=bulletX+ bulletImage.getWidth()/2;
        double centerY=bulletY+ bulletImage.getHeight()/2;

        graphicsContext.save();
        rotateBullet(graphicsContext,getAngle(),centerX,centerY);
        graphicsContext.drawImage(bulletImage,bulletX,bulletY);
        graphicsContext.restore();
    }
    private void rotateBullet(GraphicsContext gc, double angle, double px, double py) {
        //turns the bullet in the direction it is thrown
        Rotate r = new Rotate(angle, px, py);
        gc.setTransform(r.getMxx(), r.getMyx(), r.getMxy(), r.getMyy(), r.getTx(), r.getTy());
    }
    private double getAngle(){
        //Finds the information about how many degrees the bullet will spin according to its direction
        double angle=0;
        if(direction.equals("up")){
            angle=270;
        }else if(direction.equals("down")){
            angle=90;
        }else if(direction.equals("left")){
            angle=180;
        }else if(direction.equals("right")){
            angle=0;
        }
        return angle;
    }
    public boolean isOutOfBounds() {
        //Checks whether the bullet goes out of the canvas
        return bulletX < 0 || bulletX > 1200 || bulletY < 0 || bulletY > 900;
    }
    public double getBulletX() {return bulletX;}
    public double getBulletY() {return bulletY;}
    public double getBulletHeight(){return bulletImage.getHeight();}
    public double getBulletWidth(){return  bulletImage.getWidth();}
}
class Explosion {
    private double x, y;
    private Image explosionImage;
    private int frameCounter = 0;
    public Explosion(double x, double y) {
        this.x = x;
        this.y = y;
        explosionImage = new Image("assets/smallExplosion.png");
    }
    public void drawExplosion(GraphicsContext gc) {
        //draws small explosion
        gc.drawImage(explosionImage, x, y);
        frameCounter++;
    }
    public boolean isFinishedExplosion() {
        //It depends on whether the explosion can be removed or not.
        return frameCounter > 10;
    }
}

class EnemyTank{
    private double enemyTankX, enemyTankY;
    private double angle;
    private String enemyTankDirection;
    private final double SPEED=1;
    private Image enemyTankImage;
    private Image enemyTankImage1;
    private Image enemyTankImage2;
    private long lastDirectionChangeTime;
    private final long directionChangeInterval = 1000;
    private long lastShotTime;
    private  long shootingInterval = getRandomInterval();
    private long lastFrameChangeTime = 0;
    private boolean toggleImage = false;
    public EnemyTank(double enemyTankX,double enemyTankY){
        this.enemyTankX=enemyTankX;
        this.enemyTankY=enemyTankY;
        this.enemyTankDirection =getRandomDirectionBeginning();
        enemyTankImage1=new Image("assets/whiteTank1.png");
        enemyTankImage2=new Image("assets/whiteTank2.png");
        enemyTankImage=enemyTankImage1;
        this.lastDirectionChangeTime = System.currentTimeMillis();
        this.lastShotTime = System.currentTimeMillis();
        updateAngle();
    }
    private String getRandomDirection() {
        //Randomly selects the direction the enemyTank will go
        String[] directions = {"up", "down", "left", "right"};
        Random random = new Random();
        String newDirection;

        do {
            newDirection = directions[random.nextInt(directions.length)];
        } while (newDirection.equals(enemyTankDirection));

        return newDirection;
    }
    private String getRandomDirectionBeginning() {
        //When the tank is first created it randomly chooses which direction it will go
        String[] directions = { "down", "left", "right"};
        return directions[new Random().nextInt(directions.length)];
    }
    private void updateAngle() {
        //Adjusts the rotation angle according to the direction of the enemyTank
        switch (enemyTankDirection) {
            case "up" :
                angle = 270;
                break;
            case "down" :
                angle = 90;
                break;
            case "left" :
                angle = 180;
                break;
            case "right" :
                angle = 0;
                break;
        }
    }
    public void moveEnemyTank(SolidBrick solidBrick,ArrayList<EnemyTank> enemyTanks,Tank tank) {
        //Changes the x y coordinates of the enemy tank according to the randomly selected direction.
        long currentTime = System.currentTimeMillis();
        //After 1 second a new direction is selected
        if (currentTime - lastDirectionChangeTime > directionChangeInterval) {
            enemyTankDirection = getRandomDirection();
            updateAngle();
            lastDirectionChangeTime = currentTime;
        }

        double tempX=enemyTankX;
        double tempY=enemyTankY;

        switch (enemyTankDirection) {
            case "up":
                tempY -= SPEED;
                break;
            case "down":
                tempY+= SPEED;
                break;
            case "left":
                tempX -= SPEED;
                break;
            case "right":
                tempX += SPEED;
                break;
        }
        boolean outOfBounds = tempX < 0 || tempX + 35 > 1200|| tempY < 0 || tempY + 35 > 900;
        //Checks if the enemy Tank collides with walls, enemy Tanks or the player Tank. If it does, it chooses a direction again.
        if(!solidBrick.checkCollision(tempX,tempY,35,35) &&
                !checkCollisionWithOtherEnemyTanks(enemyTanks,tempX,tempY) &&
                !checkCollisionWithPlayer(tempX,tempY,tank) &&
                !outOfBounds ){
            enemyTankX=tempX;
            enemyTankY=tempY;
        } else{
            enemyTankDirection =getRandomDirection();
            updateAngle();
            lastDirectionChangeTime=currentTime;
        }
    }
    private long getRandomInterval() {
        //Selects the range at which the enemyTank can fire at random time
        return 800 + new Random().nextInt(151);
    }
    public boolean shouldShoot() {
        //Checks to see if enough time has passed since the last shot so that enemyTank can fire again
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime > shootingInterval) {
            lastShotTime = currentTime;
            shootingInterval=getRandomInterval();
            return true;
        }
        return false;
    }
    public Bullet shoot() {
        //Creates the projectile fired by the enemyTank
        double bulletX = enemyTankX + 10;
        double bulletY = enemyTankY + 10;
        return new Bullet(bulletX, bulletY, enemyTankDirection);
    }
    public boolean checkCollisionWithOtherEnemyTanks(ArrayList<EnemyTank> otherTanks, double tempX, double tempY) {
        //Checks if enemyTank collides with other enemyTanks
        for (EnemyTank other : otherTanks) {
            if (other == this) continue;

            if (tempX < other.enemyTankX + 35 && tempX + 35 > other.enemyTankX &&
                    tempY < other.enemyTankY + 35 && tempY + 35 > other.enemyTankY) {
                return true;
            }
        }
        return false;
    }
    private boolean checkCollisionWithPlayer(double x, double y, Tank playerTank) {
        //Checks if enemyTank collides with playerTank
        double px = playerTank.getTankX();
        double py = playerTank.getTankY();
        double pw = playerTank.getWidth();
        double ph = playerTank.getHeight();

        return x < px + pw && x + 35 > px && y < py + ph && y + 35 > py;
    }
    public void drawEnemyTank(GraphicsContext gc) {
        //Turns and draws the enemy tank according to its direction of advance
        long currentTime = System.currentTimeMillis();
        ////periodically replaces the enemyTankImage with one of two enemyTank images, making the tank appear to shake
        if (currentTime - lastFrameChangeTime > 100) {
            toggleImage = !toggleImage;
            enemyTankImage = toggleImage ? enemyTankImage1 : enemyTankImage2;
            lastFrameChangeTime = currentTime;
        }
        double centerX=enemyTankX+enemyTankImage.getWidth()/2;
        double centerY=enemyTankY+enemyTankImage.getHeight()/2;

        gc.save();
        rotateEnemyTank(gc,angle,centerX,centerY);
        gc.drawImage(enemyTankImage,enemyTankX,enemyTankY,35,35);
        gc.restore();
    }
    private void rotateEnemyTank(GraphicsContext gc, double angle,double x,double y){
        //Turns the enemy tank according to the direction of the tank's movement
        Rotate rotate= new Rotate(angle,x,y);
        gc.setTransform(rotate.getMxx(),rotate.getMyx(),rotate.getMxy(),rotate.getMyy(),rotate.getTx(),rotate.getTy());
    }
    public double getEnemyTankX() {return enemyTankX;}
    public double getEnemyTankY() {return enemyTankY;}

}

class BigExplosion {
    private Image bigExplosionImage;
    private double bigExplosionX, bigExplosionY;
    private long startTime;
    private final long duration = 300;

    public BigExplosion(double bigExplosionX, double bigExplosionY) {
        this.bigExplosionX = bigExplosionX;
        this.bigExplosionY = bigExplosionY;
        bigExplosionImage = new Image("assets/explosion.png");
        startTime = System.currentTimeMillis();
    }
    public void drawBigExplosion(GraphicsContext gc) {
        //draws big explosion
        gc.drawImage(bigExplosionImage, bigExplosionX, bigExplosionY, 50, 50);
    }

    public boolean isFinishedBigExplosion() {
        //Returns whether the explosion has finished
        return System.currentTimeMillis() - startTime > duration;
    }
}

