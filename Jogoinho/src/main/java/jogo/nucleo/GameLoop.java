package jogo.nucleo;

import javax.swing.SwingUtilities;
import java.lang.reflect.InvocationTargetException;

public class GameLoop implements Runnable {
    private final Jogo jogo;
    private final Runnable atualizarInterface;
    private volatile boolean executando;
    private Thread thread;

    public GameLoop(Jogo jogo, Runnable atualizarInterface) {
        this.jogo = jogo;
        this.atualizarInterface = atualizarInterface;
    }

    public synchronized void iniciar() {
        if (executando) return;
        executando = true;
        thread = new Thread(this, "GameLoop");
        thread.setDaemon(true);
        thread.start();
    }

    public void parar() {
        executando = false;
        if (thread != null) thread.interrupt();
    }

    @Override
    public void run() {
        while (executando) {
            try {
                SwingUtilities.invokeAndWait(() -> {
                    jogo.atualizar();
                    atualizarInterface.run();
                });
                Thread.sleep(16);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (InvocationTargetException e) {
                e.getCause().printStackTrace();
                parar();
            }
        }
    }
}

