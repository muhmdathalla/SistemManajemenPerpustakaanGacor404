package report;

import java.awt.Component;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.Transaction;

public class ReportGenerator {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void exportTransactions(Component parent, List<Transaction> transactions, String format) {
        String ext;
        switch (format.toUpperCase()) {
            case "CSV" -> ext = "csv";
            case "PDF" -> ext = "pdf";
            default -> ext = "txt";
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Transaksi");
        chooser.setSelectedFile(new java.io.File("laporan_transaksi_gacor404." + ext));
        chooser.setFileFilter(new FileNameExtensionFilter(
                "File " + ext.toUpperCase(), ext));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = chooser.getSelectedFile();
        String path = file.getAbsolutePath();
        if (!path.toLowerCase().endsWith("." + ext)) {
            path += "." + ext;
        }

        try {
            switch (format.toUpperCase()) {
                case "CSV" -> exportCsv(path, transactions);
                case "PDF" -> exportPdf(path, transactions);
                default -> exportTxt(path, transactions);
            }
            JOptionPane.showMessageDialog(parent,
                    "Laporan berhasil disimpan:\n" + path,
                    "Ekspor Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal mengekspor laporan: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportTxt(String path, List<Transaction> transactions) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, StandardCharsets.UTF_8))) {
            writer.write("LAPORAN TRANSAKSI PERPUSTAKAAN DIGITAL GACOR404");
            writer.newLine();
            writer.write("Dicetak: " + LocalDateTime.now().format(DT_FMT));
            writer.newLine();
            writer.write("=".repeat(90));
            writer.newLine();
            writer.write(String.format("%-6s %-20s %-28s %-12s %-12s %-10s %10s%n",
                    "ID", "Anggota", "Buku", "Pinjam", "Kembali", "Status", "Denda"));
            writer.write("-".repeat(90));
            writer.newLine();
            double totalFine = 0;
            for (Transaction t : transactions) {
                writer.write(String.format("%-6d %-20s %-28s %-12s %-12s %-10s %10.0f%n",
                        t.getTransactionId(),
                        safe(t.getMemberName()),
                        safe(t.getBookTitle()),
                        t.getBorrowDate(),
                        t.getReturnDate() != null ? t.getReturnDate() : "-",
                        t.getStatus(),
                        t.getFine()));
                totalFine += t.getFine();
            }
            writer.write("-".repeat(90));
            writer.newLine();
            writer.write(String.format("Total transaksi: %d | Total denda: Rp %.0f%n",
                    transactions.size(), totalFine));
        }
    }

    private void exportCsv(String path, List<Transaction> transactions) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, StandardCharsets.UTF_8))) {
            writer.write("transaction_id,member_name,book_title,borrow_date,return_date,status,fine");
            writer.newLine();
            for (Transaction t : transactions) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%.2f%n",
                        t.getTransactionId(),
                        csvEscape(t.getMemberName()),
                        csvEscape(t.getBookTitle()),
                        t.getBorrowDate(),
                        t.getReturnDate() != null ? t.getReturnDate() : "",
                        t.getStatus(),
                        t.getFine()));
            }
        }
    }

    private void exportPdf(String path, List<Transaction> transactions) throws IOException {
        StringBuilder content = new StringBuilder();
        content.append("BT\n/F1 12 Tf\n50 750 Td (Laporan Transaksi Gacor404) Tj\nET\n");
        int y = 720;
        for (Transaction t : transactions) {
            String line = String.format("ID:%d | %s | %s | %s | Denda:%.0f",
                    t.getTransactionId(),
                    safe(t.getMemberName()),
                    safe(t.getBookTitle()),
                    t.getStatus(),
                    t.getFine());
            if (line.length() > 80) {
                line = line.substring(0, 80);
            }
            content.append("BT\n/F1 9 Tf\n50 ").append(y).append(" Td (")
                    .append(escapePdfText(line)).append(") Tj\nET\n");
            y -= 16;
            if (y < 60) {
                break;
            }
        }

        int streamLen = content.length();
        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");
        pdf.append("1 0 obj<< /Type /Catalog /Pages 2 0 R >>endobj\n");
        pdf.append("2 0 obj<< /Type /Pages /Kids [3 0 R] /Count 1 >>endobj\n");
        pdf.append("3 0 obj<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] ")
                .append("/Contents 4 0 R /Resources<< /Font<< /F1 5 0 R >> >> >>endobj\n");
        pdf.append("4 0 obj<< /Length ").append(streamLen).append(" >>stream\n");
        pdf.append(content);
        pdf.append("endstream\nendobj\n");
        pdf.append("5 0 obj<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>endobj\n");
        pdf.append("xref\n0 6\n0000000000 65535 f \n");
        pdf.append("trailer<< /Size 6 /Root 1 0 R >>\nstartxref\n0\n%%EOF\n");

        try (FileWriter writer = new FileWriter(path, StandardCharsets.ISO_8859_1)) {
            writer.write(pdf.toString());
        }
    }

    private String safe(String value) {
        return value == null ? "-" : value;
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private String escapePdfText(String text) {
        return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}
