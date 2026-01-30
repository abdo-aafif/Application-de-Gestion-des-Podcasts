package gestion_podcasts_v2;

//for session 
import gestion_podcasts_v2.Model.Model;
import java.util.prefs.Preferences;
//for session

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javazoom.jl.player.Player;

public class Main extends javax.swing.JFrame{

    /**
     * Creates new form TestMain
     */
    static Model  modele = new Model();
    JButton newPodcast = new JButton("My podcasts");
    JButton login = new JButton("Login");
    JButton register = new JButton("register");
    
    JButton gotoFavoris = new JButton("My favorites");
   
    public Main() {
        initComponents();
        setResizable(false);
                
        this.setLocationRelativeTo(null);
        
        ScroolPodcast.setLayout(new BoxLayout(ScroolPodcast, BoxLayout.Y_AXIS));
        ScroolPodcast.setLayout(new GridLayout(0, 1, 0, 10)); // 0 rows, 1 column, vertical gap of 10 pixels
        addPodcasts();
        addButtons();
        
      
 

    }
    
    public void addPodcasts(){
    
        
        List<Object[]> podcasts = Model.getAllPodcasts();
        
        for (Object[] podcast : podcasts){
            String image = (String) podcast[0];
            String title = (String) podcast[1];
            String description = (String) podcast[2];
            String url_podcast = (String) podcast[3];
            
            addPanelPodcast(image,title,description,url_podcast); // Add another PanelPodcast
            
        }
        
    }
    
    
    private void addPanelPodcast(String imagePath, String podcastTitle, String podcastDescription, String audioPath) {
    // Create new panel
    JPanel newPanelPodcast = new JPanel(new BorderLayout());
    newPanelPodcast.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); // Add top padding

    // Create and customize components
    JLabel newPodcastTitle = new JLabel(podcastTitle);
    newPodcastTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    JLabel newPodcastDescription = new JLabel("<html><div style='width: 210px;'>" + podcastDescription + "</div></html>");
    newPodcastDescription.setHorizontalAlignment(SwingConstants.CENTER);
    newPodcastDescription.setVerticalAlignment(SwingConstants.TOP);
    newPodcastDescription.setPreferredSize(new Dimension(300, 100)); // Adjust dimensions as needed
    newPodcastDescription.setOpaque(true); // Set to true if you want a background color
    newPodcastDescription.setBorder(BorderFactory.createLineBorder(Color.BLACK)); // Add border if needed
    newPodcastDescription.setToolTipText(podcastDescription); // Set tooltip to display full text on hover
    newPodcastDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    newPodcastDescription.setForeground(Color.black);
    

    // Set empty border with insets to move the labels to the right
    newPodcastTitle.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 0));
    newPodcastDescription.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 0));

    // Resize the image
    ImageIcon icon = new ImageIcon(imagePath);
    Image image = icon.getImage();
    Image newImage = image.getScaledInstance(310, 210, Image.SCALE_SMOOTH);
    ImageIcon newIcon = new ImageIcon(newImage);
    JLabel newPodcastImage = new JLabel(newIcon);

    // Add audio player
    JButton newPlayPodcast = new JButton("Play Now");
    newPlayPodcast.setBackground(Color.BLACK);
    newPlayPodcast.setForeground(Color.WHITE);
    newPlayPodcast.setFont(new Font("Segoe UI", Font.BOLD, 14));

    // Add action listener to toggle between "Play Now" and "Stop" text
    newPlayPodcast.addActionListener(e -> {
        if (newPlayPodcast.getText().equals("Play Now")) {
            playAudio(audioPath);
            newPlayPodcast.setText("Stop");
        } else {
            stopAudio();
            newPlayPodcast.setText("Play Now");
        }
    });

    // Add "I Like It" button
    JButton newPodcastLike = new JButton("I Like It");
    newPodcastLike.setBackground(new Color(204, 0, 51));
    newPodcastLike.setForeground(Color.WHITE);
    newPodcastLike.setFont(new Font("Segoe UI", Font.BOLD, 14));

    
    
    

