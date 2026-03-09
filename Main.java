import javafx.animation.AnimationTimer;
import  javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.*;

public class Main extends Application{
    private double WIDTH=800;
    private double HEIGHT=600;
    private double CANVAS_WIDTH = 1200;
    private double CANVAS_HEIGHT = 900;
    private double initialPlayerX =580;
    private double initialPlayerY = 400;
    Random random=new Random();
    private AnimationTimer gameLoop;
    private int score;
    private int playerLives = 3;
    private boolean isPlayerAlive = true;
    private long respawnDelay = 1000000000;
    private long deathTime = 0;
    private boolean isPaused = false;
    private boolean isGameOver = false;
    private long nextSpawnDelay=900;
    private long lastFireTime = 0;

    Tank playerTank =new Tank(initialPlayerX,initialPlayerY);

    ArrayList<Bullet> bullets=new ArrayList<>();
    ArrayList<Explosion> smallExplosions = new ArrayList<>();
    ArrayList<BigExplosion> bigExplosions=new ArrayList<>();
    ArrayList<Bullet> enemyBullets = new ArrayList<>();

    ArrayList<EnemyTank> enemyTanks=new ArrayList<>();

    SolidBrick solidBrick=new SolidBrick();



    @Override
    public void start(Stage primaryStage) throws Exception {
        /*canvas where the game will be drawn and the can score pause menu, the gamOver text will be drawn is created,
        the key controls are set, the game loop is started, the scene is added to the window, the game is started.*/

        Group canvasGroup = new Group();
        Canvas canvas = setupCanvas(canvasGroup);
        GraphicsContext graphicsContext=canvas.getGraphicsContext2D();
        Canvas hudCanvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext hudGC = hudCanvas.getGraphicsContext2D();
        Pane root = new Pane(canvasGroup, hudCanvas);
        Scene gameScene = new Scene(root, WIDTH, HEIGHT, Color.BLACK);

        setupKeyControls(gameScene);
        startGameLoop(graphicsContext,canvasGroup,hudGC);
        playerTank.drawTank(graphicsContext);
        primaryStage.setScene(gameScene);
        primaryStage.setTitle("Tank2025");
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private Canvas setupCanvas(Group root) {
        //Creates the canvas on which the game is drawn and adds it to the root
        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        root.getChildren().add(canvas);
        return canvas;
    }
    private void setupKeyControls(Scene scene) {
        //method that checks whether the defined keys on the keyboard are pressed and runs the necessary methods
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();

            if (!isPaused && !isGameOver) {
                if (key == KeyCode.UP) {
                    playerTank.moveTank("up", solidBrick, enemyTanks);
                } else if (key == KeyCode.DOWN) {
                    playerTank.moveTank("down", solidBrick, enemyTanks);
                } else if (key == KeyCode.LEFT) {
                    playerTank.moveTank("left", solidBrick, enemyTanks);
                } else if (key == KeyCode.RIGHT) {
                    playerTank.moveTank("right", solidBrick, enemyTanks);
                } else if (key == KeyCode.X && isPlayerAlive) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastFireTime >= 200) {
                        double bulletX = playerTank.getTankX() + playerTank.getWidth() / 2 - 5;
                        double bulletY = playerTank.getTankY() + playerTank.getHeight() / 2 - 5;
                        bullets.add(new Bullet(bulletX, bulletY, playerTank.getTankDirection()));
                        lastFireTime = currentTime;
                    }
                }
            }

            if (key == KeyCode.P && !isGameOver) {
                isPaused = !isPaused;
            }

            if ((isGameOver || isPaused) && key == KeyCode.R) {
                isGameOver = false;
                isPaused = false;
                restartGame();
            }

