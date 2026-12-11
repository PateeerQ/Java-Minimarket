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

    String getJudul();

    String getStatusMember();

    double hitungDiskon(double total);

    default String infoTambahan() {
        return null;
    }

    default boolean prosesTransaksi(Connection conn, Scanner input) {
        System.out.println("\n=== " + getJudul() + " ===");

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

        String nama;
        double harga;
        int stok;
        try (PreparedStatement p = conn.prepareStatement(
                "SELECT nama_barang, harga, stok FROM barang WHERE id_barang = ?")) {
            p.setString(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Barang tidak ditemukan!");
                    return false;
                }
                nama = rs.getString("nama_barang");
                harga = rs.getDouble("harga");
                stok = rs.getInt("stok");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e);
            return false;
        }

        int qty = 1;
        /*System.out.print("Jumlah\t\t: ");
        qty = Integer.parseInt(input.nextLine().trim());*/
        // lepas comment atas kalau mau pake sistem jumlah wkwkw

        if (qty <= 0 || qty > stok) {
            System.out.println("Jumlah tidak valid / stok kurang (sisa " + stok + ")");
            return false;
        }

        double total = harga * qty;
        double diskon = hitungDiskon(total);
        double bayar = total - diskon;

        System.out.printf("%nTotal Belanja\t: Rp %,.0f%n", total);
        System.out.printf("Diskon\t\t: Rp %,.0f%n", diskon);
        System.out.printf("Total Bayar\t: Rp %,.0f%n", bayar);
        System.out.print("Metode Bayar\t: ");
        String metode = input.nextLine().trim();

        String kodeTransaksi = simpanTransaksi(conn, id, qty, harga, total, diskon, bayar, metode);
        if (kodeTransaksi == null) {
            return false;
        }

        String tanggal = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        System.out.println("\n=== STRUK TRANSAKSI ===");
        System.out.println("Kode\t\t: " + kodeTransaksi);
        System.out.println("Tanggal\t\t: " + tanggal);
        
        String info = infoTambahan();
        if (info != null) System.out.println(info);
        
        System.out.printf("Item\t\t: %s x %d%n", nama, qty);
        System.out.printf("Total\t\t: Rp %,.0f%n", total);
        System.out.printf("Diskon\t\t: Rp %,.0f%n", diskon);
        System.out.printf("Bayar\t\t: Rp %,.0f%n", bayar);
        System.out.println("Metode\t\t: " + metode);
        System.out.println("Terima Kasih :)");
        return true;
    }

    private String simpanTransaksi(Connection conn, String idBarang, int qty, double harga,
                                   double total, double diskon, double bayar, String metode) {
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement u = conn.prepareStatement(
                    "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?")) {
                u.setInt(1, qty);
                u.setString(2, idBarang);
                u.setInt(3, qty);
                if (u.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Stok tidak mencukupi!");
                    return null;
                }
            }

            int idTransaksi;
            try (PreparedStatement t = conn.prepareStatement(
                    "INSERT INTO transaksi (total, diskon, total_bayar, metode_pembayaran, status_member) "
                  + "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                t.setDouble(1, total);
                t.setDouble(2, diskon);
                t.setDouble(3, bayar);
                t.setString(4, metode);
                t.setString(5, getStatusMember());
                t.executeUpdate();
                try (ResultSet keys = t.getGeneratedKeys()) {
                    keys.next();
                    idTransaksi = keys.getInt(1);
                }
            }

            String kode = String.format("TRS%07d", idTransaksi); 
            try (PreparedStatement k = conn.prepareStatement(
                    "UPDATE transaksi SET kode_transaksi = ? WHERE id_transaksi = ?")) {
                k.setString(1, kode);
                k.setInt(2, idTransaksi);
                k.executeUpdate();
            }

            try (PreparedStatement d = conn.prepareStatement(
                    "INSERT INTO detail_transaksi (id_transaksi, id_barang, jumlah, harga, subtotal) "
                  + "VALUES (?, ?, ?, ?, ?)")) {
                d.setInt(1, idTransaksi);
                d.setString(2, idBarang);
                d.setInt(3, qty);
                d.setDouble(4, harga);
                d.setDouble(5, harga * qty);
                d.executeUpdate();
            }

            conn.commit();
            return kode;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) { }
            System.out.println("[ERROR] Transaksi dibatalkan: " + e.getMessage());
            return null;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }
}