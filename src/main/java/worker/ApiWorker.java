package worker;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * SwingWorker umum: menjalankan tugas (biasanya panggilan API) di thread latar,
 * lalu mengirim hasilnya ke callback yang berjalan di Event Dispatch Thread.
 */
public class ApiWorker<T> extends SwingWorker<T, Void> {

    private final Callable<T> tugas;
    private final Consumer<T> onSukses;
    private final Consumer<Exception> onGagal;

    public ApiWorker(Callable<T> tugas, Consumer<T> onSukses, Consumer<Exception> onGagal) {
        this.tugas = tugas;
        this.onSukses = onSukses;
        this.onGagal = onGagal;
    }

    @Override
    protected T doInBackground() throws Exception {
        return tugas.call();
    }

    @Override
    protected void done() {
        try {
            onSukses.accept(get());
        } catch (ExecutionException e) {
            Throwable sebab = e.getCause();
            onGagal.accept(sebab instanceof Exception ex ? ex : e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onGagal.accept(e);
        }
    }
}
