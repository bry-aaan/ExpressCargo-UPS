package ec.edu.ups.expresscargo.view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ec.edu.ups.expresscargo.util.UITheme;

public class KpiCard extends RoundedPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel lblValue;
    private final JLabel lblHelper;

    public KpiCard(String title, String initialValue, String helperText, Color accentColor) {
        super(new BorderLayout(0, 6), 12, UITheme.CARD_BG, UITheme.BORDER_SOFT);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(210, 112));

        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JPanel colorBar = new JPanel();
        colorBar.setBackground(accentColor);
        colorBar.setPreferredSize(new Dimension(5, 18));

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(UITheme.FONT_SMALL);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        topRow.add(colorBar, BorderLayout.WEST);
        topRow.add(lblTitle, BorderLayout.CENTER);

        lblValue = new JLabel(initialValue);
        lblValue.setFont(UITheme.FONT_KPI_VALUE);
        lblValue.setForeground(UITheme.NAVY_DARK);

        lblHelper = new JLabel(helperText);
        lblHelper.setFont(UITheme.FONT_SMALL);
        lblHelper.setForeground(UITheme.TEXT_SECONDARY);

        add(topRow, BorderLayout.NORTH);
        add(lblValue, BorderLayout.CENTER);
        add(lblHelper, BorderLayout.SOUTH);
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setHelperText(String helper) {
        lblHelper.setText(helper);
    }
}
