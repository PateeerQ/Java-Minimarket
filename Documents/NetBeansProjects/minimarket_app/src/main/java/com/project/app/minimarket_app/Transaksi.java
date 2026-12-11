package com.project.app.minimarket_app;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 *
 * @author Pateeer
 */
public interface Transaksi {

    // Judul yang tampil di awal transaksi
    String getJudul();

    // Besar diskon dari total belanja
    double hitungDiskon(double total);

    // Baris tambahan di struk (misal kode member), null jika tidak ada
    default String infoTambahan() {
        return null;
    }

    // Alur transaksi yang sama untuk semua jenis penjualan
    default boolean prosesTransaksi(Connection conn, Scanner input) {
        System.out.println("\n=== " + getJudul() + " ===");

        // ===== Tampilkan daftar barang =====
        System.out.println("Daftar Barang:");
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM barang")) {
            while (rs.next()) {
                System.out.printf("%s %-20s Rp %,.0f (stok: %d)%n",
                    rs.getString("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getDouble("harga"),
                    rs.getInt("stok"));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e);
            return false;
        }

        System.out.print("\nPilih ID Barang\t: ");
        String id = input.nextLine().trim();

        double total;
        String daftarItem;

        try (PreparedStatement p = conn.prepareStatement(
                "SELECT nama_barang, harga, stok FROM barang WHERE id_barang = ?")) {
            p.setString(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Barang tidak ditemukan!");
                    return false;
                }
                String nama = rs.getString("nama_barang");
                double harga = rs.getDouble("harga");
                int stok = rs.getInt("stok");
                int qty = 1;

                /*System.out.print("Jumlah\t\t: ");
                qty = Integer.parseInt(input.nextLine().trim());*/
                // uncomment atas kalau mau pake sistem jumlah

                if (qty <= 0 || qty > stok) {
                    System.out.println("Jumlah tidak valid / stok kurang (sisa " + stok + ")");
                    return false;
                }

                try (PreparedStatement u = conn.prepareStatement(
                        "UPDATE barang SET stok = stok - ? WHERE id_barang = ?")) {
                    u.setInt(1, qty);
                    u.setString(2, id);
                    u.executeUpdate();
                }

                total = harga * qty;
                daftarItem = String.format("Item\t\t: %s x %d%n", nama, qty);
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e);
            return false;
        }

        double diskon = hitungDiskon(total);
        double bayar = total - diskon;

        System.out.printf("%nTotal Belanja\t: Rp %,.0f%n", total);
        System.out.printf("Diskon\t\t: Rp %,.0f%n", diskon);
        System.out.printf("Total Bayar\t: Rp %,.0f%n", bayar);
        System.out.print("Metode Bayar\t: ");
        String metode = input.nextLine().trim();

        String tanggal = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        System.out.println("\n=== STRUK TRANSAKSI ===");
        System.out.println("Tanggal\t\t: " + tanggal);
        String info = infoTambahan();
        if (info != null) System.out.println(info);
        System.out.print(daftarItem);
        System.out.printf("Total\t\t: Rp %,.0f%n", total);
        System.out.printf("Diskon\t\t: Rp %,.0f%n", diskon);
        System.out.printf("Bayar\t\t: Rp %,.0f%n", bayar);
        System.out.println("Metode\t\t: " + metode);
        System.out.println("Terima Kasih :)");
        return true;
    }
}