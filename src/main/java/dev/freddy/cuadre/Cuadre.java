package dev.freddy.cuadre;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.math.*;
import javax.swing.*;

public class Cuadre {
    record Difference(String id, String status, String sales, String paid) {}

    static Map<String,List<BigDecimal>> read(List<String> lines) {
        Map<String,List<BigDecimal>> rows = new TreeMap<>();
        int lineNumber = 0;
        for (String row : lines) {
            lineNumber++;
            String[] f = row.split(";", -1);
            if (f.length != 2 || !f[0].matches("[a-zA-Z0-9_-]+") || !f[1].matches("[0-9]+([.,][0-9]{1,2})?"))
                throw new IllegalArgumentException("Formato incorrecto en fila " + lineNumber);
            BigDecimal money = new BigDecimal(f[1].replace(',', '.')).setScale(2);
            rows.computeIfAbsent(f[0], k -> new ArrayList<>()).add(money);
        }
        return rows;
    }

    static List<Difference> compare(List<String> sales, List<String> payments) {
        var left = read(sales);
        var right = read(payments);
        var keys = new TreeSet<>(left.keySet());
        keys.addAll(right.keySet());
        var result = new ArrayList<Difference>();
        for (String key : keys) {
            var a = left.getOrDefault(key, List.of());
            var b = right.getOrDefault(key, List.of());
            String issue;
            if (a.size() > 1 || b.size() > 1) issue = "DUPLICADO";
            else if (a.isEmpty()) issue = "SIN_VENTA";
            else if (b.isEmpty()) issue = "SIN_COBRO";
            else if (!a.equals(b)) issue = "DIFERENCIA";
            else continue;
            result.add(new Difference(key, issue, a.toString(), b.toString()));
        }
        return result;
    }

    static void show(List<Difference> issues) {
        var window = new JFrame("Cuadre · " + issues.size() + " referencias por revisar");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        var rows = issues.stream().map(d -> new Object[]{d.id,d.status,d.sales,d.paid}).toArray(Object[][]::new);
        var table = new JTable(rows, new Object[]{"Referencia","Revisión","Ventas","Cobros"});
        table.setDefaultEditor(Object.class, null);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(30);
        window.add(new JScrollPane(table));
        window.setSize(760,400);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 3) throw new IllegalArgumentException("ventas cobros [--gui]");
        var issues = compare(Files.readAllLines(Path.of(args[0])), Files.readAllLines(Path.of(args[1])));
        if (args.length == 3 && args[2].equals("--gui")) SwingUtilities.invokeLater(() -> show(issues));
        else {
            System.out.println("referencia;motivo;ventas;cobros");
            issues.forEach(d -> System.out.printf("%s;%s;%s;%s%n", d.id, d.status, d.sales, d.paid));
        }
    }
}
