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
            System.out.print("Masukkan Nomor Menu: ");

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

        Transaksi transaksi = kodeMember.isEmpty()
                ? new PenjualanReguler()
                : new PenjualanMember(kodeMember);

        return transaksi.prosesTransaksi(conn, input);
    }
}
