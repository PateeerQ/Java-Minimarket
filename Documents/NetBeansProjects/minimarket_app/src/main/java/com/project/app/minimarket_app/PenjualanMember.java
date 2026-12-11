package com.project.app.minimarket_app;

/**
 *
 * @author Pateeer
 */
public class PenjualanMember implements Transaksi {
    private static final double PERSEN_DISKON = 0.10; // diskon member 10% ?? bebas atur rubah disini aja
    private final String kodeMember;

    public PenjualanMember(String kodeMember) {
        this.kodeMember = kodeMember;
    }

    public String getKodeMember() {
        return kodeMember;
    }

    @Override
    public String getJudul() {
        return "PENJUALAN MEMBER";
    }

    @Override
    public String getStatusMember() {
        return "MEMBER";
    }

    @Override
    public double hitungDiskon(double total) {
        return total * PERSEN_DISKON;
    }

    @Override
    public String infoTambahan() {
        return "Member\t\t: " + kodeMember;
    }
}