// Add action listener to the "I Like It" button
newPodcastLike.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        // Get the podcast title
        String title = podcastTitle;
        // Call the addTofavorsi method with the email and title
        modele.addtofavoris(modele.getData("email"), title);
    }
});


    // Add components to newPanelPodcast
    JPanel panelCenter = new JPanel(new GridLayout(0, 1)); // Center panel for vertical alignment
    panelCenter.add(newPodcastTitle);
    panelCenter.add(newPodcastDescription);

    JPanel panelSouth = new JPanel(new FlowLayout(FlowLayout.LEFT)); // South panel for buttons alignment
    panelSouth.add(newPlayPodcast);
    panelSouth.add(newPodcastLike);

    newPanelPodcast.add(newPodcastImage, BorderLayout.WEST); // Add image to the left side
    newPanelPodcast.add(panelCenter, BorderLayout.CENTER);
    newPanelPodcast.add(panelSouth, BorderLayout.SOUTH);
    
    // Set the preferred height of newPanelPodcast to match the height of the image
    int imageHeight = newIcon.getIconHeight();
    newPanelPodcast.setPreferredSize(new Dimension(newPanelPodcast.getPreferredSize().width, imageHeight)); 

    // Add newPanelPodcast to ScroolPodcast
    ScroolPodcast.add(newPanelPodcast);
    ScroolPodcast.revalidate(); // Refresh the layout
}

   
private volatile boolean isPlaying = false; // Flag to control playback
private Player player; // Declare Player object as a class-level field
private int pausedPosition = 0; // Variable to store the position where playback was paused


