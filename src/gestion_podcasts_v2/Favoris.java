package gestion_podcasts_v2;

import gestion_podcasts_v2.Model.Model;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class Favoris extends JFrame {

    private JTable table;

    public Favoris() {
        setTitle("Favoris");
        setSize(851, 507);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // class for make the cell no editable
        class NonEditableTableModel extends DefaultTableModel {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        }
        
        // Create table model with column names
        NonEditableTableModel model = new NonEditableTableModel();
        model.addColumn("Image");
        model.addColumn("Title");
        model.addColumn("Description");
        model.addColumn("Delete");

        // Create the table
        table = new JTable(model);

        // Set cell renderer for the image column to display images
        table.getColumnModel().getColumn(0).setCellRenderer(new ImageRenderer());

        // Set the height of the rows
        table.setRowHeight(150); // Adjust the height as needed

        // Center alignment and font style for specific columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // Set font size and style for specific columns
        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 28);
        table.getColumnModel().getColumn(1).setCellRenderer(new CustomRenderer(font));
        table.getColumnModel().getColumn(2).setCellRenderer(new CustomRenderer(font));
        table.getColumnModel().getColumn(3).setCellRenderer(new CustomRenderer(font));

        // Set font size and style for column headers
        JTableHeader header = table.getTableHeader();
        header.setFont(font.deriveFont(Font.BOLD, 28));

        // Custom renderer for the "Delete" column to render the button
        table.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());

        // Set the cell editor for the "Delete" column to your custom button editor
        table.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(new JCheckBox()));

        // Add the table to a scroll pane
        JScrollPane scrollPane = new JScrollPane(table);

        // Add the scroll pane to the frame
        add(scrollPane);

        // Populate the table with data from Model class
        populateTable();

        // Add a button to shift to another page called AddPodcast
        JButton shiftButton = new JButton("Add Podcast");
        shiftButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open the AddPodcast page
                AddPodcast addPodcastPage = new AddPodcast();
                addPodcastPage.setVisible(true);
                // Close the current page
                dispose();
            }
        });
        add(shiftButton, BorderLayout.SOUTH);

        // Add the scroll pane to the frame
add(scrollPane, BorderLayout.CENTER);

// Add a panel to hold the buttons
JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
JButton addButton = new JButton("Add Podcast");
addButton.setBackground(new Color(128, 0, 128)); // Purple color
addButton.setForeground(Color.white);
addButton.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        // Open the AddPodcast page
        AddPodcast addPodcastPage = new AddPodcast();
        addPodcastPage.setVisible(true);
        // Close the current page
        dispose();
    }
});
buttonPanel.add(addButton);

// Create a button for "Main"
JButton mainButton = new JButton("Main");
mainButton.setBackground(new Color(128, 0, 128)); // Purple color
mainButton.setForeground(Color.white);
mainButton.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        // Create an instance of Main class
        Main main = new Main();
        main.setVisible(true);
        // Close the current page
        dispose();
    }
});

// Add the Main button to the button panel
buttonPanel.add(mainButton);

// Add the button panel to the frame's SOUTH position
add(buttonPanel, BorderLayout.SOUTH);

// Center the frame on the screen
setLocationRelativeTo(null);

setVisible(true);

        
        // Center the frame on the screen
        setLocationRelativeTo(null);

        setVisible(true);
    }

    // Method to populate the table with data from Model class

    
    private void populateTable() {
    // Clear existing rows from the table
    DefaultTableModel model = (DefaultTableModel) table.getModel();
    model.setRowCount(0);

    // Fetch data from Model class
    List<Object[]> podcasts = Model.getDataFromJoinUserPodcastFromFavoris(Model.getData("email"));

    System.err.println(podcasts.size());
    
    // Populate the table with fetched data
    for (Object[] podcast : podcasts) {
        
        // Assuming the image data is stored in the first column of each Object[]
        String imagePath = (String) podcast[0];
ImageIcon imageIcon = new ImageIcon(imagePath);
        
        // Resize the image to fit in the table cell (optional)
        Image image = imageIcon.getImage().getScaledInstance(200, 175, Image.SCALE_SMOOTH);
        ImageIcon scaledImageIcon = new ImageIcon(image);

        // Add other columns (title, description, delete button)
        String title = (String) podcast[1];
        String description = (String) podcast[2];
                ImageIcon originalIcon = new ImageIcon("icons\\R.png"); // Replace "path/to/originalIcon.png" with the actual path to your original icon image
        
        // Resize the icon
        Image image2 = originalIcon.getImage();
        Image resizedImage = image2.getScaledInstance(20, 20, Image.SCALE_SMOOTH); // Specify the desired width and height
 ImageIcon resizedIcon = new ImageIcon(resizedImage);
        JButton deleteButton = new JButton("Delete",resizedIcon);
                deleteButton.setBackground(Color.white);



        // Add a row to the table model
        model.addRow(new Object[]{scaledImageIcon, title, description, deleteButton});
    }
}

    
    // Method to load image icon from resources
    private ImageIcon loadImageIcon(String imageName) {
        // Load the image from resources
        ImageIcon icon = new ImageIcon(getClass().getResource(imageName));
        // Check if the image was loaded successfully
        if (icon == null) {
            System.err.println("Resource not found: " + imageName);
        }
        return icon;
    }

    // Custom renderer for setting font style and size
    private class CustomRenderer extends DefaultTableCellRenderer {
        Font font;

         public CustomRenderer(Font font) {
        // Decrease the font size here as needed
        this.font = font.deriveFont(18f); // Adjust the font size as needed
    }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(font);
            return label;
        }
    }

    // Custom renderer for rendering buttons in the table
  
    // Custom cell renderer to display images in the table
    private class ImageRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            // Check if the value is an instance of ImageIcon
            if (value instanceof ImageIcon) {
                // Set the icon as the value of the JLabel
                setIcon((ImageIcon) value);
            } else {
                // If not an ImageIcon, set the icon to null
                setIcon(null);
            }

            // Set other properties if needed
            setHorizontalAlignment(SwingConstants.CENTER);

            return this;
        }
    }

    class ButtonRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof Component) {
                return (Component) value;
            } else {
                // Create a button with "Delete" text
                JButton deleteButton = new JButton("Delete");

                // Add action listener to handle delete action
                deleteButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        // Perform delete operation here
                        DefaultTableModel model = (DefaultTableModel) table.getModel();
                        // Delete row from table
                        model.removeRow(row);
                        // Delete row from database using Model class
                        // Get the ID of the podcast to be deleted
                        int podcastID = (int) model.getValueAt(row, 4); // Assuming ID is stored in the fifth column
                        // Call the delete method from Model class
                        Model.deletePodcast(podcastID);
                    }
                });

                return deleteButton;
            }
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            // Make the button focusable to handle events
            button.setFocusable(true);
            // Add action listener to handle button click
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped(); // Stop editing
                }
            });
            
            
         
        }
        
        
        

        // Override getTableCellEditorComponent to return the button
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            return button;
        }
    }
   
}
