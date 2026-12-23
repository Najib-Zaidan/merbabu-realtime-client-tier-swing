package view.dialogs;

import api.PenyewaApi;
import model.Penyewa;

import javax.swing.*;
import java.awt.*;

/** Dialog tambah (lama = null) atau edit penyewa. */
public class TambahPenyewaDialog extends FormDialog {

    private final Penyewa lama;
    private final JTextField namaField = new JTextField();
    private final JTextField identitasField = new JTextField();
    private final JTextField teleponField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextArea alamatArea = new JTextArea(4, 20);

    public TambahPenyewaDialog(Window owner, Penyewa lama, Runnable onTersimpan) {
        super(owner, lama == null ? "Tambah Penyewa" : "Edit Penyewa", onTersimpan);
        this.lama = lama;

        alamatArea.setLineWrap(true);
        alamatArea.setWrapStyleWord(true);
        if (lama != null) {
            namaField.setText(lama.nama());
            identitasField.setText(lama.noIdentitas());
            teleponField.setText(lama.telepon());
            emailField.setText(lama.email());
            alamatArea.setText(lama.alamat());
        }

        addField("Nama Penyewa *", namaField);
        addField("Nomor Identitas", identitasField);
        addField("Nomor Telepon *", teleponField);
        addField("Email", emailField);
        addField("Alamat", new JScrollPane(alamatArea));
        susun(500, 570);
    }

    @Override
    protected Tugas buatTugas() {
        String nama = namaField.getText().trim();
        String telepon = teleponField.getText().trim();
        if (nama.isEmpty() || telepon.isEmpty()) {
            peringatan("Nama penyewa dan nomor telepon wajib diisi.");
            return null;
        }
        Penyewa baru = new Penyewa(lama == null ? 0 : lama.id(), nama, identitasField.getText().trim(),
            telepon, emailField.getText().trim(), alamatArea.getText().trim());
        return () -> new PenyewaApi().simpan(baru);
    }
}
