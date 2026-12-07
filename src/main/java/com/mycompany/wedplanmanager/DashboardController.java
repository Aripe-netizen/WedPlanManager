package com.mycompany.wedplanmanager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private PengelolaWedPlan wedPlan;
    private Runnable onLogout;

    @FXML private Label lblJudulApp;
    @FXML private ToggleGroup tgJenisPaket;
    @FXML private RadioButton rbIndoor;
    @FXML private RadioButton rbOutdoor;
    @FXML private RadioButton rbSemiOutdoor;
    @FXML private TextField tfNamaPaket;
    @FXML private TextField tfKodePaket;
    @FXML private TextField tfHargaDasar;
    @FXML private ComboBox<String> cbKategori;
    @FXML private DatePicker dpTanggalAcara;
    @FXML private Label lblAtribut1;
    @FXML private TextField tfAtribut1;
    @FXML private Label lblAtribut2;
    @FXML private TextField tfAtribut2;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkSiapPesan;
    @FXML private Label lblErrNama;
    @FXML private Label lblErrKode;
    @FXML private Label lblErrHarga;
    @FXML private Label lblErrKategori;
    @FXML private Label lblErrKhusus;
    @FXML private TextField tfCari;
    @FXML private ListView<String> lvPaket;
    @FXML private Label lblStatus;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Akad & Resepsi", "Intimate Wedding", "Corporate & Gala");
        dpTanggalAcara.setValue(LocalDate.now());
    }

    public void setDependencies(PengelolaWedPlan wedPlan, Runnable onLogout) {
        this.wedPlan = wedPlan;
        this.onLogout = onLogout;
        muatUlangList(null);
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbIndoor.isSelected()) {
            lblAtribut1.setText("Kapasitas Gedung (orang):");
            tfAtribut1.setPromptText("Contoh: 500");
            lblAtribut2.setText("Jumlah AC (unit):");
            tfAtribut2.setPromptText("Contoh: 20");
        } else if (rbOutdoor.isSelected()) {
            lblAtribut1.setText("Luas Area (m2):");
            tfAtribut1.setPromptText("Contoh: 1000");
            lblAtribut2.setText("Jenis Tenda:");
            tfAtribut2.setPromptText("Contoh: Tenda Dome");
        } else {
            lblAtribut1.setText("Kapasitas Area (orang):");
            tfAtribut1.setPromptText("Contoh: 600");
            lblAtribut2.setText("Jenis Kanopi:");
            tfAtribut2.setPromptText("Contoh: Kanopi Transparan");
        }
    }

    @FXML
    private void handleAksiForm(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetForm".equals(sumber.getId())) {
            bersihkanForm();
            lblStatus.setText("Form direset.");
            return;
        }
        simpanPaketBaru();
    }

    @FXML
    private void handleEnterSimpan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            simpanPaketBaru();
        }
    }

    private void simpanPaketBaru() {
        bersihkanError();
        boolean valid = true;

        String nama = tfNamaPaket.getText().trim();
        String kode = tfKodePaket.getText().trim().toUpperCase();
        String hargaStr = tfHargaDasar.getText().trim();
        String kategori = cbKategori.getValue();
        String khusus1 = tfAtribut1.getText().trim();
        String khusus2 = tfAtribut2.getText().trim();

        if (nama.isEmpty() || nama.length() < 3) {
            lblErrNama.setText("Nama paket wajib diisi (minimal 3 karakter).");
            valid = false;
        }

        if (!kode.matches("^[A-Z]{3}\\d{3}$")) {
            lblErrKode.setText("Format kode harus 3 huruf + 3 angka (cth: IND003).");
            valid = false;
        } else if (kodeSudahAda(kode)) {
            lblErrKode.setText("Kode paket sudah terdaftar.");
            valid = false;
        }

        if (hargaStr.isEmpty()) {
            lblErrHarga.setText("Harga dasar wajib diisi.");
            valid = false;
        }

        if (kategori == null) {
            lblErrKategori.setText("Pilih kategori acara terlebih dahulu.");
            valid = false;
        }

        if (khusus1.isEmpty() || khusus2.isEmpty()) {
            lblErrKhusus.setText("Lengkapi atribut lokasi paket.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Periksa kembali isian form yang ditandai pesan merah.");
            return;
        }

        try {
            double harga = Double.parseDouble(hargaStr);
            if (harga <= 0) {
                throw new IllegalArgumentException("Harga dasar harus lebih dari 0.");
            }

            PaketPernikahan paketBaru;
            if (rbIndoor.isSelected()) {
                int kapasitas = Integer.parseInt(khusus1);
                int jumlahAC = Integer.parseInt(khusus2);
                paketBaru = new PaketIndoor(nama, kode, harga, kapasitas, jumlahAC);
            } else if (rbOutdoor.isSelected()) {
                double luas = Double.parseDouble(khusus1);
                paketBaru = new PaketOutdoor(nama, kode, harga, luas, khusus2);
            } else {
                int kapasitas = Integer.parseInt(khusus1);
                paketBaru = new PaketSemiOutdoor(nama, kode, harga, kapasitas, khusus2);
            }

            wedPlan.tambahPaket(paketBaru);
            muatUlangList(null);
            bersihkanForm();
            lblStatus.setText("Paket '" + nama + "' berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Paket pernikahan berhasil disimpan ke daftar.");

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "Harga, kapasitas, jumlah AC, atau luas area harus berupa angka valid.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
        }
    }

    @FXML
    private void handleLiveCari(KeyEvent event) {
        muatUlangList(tfCari.getText());
    }

    @FXML
    private void handleKlikList(MouseEvent event) {
        if (event.getClickCount() == 2) {
            int idx = lvPaket.getSelectionModel().getSelectedIndex();
            PaketPernikahan p = wedPlan.getPaket(idx);
            if (p != null) {
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Paket",
                        "Nama: " + p.getNamaPaket()
                        + "\nKode: " + p.getKodePaket()
                        + "\nLokasi: " + p.getJenisLokasi()
                        + "\nHarga: Rp" + String.format("%,.0f", p.getHargaDasar()));
            }
        }
    }

    @FXML
    private void handleFilterHargaDialog(ActionEvent event) {
        Optional<Integer> batas = DialogHelper.tampilkanPilihan(
                "Filter Harga Maksimal",
                "Pilih batas harga paket (Rp):",
                30000000,
                List.of(20000000, 25000000, 30000000, 35000000)
        );
        batas.ifPresent(maks -> {
            lvPaket.getItems().clear();
            for (int i = 0; i < wedPlan.getJumlahPaket(); i++) {
                PaketPernikahan p = wedPlan.getPaket(i);
                if (p != null && p.getHargaDasar() <= maks) {
                    lvPaket.getItems().add(p.getKodePaket() + " - " + p.getNamaPaket()
                            + " (" + p.getJenisLokasi() + ") - Rp" + String.format("%,.0f", p.getHargaDasar()));
                }
            }
            lblStatus.setText("Filter harga maksimal: Rp" + String.format("%,.0f", (double) maks));
        });
    }

    @FXML
    private void handleHapusPaket(ActionEvent event) {
        int idx = lvPaket.getSelectionModel().getSelectedIndex();
        PaketPernikahan p = wedPlan.getPaket(idx);
        if (p == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih salah satu paket pada daftar terlebih dahulu.");
            return;
        }
        boolean yakin = DialogHelper.tampilkanKonfirmasi("Konfirmasi Hapus",
                "Yakin ingin memproses/menghapus paket '" + p.getNamaPaket() + "'?");
        if (yakin) {
            try {
                PaketPernikahan ditemukan = wedPlan.cariPaket(p.getKodePaket());
                if (ditemukan instanceof DapatDipesan) {
                    ((DapatDipesan) ditemukan).pesanPaket();
                }
                muatUlangList(null);
                lblStatus.setText("Paket '" + ditemukan.getNamaPaket() + "' terverifikasi.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terproses",
                        "Paket " + ditemukan.getNamaPaket() + " berhasil diproses.");
            } catch (PaketTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Tidak Ditemukan", e.getMessage());
            }
        }
    }

    @FXML
    private void handleUbahStatusDialog(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Status Bar", "Masukkan teks status baru:", lblStatus.getText());
        hasil.ifPresent(teks -> {
            if (!teks.trim().isEmpty()) {
                lblStatus.setText(teks.trim());
            }
        });
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        wedPlan.simpanDataKeFile();
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tersimpan",
                "Data berhasil disimpan ke data_wedplan.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout",
                "Simpan data dan kembali ke halaman login?")) {
            wedPlan.simpanDataKeFile();
            if (onLogout != null) {
                onLogout.run();
            }
        }
    }

    private boolean kodeSudahAda(String kode) {
        try {
            wedPlan.cariPaket(kode);
            return true;
        } catch (PaketTidakDitemukanException e) {
            return false;
        }
    }

    private void muatUlangList(String kataKunci) {
        lvPaket.getItems().clear();
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        for (int i = 0; i < wedPlan.getJumlahPaket(); i++) {
            PaketPernikahan p = wedPlan.getPaket(i);
            if (p != null) {
                boolean cocok = kunci.isEmpty()
                        || p.getNamaPaket().toLowerCase().contains(kunci)
                        || p.getKodePaket().toLowerCase().contains(kunci);
                if (cocok) {
                    lvPaket.getItems().add(p.getKodePaket() + " - " + p.getNamaPaket()
                            + " (" + p.getJenisLokasi() + ") - Rp" + String.format("%,.0f", p.getHargaDasar()));
                }
            }
        }
    }

    private void bersihkanForm() {
        tfNamaPaket.clear();
        tfKodePaket.clear();
        tfHargaDasar.clear();
        cbKategori.setValue(null);
        dpTanggalAcara.setValue(LocalDate.now());
        tfAtribut1.clear();
        tfAtribut2.clear();
        taCatatan.clear();
        chkSiapPesan.setSelected(true);
        bersihkanError();
    }

    private void bersihkanError() {
        lblErrNama.setText("");
        lblErrKode.setText("");
        lblErrHarga.setText("");
        lblErrKategori.setText("");
        lblErrKhusus.setText("");
    }
}