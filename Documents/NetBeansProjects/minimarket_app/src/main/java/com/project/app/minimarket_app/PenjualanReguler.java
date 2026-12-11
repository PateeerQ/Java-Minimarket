package com.project.app.minimarket_app;

/**
 *
 * @author Pateeer
 */
public class PenjualanReguler implements Transaksi {

    @Override
    public String getJudul() {
        return "PENJUALAN REGULER";
    }

    @Override
    public String getStatusMember() {
        return "REGULER";
    }

    @Override
    public double hitungDiskon(double total) {
        return 0; // non-member tidak dapat diskon
    }
}