
import javazoom.jl.player.Player;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundManager {

    private volatile boolean loopRunning = false;
    private volatile Player loopPlayer;
    private volatile Thread loopThread;

    public synchronized void playLoop(String filePath) {
        stop();

        loopRunning = true;

        Thread newThread = new Thread(() -> {

            while (loopRunning
                    && Thread.currentThread() == loopThread
                    && !Thread.currentThread().isInterrupted()) {

                Player player = null;

                try (InputStream input = new BufferedInputStream(
                        new FileInputStream(filePath))) {

                    player = new Player(input);
                    loopPlayer = player;

                    // Check again before starting playback.
                    if (!loopRunning
                            || Thread.currentThread() != loopThread) {
                        player.close();
                        break;
                    }

                    player.play();

                } catch (Exception e) {
                    if (loopRunning) {
                        System.out.println("Sound error: " + e.getMessage());
                    }
                    break;

                } finally {
                    if (player != null) {
                        player.close();

                        if (loopPlayer == player) {
                            loopPlayer = null;
                        }
                    }
                }
            }
        });

        loopThread = newThread;
        newThread.start();
    }

    public void playOnce(String filePath) {
        new Thread(() -> {
            try (InputStream input = new BufferedInputStream(
                    new FileInputStream(filePath))) {

                Player player = new Player(input);
                player.play();

            } catch (Exception e) {
                System.out.println("Sound error: " + e.getMessage());
            }
        }).start();
    }

    public synchronized void stop() {

        // Tell the looping thread not to restart the sound.
        loopRunning = false;

        // Stop the currently playing MP3.
        if (loopPlayer != null) {
            loopPlayer.close();
            loopPlayer = null;
        }

        // Interrupt the looping thread.
        if (loopThread != null) {
            loopThread.interrupt();
            loopThread = null;
        }
    }
}


