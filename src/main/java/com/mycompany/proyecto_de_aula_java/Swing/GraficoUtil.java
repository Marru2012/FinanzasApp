package com.mycompany.proyecto_de_aula_java.Swing;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
//

public class GraficoUtil {

    public static List<Double> convertirAListaDouble(List<?> lista) {
        List<Double> res = new ArrayList<>();
        if (lista == null) return res;
        for (Object obj : lista) {
            if (obj == null) { res.add(0.0); continue; }
            if (obj instanceof Number) {
                res.add(((Number) obj).doubleValue());
                continue;
            }
            Double valor = null;
            String[] posiblesGetters = {"getMonto", "getValor", "getCantidad", "monto", "valor", "cantidad"};
            for (String name : posiblesGetters) {
                if (valor != null) break;
                try {
                    java.lang.reflect.Method m = obj.getClass().getMethod(name);
                    Object out = m.invoke(obj);
                    if (out instanceof Number) { valor = ((Number) out).doubleValue(); break; }
                    if (out != null) { valor = Double.parseDouble(out.toString()); break; }
                } catch (NoSuchMethodException e) {
                    try {
                        java.lang.reflect.Field f = obj.getClass().getDeclaredField(name);
                        f.setAccessible(true);
                        Object out = f.get(obj);
                        if (out instanceof Number) { valor = ((Number) out).doubleValue(); break; }
                        if (out != null) { valor = Double.parseDouble(out.toString()); break; }
                    } catch (NoSuchFieldException | IllegalAccessException ex) {
                        // seguir probando
                    } catch (Exception ex2) {
                        // parse error, seguir
                    }
                } catch (Exception e) {
                    // llamada falló, seguir
                }
            }
            if (valor == null) {
                try { valor = Double.parseDouble(obj.toString()); }
                catch (Exception e) { valor = 0.0; }
            }
            res.add(valor);
        }
        return res;
    }

    /**
     * Mostrar grafica (segura frente a capturas de variables).
     */
    public static void mostrarGrafica(List<Double> ingresos, List<Double> gastos, List<String> etiquetas) {
        if (ingresos == null) ingresos = new ArrayList<>();
        if (gastos == null) gastos = new ArrayList<>();

        int n = Math.max(ingresos.size(), gastos.size());
        if (etiquetas == null || etiquetas.size() != n) {
            etiquetas = new ArrayList<>();
            for (int i = 0; i < n; i++) etiquetas.add("Ítem " + (i + 1));
        }

        if (ingresos.isEmpty() && gastos.isEmpty()) {
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(
                    null,
                    "No hay ingresos ni gastos registrados para mostrar.\nRegistra al menos un dato y vuelve a intentarlo.",
                    "Sin datos",
                    JOptionPane.INFORMATION_MESSAGE)
            );
            return;
        }

        // Preparar datos "inmutables" para usar en el EDT
        final List<Double> datosIn = new ArrayList<>(ingresos);
        final List<Double> datosGas = new ArrayList<>(gastos);
        final List<String> labels = new ArrayList<>(etiquetas);

        double ti = 0;
        double tg = 0;
        for (double v : datosIn) ti += v;
        for (double v : datosGas) tg += v;
        final String totalIngresosStr = String.format("%.2f", ti);
        final String totalGastosStr = String.format("%.2f", tg);
        final String saldoStr = String.format("%.2f", (ti - tg));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Ingresos vs Gastos");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(980, 560);
            frame.setLocationRelativeTo(null);

