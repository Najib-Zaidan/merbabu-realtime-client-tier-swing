package worker;

import api.KetersediaanApi;
import model.KetersediaanAlat;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Memuat data ketersediaan di thread latar supaya UI tidak freeze.
 * Hasil dikirim kembali ke controller lewat callback (dijalankan di Event Dispatch Thread).
 */
public class KetersediaanLoadWorker extends SwingWorker<List<KetersediaanAlat>, Void> {

    private final KetersediaanApi api;
    private final Consumer<List<KetersediaanAlat>> onSuccess;
    private final Consumer<Exception> onError;

    public KetersediaanLoadWorker(KetersediaanApi api,
                                  Consumer<List<KetersediaanAlat>> onSuccess,
                                  Consumer<Exception> onError) {
        this.api = api;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<KetersediaanAlat> doInBackground() throws Exception {
        return api.ambilSemua();
    }

    @Override
    protected void done() {
        try {
            onSuccess.accept(get());
        } catch (ExecutionException e) {
            onError.accept(e.getCause() instanceof Exception ex ? ex : e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onError.accept(e);
        }
    }
}
