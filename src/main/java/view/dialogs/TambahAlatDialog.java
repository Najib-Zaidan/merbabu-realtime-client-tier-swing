package view.dialogs;

import api.AlatApi;
import model.Alat;
import model.Kategori;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Dialog tambah (lama = null) atau edit alat. */
public class TambahAlatDialog extends FormDialog {

    private final Alat lama;
    private final JComboBox<Kategori> kategoriCombo = new JComboBox<>();
    private final JTextField kodeField = new JTextField();
    private final JTextField namaField = new JTextField();
    private final JTextField merekField = new JTextField();
    private final JTextArea spesifikasiArea = new JTextArea(3, 20);
    private final JSpinner jumlahSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000000, 1));
    private final JTextField satuanField = new JTextField("unit");
    private final JTextField fotoField = new JTextField();
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"aktif", "nonaktif"});

    public TambahAlatDialog(Window owner, Alat lama, List<Kategori> kategori, Runnable onTersimpan) {
        super(owner, lama == null ? "Tambah Alat" : "Edit Alat", onTersimpan);
        this.lama = lama;

        kategori.forEach(kategoriCombo::addItem);
        kategoriCombo.setSelectedIndex(-1);
        spesifikasiArea.setLineWrap(true);
        spesifikasiArea.setWrapStyleWord(true);
        if (lama != null) isiForm(kategori);

        addField("Kategori Alat *", kategoriCombo);
        addField("Kode Alat *", kodeField);
        addField("Nama Alat *", namaField);
        addField("Merek", merekField);
        addField("Spesifikasi", new JScrollPane(spesifikasiArea));
        addField("Jumlah Total", jumlahSpinner);
        addField("Satuan *", satuanField);
        addField("Foto Alat (Path)", fotoField);
        addField("Status Data", statusCombo);
        susun(520, 680);
    }

    private void isiForm(List<Kategori> kategori) {
        kategori.stream().filter(k -> k.id() == lama.idKategori()).findFirst()
            .ifPresent(kategoriCombo::setSelectedItem);
        kodeField.setText(lama.kode());
        namaField.setText(lama.nama());
        merekField.setText(lama.merek());
        spesifikasiArea.setText(lama.spesifikasi());
        jumlahSpinner.setValue(lama.jumlah());
        satuanField.setText(lama.satuan());
        fotoField.setText(lama.foto());
        statusCombo.setSelectedItem(lama.status());
    }

    @Override
    protected Tugas buatTugas() {
        Kategori k = (Kategori) kategoriCombo.getSelectedItem();
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        String satuan = satuanField.getText().trim();
        if (k == null || kode.isEmpty() || nama.isEmpty() || satuan.isEmpty()) {
            peringatan("Kategori, kode, nama, dan satuan wajib diisi.");
            return null;
        }
        Alat baru = new Alat(lama == null ? 0 : lama.id(), k.id(), k.nama(), kode, nama,
            merekField.getText().trim(), spesifikasiArea.getText().trim(),
            (Integer) jumlahSpinner.getValue(), satuan, fotoField.getText().trim(),
            (String) statusCombo.getSelectedItem());
        return () -> new AlatApi().simpan(baru);
    }
}