            if ((isGameOver || isPaused) && key == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });
    }
    private void restartGame(){
        //method that starts the game from the beginning
        score = 0;
        playerLives = 3;
        isPlayerAlive = true;
        playerTank.resetPositionOfTank(initialPlayerX, initialPlayerY);
        bullets.clear();
        enemyTanks.clear();
        enemyBullets.clear();
        smallExplosions.clear();
        bigExplosions.clear();
        deathTime = 0;
        gameLoop.start();
    }
    private void startGameLoop(GraphicsContext graphicsContext,Group canvasGroup, GraphicsContext hudGC) {
        /*It creates a loop that will run continuously when the game starts, follows the current status of the game in the loop,
         produces new enemy tanks, clears the screen and redraws the map, updates and draws the playerTank, enemy tanks and other objects.*/
        final long[] lastSpawnTime = {System.currentTimeMillis()};

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateCamera(canvasGroup);
                long currentTime = System.currentTimeMillis();

                if (isPaused) {
                    renderPauseScreen(hudGC);
                    return;
                }

                spawnEnemyTankRandomly(currentTime, lastSpawnTime);
                clearScreen(graphicsContext);
                clearHud(hudGC);
                solidBrick.drawSolidBrick(graphicsContext);
                drawScoreAndLives(hudGC);
                updateEnemyTanks(graphicsContext);
                updateEnemyBullets(graphicsContext);
                updatePlayerState(now,hudGC);
                drawPlayerIfAlive(graphicsContext);
                updatePlayerBullets(graphicsContext);
                updateBigExplosions(graphicsContext);
                updateExplosions(graphicsContext);
            }
        };
        gameLoop.start();
    }
    private void updateCamera(Group canvasGroup) {
        //method that allows the camera to move in the scene centered on the player tank
        double offsetX = WIDTH / 2 - playerTank.getTankX() - playerTank.getWidth() / 2;
        double offsetY = HEIGHT / 2 - playerTank.getTankY() - playerTank.getHeight() / 2;

        //Restricts the camera boundaries so it does not go off-canvas
        offsetX = clamp(offsetX, WIDTH - CANVAS_WIDTH, 0);
        offsetY = clamp(offsetY, HEIGHT - CANVAS_HEIGHT, 0);

        canvasGroup.setLayoutX(offsetX);
        canvasGroup.setLayoutY(offsetY);
    }
    private double clamp(double value, double min, double max) {
        //determines the necessary boundaries so that the camera does not go off the map
        return Math.max(min, Math.min(max, value));
    }
    private void renderPauseScreen(GraphicsContext graphicsContext) {
        //Method that pauses the game and opens the pause menu when the P key is pressed
        graphicsContext.setFill(Color.BLACK);
        graphicsContext.fillRect(0, 0, 800, 600);
        drawPauseMenu(graphicsContext);
    }
    private void drawPauseMenu(GraphicsContext graphicsContext) {
        //Draws the pause menu on the hudGC canvas of the same size as the gameScene
        graphicsContext.setFill(Color.color(0, 0, 0, 0.6));
        graphicsContext.fillRect(0, 0, 800, 600);
        graphicsContext.setFill(Color.WHITE);
        graphicsContext.setFont(new Font("Arial", 24));
        graphicsContext.fillText("PAUSED", 330, 250);
        graphicsContext.fillText("Press R to Restart", 270, 290);
        graphicsContext.fillText("Press ESC to Close Game", 240, 330);
    }

    private void spawnEnemyTankRandomly(long currentTime, long[] lastSpawnTime) {
        //spawns enemy tanks at random locations on the stage at random intervals
        //Checks if a certain amount of time has passed and how many enemy tanks are on the stage
        if (currentTime - lastSpawnTime[0] >nextSpawnDelay && enemyTanks.size() <9 ) {
            Random random = new Random();
            boolean positionFound = false;
            int attempts = 0;

            //chooses a random location from the top of the screen to place the jewelry
            while (!positionFound && attempts < 10) {
                double x = 30 + random.nextInt(1165 - 30 - 35);
                double y = 30;
                boolean collision = false;

                //Checks if there is another enemy tank at the selected location,if that position is full, a new position is selected
                for (EnemyTank existing : enemyTanks) {
                    double ex = existing.getEnemyTankX();
                    double ey = existing.getEnemyTankY();

                    if (x < ex + 35 && x + 35 > ex && y < ey + 35 && y + 35 > ey) {
                        collision = true;
                        break;
                    }
                }

                //If there is no conflict, a new tank is created at the location
                if (!collision) {
                    enemyTanks.add(new EnemyTank(x, y));
                    lastSpawnTime[0] = currentTime;
                    nextSpawnDelay=900+random.nextInt(151);
                    positionFound = true;
                }
                attempts++;
            }
        }
    }

    private void clearHud(GraphicsContext gc) {
        //Clears the HudGC canvas where the pause menu appears and the gameOver text is written.
        gc.clearRect(0, 0, WIDTH, HEIGHT);
    }
    private void clearScreen(GraphicsContext graphicsContext) {
        //canvas of the walls where the player tank and enemy tanks are drawn only clears the areas visible to the camera
        double offsetX = WIDTH / 2 - playerTank.getTankX() - playerTank.getWidth() / 2;
        double offsetY = HEIGHT / 2 - playerTank.getTankY() - playerTank.getHeight() / 2;

        offsetX = Math.min(0, Math.max(WIDTH - CANVAS_WIDTH, offsetX));
        offsetY = Math.min(0, Math.max(HEIGHT - CANVAS_HEIGHT, offsetY));

        // Cleans the visible part of the screen
        graphicsContext.clearRect(-offsetX, -offsetY, WIDTH, HEIGHT);
    }
    private void drawScoreAndLives(GraphicsContext graphicsContext) {
        //Draws the player tank's score to the canvas at the top of the screen
        graphicsContext.setFill(Color.WHITE);
        graphicsContext.setFont(new Font("Arial", 20));
        graphicsContext.fillText("Score: " + score, 30, 40);
        graphicsContext.fillText("Lives: " + playerLives, 30, 60);

    }
    private void updateEnemyTanks(GraphicsContext graphicsContext) {
        //All enemy tanks are taken from enemyTanks in order, drawn, moved and fired if necessary.
        Iterator<EnemyTank> iterator = enemyTanks.iterator();
        while (iterator.hasNext()) {
            EnemyTank enemy = iterator.next();
            enemy.drawEnemyTank(graphicsContext);
            enemy.moveEnemyTank(solidBrick, enemyTanks, playerTank);
            if (enemy.shouldShoot()) {
                Bullet newBullet = enemy.shoot();
                enemyBullets.add(newBullet);
            }
        }
    }

    private void updateEnemyBullets(GraphicsContext graphicsContext) {
        //Moves the projectile fired by the enemy tank and destroys it if it hits a wall or playerTank.
        Iterator<Bullet> iterator = enemyBullets.iterator();
        while (iterator.hasNext()) {
            Bullet bullet = iterator.next();
            bullet.moveBullet();
            bullet.drawBullet(graphicsContext);
            //Checks if a bullet hit the playerTank
            if (checkPlayerHit(bullet)) {
                iterator.remove();
                return;
            }

            //Checks if the bullet hits the wall,if it does it produces a small explosion
            if (solidBrick.checkCollision(bullet.getBulletX(), bullet.getBulletY(), bullet.getBulletWidth(), bullet.getBulletHeight()) ||
                    bullet.isOutOfBounds()) {
                smallExplosions.add(new Explosion(bullet.getBulletX(), bullet.getBulletY()));
                iterator.remove();
            }
        }
    }
    private boolean checkPlayerHit(Bullet bullet) {
        //Checks if enemy bullet hits playerTank,If it does, the player is deleted by exploding, and the player's health decreases.
        if (isPlayerAlive &&
                bullet.getBulletX() < playerTank.getTankX() + playerTank.getWidth() &&
                bullet.getBulletX() + bullet.getBulletWidth() > playerTank.getTankX() &&
                bullet.getBulletY() < playerTank.getTankY() + playerTank.getHeight() &&
                bullet.getBulletY() + bullet.getBulletHeight() > playerTank.getTankY()) {

            bigExplosions.add(new BigExplosion(playerTank.getTankX(), playerTank.getTankY()));
            playerLives--;
            isPlayerAlive = false;
            deathTime = System.nanoTime();
            return true;
        }
        return false;
    }
    private void updatePlayerState(long now,GraphicsContext graphicsContext) {
        //playerTank can be redirected according to the lives of its , or the game will be over and the text Game Over will be printed.
        if (!isPlayerAlive) {
            //If the health is exhausted, the last bigExplosion is drawn and then Game Over is printed.
            if (playerLives == 0) {
                isGameOver = true;
                boolean allExplosionsFinished = true;
                for (BigExplosion explosion : bigExplosions) {
                    if (!explosion.isFinishedBigExplosion()) {
                        allExplosionsFinished = false;
                        break;
                    }
                }
                if (now - deathTime > 1_000_000_000L && allExplosionsFinished) {
                    drawGameOverScreen(graphicsContext);
                    gameLoop.stop();
                }
            } else {//If the health is not exhausted, the tank will be redrawn in its original position after a certain period of time.
                if (System.nanoTime() - deathTime > respawnDelay) {
                    playerTank.resetPositionOfTank(initialPlayerX, initialPlayerY);
                    isPlayerAlive = true;
                }
            }
        }
    }
    private void drawGameOverScreen(GraphicsContext graphicsContext) {
        //Prints the game's end and the player's score
        graphicsContext.setFill(Color.RED);
        graphicsContext.setFont(new Font("Arial", 25));
        graphicsContext.fillText("GAME OVER!", 320, 140);
        graphicsContext.fillText("Your Score: " + score, 310, 170);
        graphicsContext.fillText("Press R to restart!", 310, 220);
    }
    private void drawPlayerIfAlive(GraphicsContext graphicsContext) {
        //If the player's health is not exhausted, the player draws the Tank.
        if (isPlayerAlive) {
            playerTank.drawTank(graphicsContext);
        }
    }
    private void updatePlayerBullets(GraphicsContext graphicsContext) {
        //Updating the projectiles fired by the player, moving them, checking collisions and drawing them on the screen.
        Iterator<Bullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            Bullet bullet = iterator.next();
            bullet.moveBullet();

            //Checks if the bullet hits the enemy tank
            if (checkEnemyHit(bullet, iterator)) {
                continue;
            }

            //Checks if the bullet hits the walls, if it does, deletes it from the list and explodes it with smallExplosion
            if (solidBrick.checkCollision(bullet.getBulletX(), bullet.getBulletY(), bullet.getBulletWidth(), bullet.getBulletHeight()) ||
                    bullet.isOutOfBounds()) {
                smallExplosions.add(new Explosion(bullet.getBulletX(), bullet.getBulletY()));
                iterator.remove();
            } else {
                bullet.drawBullet(graphicsContext);
            }
        }
    }
    private boolean checkEnemyHit(Bullet bullet, Iterator<Bullet> iterator) {
        /*Checks if the bullet collides with the enemy Tank. If it collides,
        a big Explosion occurs, the player's score increases, and the enemyTank is deleted.*/
        Iterator<EnemyTank> enemyIterator = enemyTanks.iterator();
        while (enemyIterator.hasNext()) {
            EnemyTank enemy = enemyIterator.next();
            if (bullet.getBulletX() < enemy.getEnemyTankX() + 35 &&
                    bullet.getBulletX() + bullet.getBulletWidth() > enemy.getEnemyTankX() &&
                    bullet.getBulletY() < enemy.getEnemyTankY() + 35 &&
                    bullet.getBulletY() + bullet.getBulletHeight() > enemy.getEnemyTankY()) {

                bigExplosions.add(new BigExplosion(enemy.getEnemyTankX(), enemy.getEnemyTankY()));
                enemyIterator.remove();
                iterator.remove();
                score += 100;
                return true;
            }
        }
        return false;
    }
    private void updateBigExplosions(GraphicsContext graphicsContext) {
        //bigExplosion goes through all the explosions in it and draws them one by one and deletes them when finished
        Iterator<BigExplosion> iterator = bigExplosions.iterator();
        while (iterator.hasNext()) {
            BigExplosion e = iterator.next();
            e.drawBigExplosion(graphicsContext);
            if (e.isFinishedBigExplosion()) {
                iterator.remove();
            }
        }
    }
    private void updateExplosions(GraphicsContext graphicsContext) {
        //draws the explosions inside the explosion in order and then deletes them
        Iterator<Explosion> iterator = smallExplosions.iterator();
        while (iterator.hasNext()) {
            Explosion e = iterator.next();
            e.drawExplosion(graphicsContext);
            if (e.isFinishedExplosion()) {
                iterator.remove();
            }
        }


    }
    public static void main(String[] args){
        launch(args);
    }

}