            JPanel chart = new JPanel() {
                private final List<Rectangle> rectsIngresos = new ArrayList<>();
                private final List<Rectangle> rectsGastos = new ArrayList<>();

                {
                    setToolTipText("");
                }

                @Override
                public String getToolTipText(java.awt.event.MouseEvent event) {
                    if (event == null) return null;
                    Point p = event.getPoint();
                    for (int i = 0; i < rectsIngresos.size(); i++) {
                        if (rectsIngresos.get(i).contains(p)) {
                            return "Ingreso: " + String.format("%.2f", datosIn.get(i));
                        }
                    }
                    for (int i = 0; i < rectsGastos.size(); i++) {
                        if (rectsGastos.get(i).contains(p)) {
                            return "Gasto: " + String.format("%.2f", datosGas.get(i));
                        }
                    }
                    return null;
                }

                @Override
                protected void paintComponent(Graphics g0) {
                    super.paintComponent(g0);
                    Graphics2D g = (Graphics2D) g0;
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int w = getWidth();
                    int h = getHeight();
                    int paddingLeft = 80;
                    int padding = 50;
                    int bottomSpace = 80;

                    double max = 0;
                    for (double v : datosIn) if (v > max) max = v;
                    for (double v : datosGas) if (v > max) max = v;
                    if (max == 0) max = 1;

                    int chartX = paddingLeft;
                    int chartY = padding;
                    int chartWidth = w - paddingLeft - padding;
                    int chartHeight = h - padding - bottomSpace;

                    g.setColor(Color.WHITE);
                    g.fillRect(chartX, chartY, chartWidth, chartHeight);

                    // rejilla y etiquetas Y
                    g.setColor(new Color(220, 220, 220));
                    int numLines = 6;
                    g.setFont(g.getFont().deriveFont(12f));
                    for (int i = 0; i <= numLines; i++) {
                        int y = chartY + (int) ((chartHeight) * (1.0 - i / (double) numLines));
                        g.drawLine(chartX, y, chartX + chartWidth, y);
                        double value = max * (i / (double) numLines);
                        String s = String.format("%.0f", value);
                        FontMetrics fm = g.getFontMetrics();
                        int sw = fm.stringWidth(s);
                        g.setColor(Color.BLACK);
                        g.drawString(s, chartX - 10 - sw, y + (fm.getAscent() / 2) - 2);
                        g.setColor(new Color(220, 220, 220));
                    }

                    // ejes
                    g.setColor(Color.BLACK);
                    g.drawRect(chartX, chartY, chartWidth, chartHeight);

                    rectsIngresos.clear();
                    rectsGastos.clear();

                    int items = Math.max(datosIn.size(), datosGas.size());
                    if (items == 0) {
                        g.drawString("No hay datos para mostrar", chartX + 10, chartY + 20);
                        return;
                    }

                    int groupWidth = chartWidth / items;
                    int barWidth = Math.max(10, (int) (groupWidth * 0.30));

                    Font labelFont = g.getFont().deriveFont(13f);
                    g.setFont(labelFont);
                    FontMetrics fmLabel = g.getFontMetrics();

                    for (int i = 0; i < items; i++) {
                        double vIng = i < datosIn.size() ? datosIn.get(i) : 0.0;
                        double vGas = i < datosGas.size() ? datosGas.get(i) : 0.0;

                        int xGroup = chartX + i * groupWidth;
                        int centerOfGroup = xGroup + groupWidth / 2;

                        int barHeightIng = (int) ((vIng / max) * (chartHeight - 10));
                        int yIng = chartY + chartHeight - barHeightIng;

                        int barHeightGas = (int) ((vGas / max) * (chartHeight - 10));
                        int yGas = chartY + chartHeight - barHeightGas;

                        int xi = centerOfGroup - barWidth - 6;
                        Rectangle rIng = new Rectangle(xi, yIng, barWidth, barHeightIng);
                        rectsIngresos.add(rIng);

                        int xg = centerOfGroup + 6;
                        Rectangle rGas = new Rectangle(xg, yGas, barWidth, barHeightGas);
                        rectsGastos.add(rGas);

                        // dibujar barras
                        g.setColor(new Color(34, 139, 34));
                        g.fill(rIng);
                        g.setColor(Color.BLACK);
                        g.draw(rIng);

                        g.setColor(new Color(178, 34, 34));
                        g.fill(rGas);
                        g.setColor(Color.BLACK);
                        g.draw(rGas);

                        // valores encima de barras con fondo para legibilidad
                        g.setFont(g.getFont().deriveFont(12f));
                        String sIng = String.format("%.2f", vIng);
                        int swIng = g.getFontMetrics().stringWidth(sIng);
                        int vx = xi + (barWidth - swIng) / 2;
                        int vy = Math.max(chartY + 12, yIng - 6);
                        g.setColor(new Color(255,255,255,220));
                        g.fillRect(vx - 2, vy - g.getFontMetrics().getAscent(), swIng + 4, g.getFontMetrics().getHeight());
                        g.setColor(Color.BLACK);
                        g.drawString(sIng, vx, vy);

                        String sGas = String.format("%.2f", vGas);
                        int swGas = g.getFontMetrics().stringWidth(sGas);
                        int vxg = xg + (barWidth - swGas) / 2;
                        int vyg = Math.max(chartY + 12, yGas - 6);
                        g.setColor(new Color(255,255,255,220));
                        g.fillRect(vxg - 2, vyg - g.getFontMetrics().getAscent(), swGas + 4, g.getFontMetrics().getHeight());
                        g.setColor(Color.BLACK);
                        g.drawString(sGas, vxg, vyg);

                        // etiqueta X (ajustada si es larga)
                        String lab = labels.get(i);
                        int labelWidth = fmLabel.stringWidth(lab);
                        int lx = centerOfGroup - labelWidth / 2;
                        int ly = chartY + chartHeight + 18;
                        if (labelWidth > groupWidth) {
                            String chopped = lab;
                            while (fmLabel.stringWidth(chopped + "...") > groupWidth - 6 && chopped.length() > 1) {
                                chopped = chopped.substring(0, chopped.length() - 1);
                            }
                            chopped = chopped + "...";
                            g.drawString(chopped, lx, ly);
                        } else {
                            g.drawString(lab, lx, ly);
                        }
                    }

                    // leyenda y totales (usamos las cadenas ya preparadas)
                    g.setFont(g.getFont().deriveFont(13f));
                    int leyendaX = chartX;
                    int leyendaY = chartY + chartHeight + 42;
                    g.setColor(new Color(34, 139, 34));
                    g.fillRect(leyendaX, leyendaY - 12, 12, 12);
                    g.setColor(Color.BLACK);
                    g.drawString("Ingresos  (total): " + totalIngresosStr, leyendaX + 18, leyendaY);
                    g.setColor(new Color(178, 34, 34));
                    g.fillRect(leyendaX + 260, leyendaY - 12, 12, 12);
                    g.setColor(Color.BLACK);
                    g.drawString("Gastos  (total): " + totalGastosStr, leyendaX + 280, leyendaY);

                    g.setColor(Color.BLACK);
                    String diffLabel = "Saldo = Ingresos - Gastos: " + saldoStr;
                    g.drawString(diffLabel, leyendaX + 520, leyendaY);
                }
            };

            ToolTipManager.sharedInstance().registerComponent(chart);

            frame.setLayout(new BorderLayout());
            frame.add(chart, BorderLayout.CENTER);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
            footer.add(new JLabel("Pasa el cursor sobre una barra para ver el valor exacto."));
            frame.add(footer, BorderLayout.SOUTH);

            // Hacer visible y asegurar que quede al frente
            frame.setVisible(true);
            frame.toFront();
            frame.requestFocus();

            frame.setAlwaysOnTop(true);
            new javax.swing.Timer(400, e -> frame.setAlwaysOnTop(false)).start();
        });
    }
}