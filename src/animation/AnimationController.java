package animation;

import java.util.ArrayList;
import java.util.List;

/**
 * Thread-safe animation supervisor.
 * Executes algorithm visual tasks on a dedicated background worker thread,
 * managing Pause, Resume, Reset, and Animation Speed settings safely.
 */
public class AnimationController {

    private volatile int delayMs = 150; // Speed configuration (lower is faster)
    private volatile boolean isRunning = false;
    private volatile boolean isPaused = false;
    private volatile boolean isSingleStep = false;
    
    private Thread executionThread = null;
    private final Object pauseLock = new Object();
    
    private Runnable stepCallback = null;
    private final List<AnimationStateListener> listeners = new ArrayList<>();

    /**
     * Interface to listen to changes in animator execution state.
     */
    public interface AnimationStateListener {
        /**
         * Triggered when running or paused states toggle.
         *
         * @param isRunning True if thread is active.
         * @param isPaused  True if execution is paused.
         */
        void onAnimationStateChanged(boolean isRunning, boolean isPaused);
    }

    /**
     * Starts execution of an algorithm task on a new background thread.
     * Interrupts any active execution threads first.
     *
     * @param algorithmTask The Runnable task containing algorithm steps.
     */
    public synchronized void start(Runnable algorithmTask) {
        stop(); // Ensure previous animation thread is closed

        isRunning = true;
        isPaused = false;
        isSingleStep = false;
        
        notifyListeners();

        executionThread = new Thread(() -> {
            try {
                algorithmTask.run();
            } finally {
                // Ensure state resets to idle even if thread is interrupted
                synchronized (this) {
                    isRunning = false;
                    isPaused = false;
                    isSingleStep = false;
                    executionThread = null;
                }
                notifyListeners();
            }
        }, "AlgorithmAnimatorThread");

        executionThread.start();
    }

    /**
     * Halts execution, freezing the background thread.
     */
    public void pause() {
        if (isRunning && !isPaused) {
            isPaused = true;
            notifyListeners();
        }
    }

    /**
     * Resumes a paused execution thread.
     */
    public void resume() {
        if (isRunning && isPaused) {
            synchronized (pauseLock) {
                isPaused = false;
                isSingleStep = false;
                pauseLock.notifyAll(); // Wake up wait block in the algorithm thread
            }
            notifyListeners();
        }
    }

    /**
     * Executes a single step of the algorithm and pauses again.
     */
    public void step() {
        if (isRunning) {
            synchronized (pauseLock) {
                isSingleStep = true;
                isPaused = false;
                pauseLock.notifyAll();
            }
            notifyListeners();
        }
    }

    /**
     * Stops the background thread immediately by triggering an InterruptedException.
     */
    public synchronized void stop() {
        if (executionThread != null) {
            executionThread.interrupt();
            
            // In case the thread is currently waiting in pauseLock
            synchronized (pauseLock) {
                isPaused = false;
                isSingleStep = false;
                pauseLock.notifyAll();
            }
            
            try {
                // Join briefly to ensure tidy thread cleanup
                executionThread.join(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            executionThread = null;
        }
        isRunning = false;
        isPaused = false;
        isSingleStep = false;
        notifyListeners();
    }

    /**
     * Sets the execution delay between algorithm steps.
     *
     * @param delayMs Delay in milliseconds.
     */
    public void setDelay(int delayMs) {
        this.delayMs = Math.max(5, delayMs); // Guard against zero/negative delays
    }

    public int getDelay() {
        return delayMs;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public boolean isPaused() {
        return isPaused;
    }

    /**
     * Sets a callback to execute at the completion of each step (typically canvas repaint).
     *
     * @param stepCallback Callback runnable.
     */
    public void setStepCallback(Runnable stepCallback) {
        this.stepCallback = stepCallback;
    }

    /**
     * Invoked by the background algorithm thread at each step.
     * Checks if the thread needs to wait (paused) and applies the speed delay.
     *
     * @throws InterruptedException if thread is stopped/interrupted.
     */
    public void checkPauseAndDelay() throws InterruptedException {
        // 1. Check for Pause Lock
        synchronized (pauseLock) {
            while (isPaused) {
                pauseLock.wait();
            }
            if (isSingleStep) {
                isSingleStep = false;
                isPaused = true;
            }
        }

        // 2. Perform animation frame delay
        Thread.sleep(delayMs);

        // 3. Trigger step repaint / time updates on Swing thread
        if (stepCallback != null) {
            javax.swing.SwingUtilities.invokeLater(stepCallback);
        }

        // Double check interrupt status
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Algorithm terminated by user request");
        }
    }

    // Listener Utilities
    public synchronized void addStateListener(AnimationStateListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
            // Immediately notify listener of current state
            listener.onAnimationStateChanged(isRunning, isPaused);
        }
    }

    public synchronized void removeStateListener(AnimationStateListener listener) {
        listeners.remove(listener);
    }

    private synchronized void notifyListeners() {
        for (AnimationStateListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onAnimationStateChanged(isRunning, isPaused);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
