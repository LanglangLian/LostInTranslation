package translation;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.*;

public class GUI {
    public static LanguageCodeConverter languageCodeConverter = new LanguageCodeConverter();
    public static CountryCodeConverter countryCodeConverter = new CountryCodeConverter();
    public static String selectedLanguage;
    public static String selectedCountry;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            //translator
            Translator translator = new JSONTranslator();

            // -------------------- Country List --------------------
            JPanel countryPanel = new JPanel();
            String[] countries = new String[translator.getCountryCodes().size()];
            int i = 0;
            for (String countryCode : translator.getCountryCodes()) {
                countries[i++] = countryCodeConverter.fromCountryCode(countryCode.toLowerCase());
            }
            JList<String> list = new JList<>(countries);
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); //SINGLE_INTERVAL_SELECTION：允许选中连续的一段
                                                                        //MULTIPLE_INTERVAL_SELECTION：可以任意选多个(默认)
            JScrollPane scrollPane = new JScrollPane(list); //给列表加上一个 滚动条容器
            countryPanel.add(scrollPane);

            list.addListSelectionListener(new ListSelectionListener() {
                public void valueChanged(ListSelectionEvent e) { //当用户改变选择（点了某个国家）时，这个方法会被调用
                    if (!e.getValueIsAdjusting()) {
                        selectedCountry = list.getSelectedValue();
                    }
                }
            });

            // -------------------- Final Translation --------------------
            JPanel translationnPanel = new JPanel();
            JLabel resultLabelText = new JLabel("Translation:");
            JLabel resultLabel = new JLabel(" ");
            translationnPanel.add(resultLabelText);
            translationnPanel.add(resultLabel);

            // -------------------- Language Dropdown --------------------
            JPanel languagePanel = new JPanel();
            languagePanel.add(new JLabel("Language:"));
            JComboBox<String> languageComboBox = new JComboBox<>();
            for (String languageCode : translator.getLanguageCodes()) {
                String language = languageCodeConverter.fromLanguageCode(languageCode);
                languageComboBox.addItem(language);
            }
            languagePanel.add(languageComboBox);
            languageComboBox.addItemListener(new ItemListener() {
                public void itemStateChanged(ItemEvent e) {
                    if (e.getStateChange() == ItemEvent.SELECTED) { //ItemEvent 有两种状态: SELECTED & DESELECTED
                        selectedLanguage = (String) languageComboBox.getSelectedItem();
                        String countryCode = countryCodeConverter.fromCountry(selectedCountry);
                        String languageCode = languageCodeConverter.fromLanguage(selectedLanguage);
                        String result = translator.translate(countryCode, languageCode);
                        if (result == null) {
                            resultLabel.setText("no translation found!");
                        } else {
                            resultLabel.setText(result);
                        }
                    }
                }
            });

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
            mainPanel.add(languagePanel);
            mainPanel.add(translationnPanel);
            mainPanel.add(countryPanel);

            JFrame frame = new JFrame("Country Name Translator change");
            frame.setContentPane(mainPanel);
            frame.setMaximumSize(new java.awt.Dimension(400, 150));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.pack();
            frame.setVisible(true);
        });
    }
}
