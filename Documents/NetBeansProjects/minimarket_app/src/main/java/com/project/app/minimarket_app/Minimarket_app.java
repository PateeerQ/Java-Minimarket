/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.project.app.minimarket_app;

/**
 *
 * @author Pateeer
 */

import java.sql.*;
import java.util.Scanner;

public class Minimarket_app {

    public static void main(String[] args) {
        Connection conn = KoneksiDB.getConnection();
        
        if (conn == null) {
            System.out.println("[Connection] Lost");
        } else {
            Scanner input = new Scanner(System.in);

            System.out.println("=== Pilih menu ===");
            System.out.println("1. Input Data");
            System.out.println("2. Transaksi Penjualan");
            System.out.print("Pilih Nomor Menu: ");

            switch(input.nextInt())
            {
                case 1:
                {
                    Input(conn, input);
                    break;
                }
                case 2:
                {
                    Transaksi(conn, input);
                    break;
                }
            }
        }
    }
    
    public static boolean Input(Connection conn, Scanner input)
    {
        input.nextLine();
        Barang item = new Barang();
        
        System.out.println("=== INPUT DATA BARANG ===");
        System.out.print("ID Barang\t: ");
        item.setIdBarang(input.nextLine().trim());
        
        System.out.print("Nama Barang\t: ");
        item.setNamaBarang(input.nextLine().trim());
        
        System.out.print("Harga\t\t: ");
        item.setHarga(input.nextDouble());
        
        System.out.print("Stok\t\t: ");
        item.setStok(input.nextInt());
        
        String sql = "INSERT INTO barang (id_barang, nama_barang, harga, stok) VALUE (?, ?, ?, ?)";
        
        boolean success = false;
        try {
            PreparedStatement p = conn.prepareStatement(sql);
            p.setString(1, item.getIdBarang());
            p.setString(2, item.getNamaBarang());
            p.setDouble(3, item.getHarga());
            p.setInt(4, item.getStok());
            p.execute();
            success = true;
        } catch (SQLException err) {
            System.out.println("[ERROR] " + err);
        } finally {
            if (success) {
                System.out.println("Data berhasil di simpan!\n\n");
                main(null);
            }
        }
        return true;
    }
    
    public static boolean Transaksi(Connection conn, Scanner input)
    {
        input.nextLine();
        System.out.println("=== TRANSAKSI PENJUALAN ===");
        System.out.print("Kode Member (kosong jika non-member): ");
        String kodeMember = input.nextLine().trim();
        
        Double total;
        String daftarItem;
        
        boolean isMember = !kodeMember.isEmpty();

        // ===== Tampilkan daftar barang =====
        System.out.println("\nDaftar Barang:");
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM barang")) {
            while (rs.next()) {
                System.out.printf("%s - %-20s Rp %,.0f (stok: %d)%n",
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

        try (
            PreparedStatement p = conn.prepareStatement(
                "SELECT nama_barang, harga, stok FROM barang WHERE id_barang = ?")
            ) 
        {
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
                qty = Integer.parseInt(input.nextLine().trim());
                if (qty <= 0 || qty > stok) {
                    System.out.println("Jumlah tidak valid / stok kurang (sisa " + stok + ")");
                    return false;
                }*/ 
                // uncomment atas kalau mau pake sistem jumlah wkwkww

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

        double diskon = isMember ? total * 0.10 : 0;
        double bayar = total - diskon;

        System.out.printf("%nTotal Belanja\t: Rp %,.0f%n", total);
        System.out.printf("Diskon Member\t: Rp %,.0f%n", diskon);
        System.out.printf("Total Bayar\t: Rp %,.0f%n", bayar);
        System.out.print("Metode Bayar\t: ");
        String metode = input.nextLine().trim();

        String tanggal = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        
        String no_trx = String.format("TRS%2d", (int)(Math.random() * (999 - 1 + 1)) + 1);
        
        System.out.println("\n=== STRUK TRANSAKSI ===");
        System.out.println("No. Transaksi\t\t: " + no_trx);
        System.out.println("Tanggal\t\t: " + tanggal);
        
        if (isMember) 
            System.out.println("Member\t\t: " + kodeMember);
        
        System.out.print(daftarItem);
        System.out.printf("Total\t\t: Rp %,.0f%n", total);
        System.out.printf("Diskon\t\t: Rp %,.0f%n", diskon);
        System.out.printf("Bayar\t\t: Rp %,.0f%n", bayar);
        System.out.println("Metode\t\t: " + metode);
        System.out.println("Terima Kasih :)");
        

        return true;
    }
}