private void playAudio(String audioPath) {
    try {
        if (player != null && !isPlaying) {
            // If the player exists and playback was paused, resume from the paused position
            isPlaying = true;
            player.play(pausedPosition);
        } else {
            FileInputStream fis = new FileInputStream(audioPath);
            BufferedInputStream bis = new BufferedInputStream(fis);
            player = new Player(bis); // Initialize the player object

            // Start playback in a new thread
            Thread playerThread = new Thread(() -> {
                try {
                    isPlaying = true; // Set flag to indicate playback has started
                    player.play(); // Start playback

                    // Reset flag when playback completes or is stopped
                    isPlaying = false;
                } catch (Exception e) {
                    System.out.println("Error playing audio: " + e);
                }
            });

            playerThread.start(); // Start the player thread
        }

        // Optional: Wait for a short period to ensure player is initialized
        Thread.sleep(100);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void stopAudio() {
    if (player != null) {
        player.close(); // Close the player to stop playback
        isPlaying = false; // Reset playback flag
        player = null; // Reset the player object
    }
}




    public void addButtons(){
    
      JButton logout = new JButton("Logout");
      
      logout.addActionListener(new ActionListener(){
          @Override
          public void actionPerformed(ActionEvent e){
          
              dispose();
              Model.startSession();
              Model.removeDataFromSession("email");
              Login login = new Login();
              login.setVisible(true);
          }
      });
    
    newPodcast.setPreferredSize(new Dimension(100, 30)); // Set preferred size
    
    login.setPreferredSize(new Dimension(100, 30)); // Set preferred size
    login.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
             dispose();
             Login l = new Login();
             l.setVisible(true);
        }
    });
    

    gotoFavoris.setBackground(Color.black);
    gotoFavoris.setForeground(Color.white);
    gotoFavoris.setFont(new Font("Segoe UI", Font.BOLD, 14));
    
    logout.setBackground(Color.black);
    logout.setForeground(Color.white);
    logout.setFont(new Font("Segoe UI", Font.BOLD, 14));
    
    login.setBackground(Color.black);
    login.setBackground(Color.white);
    login.setFont(new Font("Segoe UI", Font.BOLD, 14));
    
    register.setPreferredSize(new Dimension(100, 30)); // Set preferred size
    register.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
             dispose();
             Register r = new Register();
             r.setVisible(true);
        }
    });
    JButton addPodcastButton = new JButton("Add Podcast");
    addPodcastButton.setBackground(Color.black);
    addPodcastButton.setForeground(Color.white);
    addPodcastButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    addPodcastButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
             dispose();
             AddPodcast addPodcast = new AddPodcast();
             addPodcast.setVisible(true);
        }
    });
   
    modele.startSession();
    if(modele.getData("email") != null){
        LoginPanel.add(newPodcast);
        registerPanel.add(gotoFavoris);
        forLogout.add(logout);
        pnaleToAddPodcast.add(addPodcastButton);
    }else{
        LoginPanel.add(login);
        registerPanel.add(register);
    }
    
      newPodcast.setBackground(Color.black);
      newPodcast.setForeground(Color.white);
      newPodcast.setFont(new Font("Segoe UI", Font.BOLD, 14)); 
     newPodcast.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
             dispose();
             MyPodcasts addPodcast2Frame = new MyPodcasts();
             addPodcast2Frame.setVisible(true);
        }
    });

    
       
        gotoFavoris.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        dispose();
        Favoris f = new Favoris();
        f.setVisible(true);}
    });
    
    }

    
    // Variables declaration - do not modify                     
    // End of variables declaration                   

    // Other methods and variables remain unchanged
    
    
    

    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        SideBar = new javax.swing.JPanel();
        PanelToaddButton = new javax.swing.JPanel();
        LoginPanel = new javax.swing.JPanel();
        registerPanel = new javax.swing.JPanel();
        forLogout = new javax.swing.JPanel();
        pnaleToAddPodcast = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        ScroolPodcast = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        SideBar.setBackground(new java.awt.Color(153, 0, 153));

        PanelToaddButton.setBackground(new java.awt.Color(153, 0, 153));
        PanelToaddButton.setLayout(new java.awt.GridLayout(1, 0));

        LoginPanel.setBackground(new java.awt.Color(153, 0, 153));
        LoginPanel.setLayout(new java.awt.GridLayout(1, 0));

        registerPanel.setBackground(new java.awt.Color(153, 0, 153));
        registerPanel.setLayout(new java.awt.GridLayout(1, 0));

        forLogout.setBackground(new java.awt.Color(153, 0, 153));
        forLogout.setLayout(new java.awt.GridLayout());

        pnaleToAddPodcast.setBackground(new java.awt.Color(153, 0, 153));
        pnaleToAddPodcast.setLayout(new java.awt.GridBagLayout());

        javax.swing.GroupLayout SideBarLayout = new javax.swing.GroupLayout(SideBar);
        SideBar.setLayout(SideBarLayout);
        SideBarLayout.setHorizontalGroup(
            SideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SideBarLayout.createSequentialGroup()
                .addGroup(SideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(SideBarLayout.createSequentialGroup()
                        .addGap(65, 65, 65)
                        .addComponent(forLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(SideBarLayout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addGroup(SideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(registerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 88, Short.MAX_VALUE)
                            .addComponent(LoginPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(PanelToaddButton, javax.swing.GroupLayout.DEFAULT_SIZE, 88, Short.MAX_VALUE)
                            .addComponent(pnaleToAddPodcast, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(57, Short.MAX_VALUE))
        );
        SideBarLayout.setVerticalGroup(
            SideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, SideBarLayout.createSequentialGroup()
                .addGap(87, 87, 87)
                .addComponent(LoginPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(registerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(pnaleToAddPodcast, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 129, Short.MAX_VALUE)
                .addComponent(PanelToaddButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(215, 215, 215)
                .addComponent(forLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ScroolPodcast.setBackground(new java.awt.Color(255, 255, 255));
        ScroolPodcast.setLayout(new java.awt.GridLayout(1, 0));
        jScrollPane1.setViewportView(ScroolPodcast);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(SideBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 724, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(SideBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Main().setVisible(true);
            }
        });
    
    
    
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel LoginPanel;
    private javax.swing.JPanel PanelToaddButton;
    private javax.swing.JPanel ScroolPodcast;
    private javax.swing.JPanel SideBar;
    private javax.swing.JPanel forLogout;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnaleToAddPodcast;
    private javax.swing.JPanel registerPanel;
    // End of variables declaration//GEN-END:variables
}
