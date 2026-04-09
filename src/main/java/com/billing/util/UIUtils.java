package com.billing.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class UIUtils {

    @SuppressWarnings("unchecked")
    public static <T> void makeComboBoxSearchable(ComboBox<T> comboBox) {
        if (comboBox == null) return;
        
        comboBox.setEditable(true);

        // Store initial items
        if (comboBox.getItems() != null) {
            comboBox.getProperties().put("originalItems", FXCollections.observableArrayList(comboBox.getItems()));
        }

        // Listen for new items being set explicitly by the code
        comboBox.itemsProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && comboBox.getProperties().get("filteredList") != newVal) {
                comboBox.getProperties().put("originalItems", FXCollections.observableArrayList(newVal));
            }
        });

        TextField editor = comboBox.getEditor();
        
        editor.textProperty().addListener((obs, oldVal, newVal) -> {
            T selected = comboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String selectedStr = getDisplayString(comboBox, selected);
                if (selectedStr != null && selectedStr.equals(newVal)) {
                    return; // Text changed because an item was selected
                }
            }

            ObservableList<T> originalItems = (ObservableList<T>) comboBox.getProperties().get("originalItems");
            if (originalItems == null) {
                return;
            }

            if (newVal == null || newVal.isEmpty()) {
                ObservableList<T> listToSet = FXCollections.observableArrayList(originalItems);
                comboBox.getProperties().put("filteredList", listToSet);
                comboBox.setItems(listToSet);
                return;
            }

            ObservableList<T> filteredList = FXCollections.observableArrayList();
            for (T item : originalItems) {
                String itemStr = getDisplayString(comboBox, item);
                if (itemStr != null && itemStr.toLowerCase().contains(newVal.toLowerCase())) {
                    filteredList.add(item);
                }
            }

            comboBox.getProperties().put("filteredList", filteredList);
            comboBox.setItems(filteredList);

            if (!filteredList.isEmpty()) {
                comboBox.show();
            } else {
                comboBox.hide();
            }
        });
        
        // Ensure selecting an item behaves nicely
        comboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
             if (newVal != null) {
                 String display = getDisplayString(comboBox, newVal);
                 editor.setText(display);
             }
        });

        // Crucial: Set a StringConverter so .getValue() returns typed Object instead of String
        comboBox.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T object) {
                return getDisplayString(comboBox, object);
            }

            @Override
            public T fromString(String string) {
                if (string == null || string.isEmpty()) return null;
                ObservableList<T> original = (ObservableList<T>) comboBox.getProperties().get("originalItems");
                if (original != null) {
                    for (T item : original) {
                        if (string.equals(getDisplayString(comboBox, item))) {
                            return item;
                        }
                    }
                    // If no match is found, and it's a String type combobox, we can safely return the string.
                    if (!original.isEmpty() && original.get(0) instanceof String) {
                        return (T) string;
                    }
                }
                // Return null if it's an object combo box and the user typed a non-matching string
                return null;
            }
        });
    }
    
    private static <T> String getDisplayString(ComboBox<T> comboBox, T item) {
        if (item == null) return "";
        try {
            // Note: If an explicit button cell / list cell was used, JavaFX toString defaults apply.
            // But we rely on toString or Converter here. 
            // Often, we don't have a converter but do have toString overridden in Customer/Product.
            return item.toString(); 
        } catch (Exception e) {
            return "";
        }
    }
}
