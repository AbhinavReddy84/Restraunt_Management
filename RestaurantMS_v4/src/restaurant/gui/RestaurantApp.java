package restaurant.gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import restaurant.model.Customer;
import restaurant.model.FoodCategory;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.UserAccount;
import restaurant.service.AuthService;
import restaurant.service.MenuService;
import restaurant.service.OrderService;
import restaurant.thread.OrderPreparationThread;
import restaurant.util.FileHandler;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class RestaurantApp extends Application {

    private final AuthService    authService  = new AuthService();
    private final MenuService    menuService  = new MenuService();
    private final OrderService   orderService = new OrderService();
    private final List<MenuItem> cart         = new ArrayList<>();
    private final File           qrFile       = new File("qr.png");

    private UserAccount currentUser = null;
    private Stage       primaryStage;
    private TextArea    logArea;

    private static final String BG      = "#0F0D0A";
    private static final String SURFACE = "#1C1812";
    private static final String CARD    = "#252118";
    private static final String CARD2   = "#2E2920";
    private static final String INPUT   = "#322C22";
    private static final String AMBER   = "#F0A030";
    private static final String AMBER2  = "#C87820";
    private static final String GOLD    = "#D4AF37";
    private static final String TEXT    = "#F5ECD8";
    private static final String MUTED   = "#8A7E6E";
    private static final String BORDER  = "#3C342A";
    private static final String VEG     = "#4CAF78";
    private static final String NONVEG  = "#D05040";
    private static final String BLUE    = "#4A8FC0";
    private static final String PURPLE  = "#7E63B5";
    private static final String SUCCESS = "#3A9A58";
    private static final String WARN    = "#C87820";

    private String inputCSS() {
        return "-fx-background-color:" + INPUT + "; -fx-text-fill:" + TEXT + ";"
             + "-fx-prompt-text-fill:" + MUTED + "; -fx-border-color:" + BORDER + ";"
             + "-fx-border-radius:8; -fx-background-radius:8; -fx-padding:10 14; -fx-font-size:13;";
    }
    private String cardCSS() {
        return "-fx-background-color:" + CARD + "; -fx-border-color:" + BORDER + ";"
             + "-fx-border-radius:12; -fx-background-radius:12; -fx-padding:18;";
    }
    private String cardCSS2() {
        return "-fx-background-color:" + CARD2 + "; -fx-border-color:" + BORDER + ";"
             + "-fx-border-radius:12; -fx-background-radius:12; -fx-padding:18;";
    }
    private String monoCSS() {
        return "-fx-control-inner-background:#0C0A08; -fx-text-fill:#B8A880;"
             + "-fx-font-family:'Courier New'; -fx-font-size:12;"
             + "-fx-border-color:" + BORDER + "; -fx-border-radius:8; -fx-background-radius:8;";
    }
    private String btn(String bg, String fg, boolean bold) {
        return "-fx-background-color:" + bg + "; -fx-text-fill:" + fg + ";"
             + (bold ? "-fx-font-weight:bold;" : "")
             + "-fx-font-size:13; -fx-background-radius:8;"
             + "-fx-border-color:transparent; -fx-padding:10 20; -fx-cursor:hand;";
    }
    private String btnAmber()   { return btn(AMBER,   "#0F0D0A", true);  }
    private String btnGhost()   { return btn(INPUT,   TEXT,      false); }
    private String btnDanger()  { return btn(NONVEG,  TEXT,      true);  }
    private String btnSuccess() { return btn(SUCCESS, TEXT,      true);  }
    private String btnBlue()    { return btn(BLUE,    TEXT,      true);  }
    private String btnPurple()  { return btn(PURPLE,  TEXT,      true);  }

    private Label heading(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        l.setStyle("-fx-text-fill:" + AMBER + ";");
        return l;
    }
    private Label sub(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Georgia", FontPosture.ITALIC, 12));
        l.setStyle("-fx-text-fill:" + MUTED + ";");
        return l;
    }
    private Label sLbl(String t) {
        Label l = new Label(t.toUpperCase());
        l.setStyle("-fx-text-fill:" + AMBER2 + "; -fx-font-size:9; -fx-font-weight:bold; -fx-letter-spacing:1;");
        return l;
    }
    private Label fLbl(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11;");
        return l;
    }
    private Separator div() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:" + BORDER + "; -fx-opacity:0.6;");
        return s;
    }
    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(inputCSS());
        return tf;
    }
    private ColumnConstraints pct(double p) {
        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(p); return cc;
    }
    private void log(String msg) {
        Platform.runLater(() -> {
            if (logArea != null) logArea.appendText("▸ " + msg + "\n");
        });
    }
    private Label badge(String t, String bg, String fg) {
        Label l = new Label(t);
        l.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:" + fg + ";"
                 + "-fx-font-size:9; -fx-font-weight:bold;"
                 + "-fx-background-radius:4; -fx-padding:2 7;");
        return l;
    }
    private Label vegDot(boolean veg) {
        Label l = new Label("●");
        l.setStyle("-fx-text-fill:" + (veg ? VEG : NONVEG) + "; -fx-font-size:11;");
        l.setMinWidth(16);
        return l;
    }
    private ToggleButton filterTab(String text, ToggleGroup tg, boolean sel) {
        ToggleButton tb = new ToggleButton(text);
        tb.setToggleGroup(tg); tb.setSelected(sel);
        String on  = "-fx-background-color:" + AMBER + "; -fx-text-fill:#0F0D0A;"
                   + "-fx-font-weight:bold; -fx-font-size:11;"
                   + "-fx-background-radius:8; -fx-padding:7 16; -fx-cursor:hand;";
        String off = "-fx-background-color:" + INPUT + "; -fx-text-fill:" + MUTED + ";"
                   + "-fx-font-size:11; -fx-background-radius:8; -fx-padding:7 16;"
                   + "-fx-border-color:" + BORDER + "; -fx-cursor:hand;";
        tb.setStyle(sel ? on : off);
        tb.selectedProperty().addListener((o, a, n) -> tb.setStyle(n ? on : off));
        return tb;
    }
    private ToggleButton typeTab(String text, ToggleGroup tg, boolean sel, boolean isVeg) {
        ToggleButton tb = new ToggleButton(text);
        tb.setToggleGroup(tg); tb.setSelected(sel);
        String ac  = (isVeg ? VEG : NONVEG);
        String on  = "-fx-background-color:" + ac + "; -fx-text-fill:#FFF;"
                   + "-fx-font-weight:bold; -fx-font-size:11;"
                   + "-fx-background-radius:8; -fx-padding:7 12; -fx-cursor:hand;";
        String off = "-fx-background-color:" + INPUT + "; -fx-text-fill:" + MUTED + ";"
                   + "-fx-font-size:11; -fx-background-radius:8; -fx-padding:7 12;"
                   + "-fx-border-color:" + BORDER + "; -fx-cursor:hand;";
        tb.setStyle(sel ? on : off);
        tb.selectedProperty().addListener((o, a, n) -> tb.setStyle(n ? on : off));
        return tb;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Saveur — Restaurant Management");
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(68);
        logArea.setStyle("-fx-control-inner-background:#080604; -fx-text-fill:#5A7040;"
                + "-fx-font-family:'Courier New'; -fx-font-size:11;"
                + "-fx-border-color:" + BORDER + "; -fx-border-width:1 0 0 0;");
        logArea.appendText("System ready — " + menuService.getAllItems().size() + " items loaded.\n");
        goHome();
        stage.show();
    }

    private void goHome() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setCenter(buildHomePage());
        root.setBottom(logArea);
        if (primaryStage.getScene() == null)
            primaryStage.setScene(new Scene(root, 1200, 760));
        else
            primaryStage.getScene().setRoot(root);
    }

    private void navigateTo(Node page) {
        // Wrap page with background image
        Node displayPage = applyPageBackground(page);
        
        ScrollPane sp = new ScrollPane(displayPage);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setStyle("-fx-background-color:transparent; -fx-background:transparent;");
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setTop(buildTopBar());
        root.setCenter(sp);
        root.setBottom(logArea);
        primaryStage.getScene().setRoot(root);
    }

    private StackPane applyPageBackground(Node page) {
        StackPane stack = new StackPane(page);
        
        try {
            File bgFile = new File("images/bg_2.jpeg");
            if (!bgFile.exists()) bgFile = new File("bg_2.jpeg");
            
            if (bgFile.exists()) {
                Image bgImage = new Image(new FileInputStream(bgFile));
                ImageView bgImageView = new ImageView(bgImage);
                bgImageView.fitWidthProperty().bind(stack.widthProperty());
                bgImageView.fitHeightProperty().bind(stack.heightProperty());
                bgImageView.setPreserveRatio(false);
                bgImageView.setOpacity(0.5); // Increased opacity for better visibility
                stack.getChildren().add(0, bgImageView); // Add as first child (background layer)
            }
        } catch (Exception e) {
            System.out.println("Background image bg_2.jpeg not found: " + e.getMessage());
        }
        
        return stack;
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 24, 12, 24));
        bar.setStyle("-fx-background-color:#0A0806; -fx-border-color:" + BORDER + ";"
                   + "-fx-border-width:0 0 1 0;");

        Label logo = new Label("⚜  Saveur");
        logo.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        logo.setStyle("-fx-text-fill:" + GOLD + "; -fx-cursor:hand;");
        logo.setOnMouseClicked(e -> goHome());

        Region spc = new Region(); HBox.setHgrow(spc, Priority.ALWAYS);

        Button homeBtn = new Button("⌂  Home");
        homeBtn.setStyle(btnGhost() + "-fx-font-size:12; -fx-padding:7 14;");
        homeBtn.setOnAction(e -> goHome());

        Label userLbl = new Label("👤  " + currentUser.getDisplayName()
                + "  (" + currentUser.getRole() + ")");
        userLbl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:12;");

        Button logoutBtn = new Button("Log Out");
        logoutBtn.setStyle(btnDanger() + "-fx-font-size:11; -fx-padding:7 14;");
        logoutBtn.setOnAction(e -> { currentUser = null; log("Logged out."); goHome(); });

        bar.getChildren().addAll(logo, spc, homeBtn, userLbl, logoutBtn);
        return bar;
    }

    private StackPane buildHomePage() {
        StackPane stack = new StackPane();
        stack.setStyle("-fx-background-color:" + BG + ";");

        // Load background image
        try {
            File bgFile = new File("images/bg.jpeg");
            if (!bgFile.exists()) bgFile = new File("bg.jpeg");
            
            if (bgFile.exists()) {
                Image bgImage = new Image(new FileInputStream(bgFile));
                ImageView bgImageView = new ImageView(bgImage);
                bgImageView.fitWidthProperty().bind(stack.widthProperty());
                bgImageView.fitHeightProperty().bind(stack.heightProperty());
                bgImageView.setPreserveRatio(false);
                bgImageView.setOpacity(0.3); // Semi-transparent to keep content readable
                stack.getChildren().add(bgImageView);
            }
        } catch (Exception e) {
            System.out.println("Background image not found: " + e.getMessage());
        }

        VBox content = new VBox(36);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(70, 100, 40, 100));
        content.setMaxWidth(900);

        VBox logoBlock = new VBox(10);
        logoBlock.setAlignment(Pos.CENTER);
        Label icon = new Label("⚜");
        icon.setStyle("-fx-font-size:56; -fx-text-fill:" + GOLD + ";");
        Label name = new Label("Saveur");
        name.setFont(Font.font("Georgia", FontWeight.BOLD, 54));
        name.setStyle("-fx-text-fill:" + TEXT + ";");
        Label tagline = new Label("Restaurant Management Suite");
        tagline.setFont(Font.font("Georgia", FontPosture.ITALIC, 17));
        tagline.setStyle("-fx-text-fill:" + MUTED + ";");
        logoBlock.getChildren().addAll(icon, name, tagline);

        if (currentUser == null) {
            Label note = new Label("Please log in or create an account to continue");
            note.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:14;");

            Button loginBtn = new Button("🔐   Log In");
            loginBtn.setStyle(btnAmber() + "-fx-font-size:15; -fx-padding:13 44;");
            loginBtn.setOnAction(e -> showLoginDialog());

            Button signupBtn = new Button("✏   Create Account");
            signupBtn.setStyle(btnGhost() + "-fx-font-size:14; -fx-padding:12 36;");
            signupBtn.setOnAction(e -> showSignupDialog());

            HBox authRow = new HBox(14, loginBtn, signupBtn);
            authRow.setAlignment(Pos.CENTER);

            content.getChildren().addAll(logoBlock, note, authRow);
        } else {
            Label welcome = new Label("Welcome,  " + currentUser.getDisplayName() + " 👋");
            welcome.setFont(Font.font("Georgia", FontPosture.ITALIC, 16));
            welcome.setStyle("-fx-text-fill:" + MUTED + ";");

            TilePane tiles = new TilePane(20, 20);
            tiles.setAlignment(Pos.CENTER);
            tiles.setPrefColumns(4);
            tiles.getChildren().addAll(
                homeCard("📋", "Menu",           "Browse & manage\nfood items",     () -> navigateTo(buildMenuPage())),
                homeCard("🛒", "Place Order",    "Build & submit\ncustomer orders",  () -> navigateTo(buildOrderPage())),
                homeCard("💳", "Payments",       "Process pending\nbill payments",   () -> navigateTo(buildPaymentsPage())),
                homeCard("📂", "History",        "View all orders\n& receipts",      () -> navigateTo(buildHistoryPage())),
                homeCard("🧵", "Live Orders",    "Simulate multi-user\nthread sync", () -> navigateTo(buildThreadDemoPage())),
                homeCard("📊", "Stock Manager",  "Update item\navailability",        () -> navigateTo(buildStockPage()))
            );
            content.getChildren().addAll(logoBlock, welcome, tiles);
        }

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Label footer = new Label("B.Tech OSDL Lab Project");
        footer.setStyle("-fx-text-fill:" + BORDER + "; -fx-font-size:10;");
        content.getChildren().addAll(spacer, footer);

        stack.getChildren().add(content);
        StackPane.setAlignment(content, Pos.TOP_CENTER);
        return stack;
    }

    private VBox homeCard(String icon, String title, String desc, Runnable action) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(175, 160);
        card.setPadding(new Insets(22, 16, 22, 16));
        String base  = "-fx-background-color:" + CARD + "; -fx-border-color:" + BORDER + ";"
                     + "-fx-border-radius:14; -fx-background-radius:14; -fx-cursor:hand;";
        String hover = "-fx-background-color:" + CARD2 + "; -fx-border-color:" + GOLD + ";"
                     + "-fx-border-radius:14; -fx-background-radius:14; -fx-cursor:hand;";
        card.setStyle(base);
        card.setOnMouseEntered(e -> card.setStyle(hover));
        card.setOnMouseExited( e -> card.setStyle(base));
        card.setOnMouseClicked(e -> action.run());
        Label ic = new Label(icon); ic.setStyle("-fx-font-size:30;");
        Label tl = new Label(title);
        tl.setFont(Font.font("Georgia", FontWeight.BOLD, 13));
        tl.setStyle("-fx-text-fill:" + TEXT + ";");
        Label dl = new Label(desc);
        dl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:10; -fx-text-alignment:center;");
        dl.setWrapText(true); dl.setAlignment(Pos.CENTER);
        card.getChildren().addAll(ic, tl, dl);
        return card;
    }

    private void showLoginDialog() {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Log In");

        VBox root = new VBox(16);
        root.setPadding(new Insets(34, 38, 30, 38));
        root.setStyle("-fx-background-color:" + SURFACE + ";");
        root.setPrefWidth(400);

        Label title = new Label("⚜  Staff Login");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill:" + GOLD + ";");

        Label subtitle = new Label("Enter your credentials");
        subtitle.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:12;");

        TextField userField = field("Username");
        userField.setMaxWidth(Double.MAX_VALUE);
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setStyle(inputCSS());
        passField.setMaxWidth(Double.MAX_VALUE);

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");
        errorLbl.setWrapText(true);

        Button loginBtn  = new Button("Log In");
        loginBtn.setStyle(btnAmber() + "-fx-min-width:110;");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(btnGhost());

        Label switchLbl = new Label("Don't have an account?");
        switchLbl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11;");
        Button switchBtn = new Button("Create Account");
        switchBtn.setStyle("-fx-background-color:transparent; -fx-text-fill:" + AMBER + ";"
                + "-fx-font-size:11; -fx-cursor:hand; -fx-padding:0;");
        switchBtn.setOnAction(e -> { d.close(); showSignupDialog(); });
        HBox switchRow = new HBox(6, switchLbl, switchBtn);
        switchRow.setAlignment(Pos.CENTER_LEFT);

        Runnable doLogin = () -> {
            try {
                UserAccount acc = authService.login(
                        userField.getText().trim(), passField.getText());
                currentUser = acc;
                d.close();
                log("Logged in as: " + acc.getUsername());
                goHome();
            } catch (IllegalArgumentException ex) {
                errorLbl.setText("⚠  " + ex.getMessage());
                passField.clear();
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passField.setOnAction(e -> doLogin.run());
        cancelBtn.setOnAction(e -> d.close());

        HBox btnRow = new HBox(10, loginBtn, cancelBtn);

        root.getChildren().addAll(title, subtitle, div(),
                fLbl("Username"), userField,
                fLbl("Password"), passField,
                errorLbl, btnRow, div(), switchRow);

        d.setScene(new Scene(root));
        d.showAndWait();
    }

    private void showSignupDialog() {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Create Account");

        VBox root = new VBox(14);
        root.setPadding(new Insets(34, 38, 30, 38));
        root.setStyle("-fx-background-color:" + SURFACE + ";");
        root.setPrefWidth(420);

        Label title = new Label("✏  Create Account");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill:" + GOLD + ";");

        TextField displayField  = field("Full name  (e.g. Rahul Sharma)");
        displayField.setMaxWidth(Double.MAX_VALUE);
        TextField userField     = field("Username  (no spaces)");
        userField.setMaxWidth(Double.MAX_VALUE);
        PasswordField pass1     = new PasswordField();
        pass1.setPromptText("Password  (min 6 chars)");
        pass1.setStyle(inputCSS()); pass1.setMaxWidth(Double.MAX_VALUE);
        PasswordField pass2     = new PasswordField();
        pass2.setPromptText("Confirm password");
        pass2.setStyle(inputCSS()); pass2.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Staff", "Manager", "Admin");
        roleBox.setValue("Staff");
        roleBox.setStyle(inputCSS()); roleBox.setMaxWidth(Double.MAX_VALUE);

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");
        errorLbl.setWrapText(true);
        Label successLbl = new Label("");
        successLbl.setStyle("-fx-text-fill:" + VEG + "; -fx-font-size:12;");

        Button signupBtn = new Button("Create Account");
        signupBtn.setStyle(btnAmber() + "-fx-min-width:160;");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(btnGhost());

        Label switchLbl = new Label("Already have an account?");
        switchLbl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11;");
        Button switchBtn = new Button("Log In");
        switchBtn.setStyle("-fx-background-color:transparent; -fx-text-fill:" + AMBER + ";"
                + "-fx-font-size:11; -fx-cursor:hand; -fx-padding:0;");
        switchBtn.setOnAction(e -> { d.close(); showLoginDialog(); });
        HBox switchRow = new HBox(6, switchLbl, switchBtn);
        switchRow.setAlignment(Pos.CENTER_LEFT);

        signupBtn.setOnAction(e -> {
            errorLbl.setText("");
            successLbl.setText("");
            try {
                String display = displayField.getText().trim();
                String user    = userField.getText().trim();
                String p1      = pass1.getText();
                String p2      = pass2.getText();
                String role    = roleBox.getValue();

                if (display.isEmpty())  throw new IllegalArgumentException("Full name is required.");
                if (user.contains(" ")) throw new IllegalArgumentException("Username cannot contain spaces.");
                if (!p1.equals(p2))     throw new IllegalArgumentException("Passwords do not match.");

                authService.register(user, p1, role, display);
                successLbl.setText("✔  Account created! You can now log in.");
                userField.clear(); pass1.clear(); pass2.clear(); displayField.clear();
                log("New account registered: " + user);
            } catch (IllegalArgumentException ex) {
                errorLbl.setText("⚠  " + ex.getMessage());
            }
        });
        cancelBtn.setOnAction(e -> d.close());

        HBox btnRow = new HBox(10, signupBtn, cancelBtn);

        root.getChildren().addAll(title, div(),
                fLbl("Full Name"),       displayField,
                fLbl("Username"),        userField,
                fLbl("Password"),        pass1,
                fLbl("Confirm Password"),pass2,
                fLbl("Role"),            roleBox,
                errorLbl, successLbl, btnRow, div(), switchRow);

        d.setScene(new Scene(root));
        d.showAndWait();
    }

    private VBox buildMenuPage() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 32, 28, 32));

        VBox hdr = new VBox(4, heading("Menu Management"), sub("Add items · Browse by type · Manage availability"));

        ToggleGroup tg = new ToggleGroup();
        ToggleButton allT    = filterTab("All",        tg, true);
        ToggleButton vegT    = filterTab("🟢 Veg",     tg, false);
        ToggleButton nonVegT = filterTab("🔴 Non-Veg", tg, false);
        HBox fRow = new HBox(6, allT, vegT, nonVegT);

        VBox addCard = new VBox(14);
        addCard.setStyle(cardCSS());

        TextField iName  = field("Item name");
        TextField iPrice = field("Price ₹");
        TextField iStock = field("Initial stock  (e.g. 20)");
        TextField iImg   = field("Image filename  (e.g. biryani.png)");
        iName.setMaxWidth(Double.MAX_VALUE);
        iPrice.setMaxWidth(Double.MAX_VALUE);
        iStock.setMaxWidth(Double.MAX_VALUE);
        iImg.setMaxWidth(Double.MAX_VALUE);

        ComboBox<FoodCategory> catBox = new ComboBox<>();
        catBox.getItems().addAll(FoodCategory.values());
        catBox.setValue(FoodCategory.VEG_MAIN);
        catBox.setStyle(inputCSS()); catBox.setMaxWidth(Double.MAX_VALUE);

        ToggleGroup vegTg = new ToggleGroup();
        ToggleButton vBtn  = typeTab("🟢 Veg",     vegTg, true,  true);
        ToggleButton nvBtn = typeTab("🔴 Non-Veg", vegTg, false, false);
        HBox vRow = new HBox(8, vBtn, nvBtn);
        catBox.setOnAction(e -> {
            FoodCategory s = catBox.getValue();
            if (s != null) { vBtn.setSelected(s.isVegCategory()); nvBtn.setSelected(!s.isVegCategory()); }
        });

        Label addErrLbl = new Label("");
        addErrLbl.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");

        GridPane fields = new GridPane();
        fields.setHgap(14); fields.setVgap(10);
        fields.getColumnConstraints().addAll(pct(28), pct(15), pct(20), pct(20), pct(17));
        fields.add(fLbl("Name"),     0, 0); fields.add(iName,  0, 1);
        fields.add(fLbl("Price ₹"),  1, 0); fields.add(iPrice, 1, 1);
        fields.add(fLbl("Category"), 2, 0); fields.add(catBox,  2, 1);
        fields.add(fLbl("Stock"),    3, 0); fields.add(iStock, 3, 1);
        fields.add(fLbl("Type"),     4, 0); fields.add(vRow,   4, 1);
        fields.add(fLbl("Image file (place in project root)"), 0, 2);
        fields.add(iImg, 1, 2); GridPane.setColumnSpan(iImg, 4);

        Button addBtn = new Button("+ Add to Menu");
        addBtn.setStyle(btnAmber());

        FlowPane menuGrid = new FlowPane(14, 14);
        menuGrid.setPadding(new Insets(4));

        Runnable renderMenu = () -> {
            ToggleButton sel = (ToggleButton) tg.getSelectedToggle();
            List<MenuItem> items =
                    sel == vegT    ? menuService.getVegItems()    :
                    sel == nonVegT ? menuService.getNonVegItems() :
                                     menuService.getAllItems();
            menuGrid.getChildren().clear();
            for (MenuItem m : items)
                menuGrid.getChildren().add(buildMenuItemCard(m));
        };

        allT.setOnAction(e    -> renderMenu.run());
        vegT.setOnAction(e    -> renderMenu.run());
        nonVegT.setOnAction(e -> renderMenu.run());
        renderMenu.run();

        addBtn.setOnAction(e -> {
            addErrLbl.setText("");
            try {
                String nm = iName.getText().trim();
                String ps = iPrice.getText().trim();
                String sk = iStock.getText().trim();
                String ig = iImg.getText().trim();

                if (nm.isEmpty()) throw new IllegalArgumentException("Item name is required.");
                if (ps.isEmpty()) throw new IllegalArgumentException("Price is required.");

                double price;
                try { price = Double.parseDouble(ps); }
                catch (NumberFormatException ex) { throw new IllegalArgumentException("Price must be a valid number."); }
                if (price <= 0) throw new IllegalArgumentException("Price must be greater than 0.");

                int stock = 20;
                if (!sk.isEmpty()) {
                    try { stock = Integer.parseInt(sk); }
                    catch (NumberFormatException ex) { throw new IllegalArgumentException("Stock must be a whole number."); }
                    if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
                }

                boolean isVeg = (vegTg.getSelectedToggle() == vBtn);
                menuService.addItem(nm, price, catBox.getValue(), isVeg, stock, ig.isEmpty() ? null : ig);
                renderMenu.run();
                iName.clear(); iPrice.clear(); iStock.clear(); iImg.clear();
                log("Added: " + nm + " — ₹" + price);
            } catch (IllegalArgumentException ex) {
                addErrLbl.setText("⚠  " + ex.getMessage());
            }
        });

        addCard.getChildren().addAll(sLbl("Add New Item"), div(), fields, addErrLbl, new HBox(10, addBtn));

        VBox listCard = new VBox(14);
        listCard.setStyle(cardCSS2());
        ScrollPane menuScroll = new ScrollPane(menuGrid);
        menuScroll.setFitToWidth(true);
        menuScroll.setPrefHeight(420);
        menuScroll.setStyle("-fx-background-color:transparent; -fx-background:" + BG + ";");
        listCard.getChildren().addAll(
            new HBox(10, sLbl("Browse Menu"), new Region(), fRow),
            div(), menuScroll);

        page.getChildren().addAll(hdr, addCard, listCard);
        return page;
    }

    private VBox buildMenuItemCard(MenuItem m) {
        VBox card = new VBox(0);
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color:" + CARD + "; -fx-border-color:" + BORDER + ";"
                    + "-fx-border-radius:10; -fx-background-radius:10;");

        StackPane imgHolder = new StackPane();
        imgHolder.setPrefHeight(110);
        imgHolder.setStyle("-fx-background-color:#141210; -fx-background-radius:10 10 0 0;");

        // Try to load image using item name pattern: <itemname>.png or .jpeg
        String baseImageName = m.getName().toLowerCase().replaceAll("\\s+", "_");
        
        // Try multiple possible locations and extensions
        File imgFile = null;
        String[] extensions = {".png", ".jpeg", ".jpg"};
        String[] dirs = {"images", "src/images", "target/classes/images", ""};
        
        for (String dir : dirs) {
            for (String ext : extensions) {
                String path = (dir.isEmpty() ? baseImageName : dir + "/" + baseImageName) + ext;
                File f = new File(path);
                if (f.exists()) {
                    imgFile = f;
                    break;
                }
            }
            if (imgFile != null) break;
        }
        
        System.out.println("Loading image for: " + m.getName() + " -> " + baseImageName);
        System.out.println("  Checking locations: images/, src/images/, target/classes/images/, ./");
        System.out.println("  Extensions: .png, .jpeg, .jpg");
        
        if (imgFile != null && imgFile.exists()) {
            try {
                Image img = new Image(new FileInputStream(imgFile), 200, 110, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(200); iv.setFitHeight(110); iv.setPreserveRatio(false);

                Rectangle clip = new Rectangle(200, 110);
                clip.setArcWidth(20); clip.setArcHeight(20);
                iv.setClip(clip);
                imgHolder.getChildren().add(iv);
                System.out.println("  ✓ Image loaded: " + imgFile.getAbsolutePath());
            } catch (Exception e) { 
                System.out.println("  ✗ Error loading image: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("  ✗ Image file not found in any location");
        }
        if (imgHolder.getChildren().isEmpty()) {
            Label ph = new Label(m.isVeg() ? "🥗" : "🍗");
            ph.setStyle("-fx-font-size:36;");
            imgHolder.getChildren().add(ph);
        }

        String stockColor = m.getStock() > 5 ? VEG : m.getStock() > 0 ? WARN : NONVEG;
        String stockText  = m.isAvailable() ? m.getStock() + " left" : "OUT";
        Label stockBadge  = badge(stockText, "#1A1612", stockColor);
        stockBadge.setStyle(stockBadge.getStyle() + "-fx-font-size:10;");
        StackPane.setAlignment(stockBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(stockBadge, new Insets(6));
        imgHolder.getChildren().add(stockBadge);

        Label vegIndicator = new Label(m.isVeg() ? "🟢" : "🔴");
        vegIndicator.setStyle("-fx-font-size:10;");
        StackPane.setAlignment(vegIndicator, Pos.TOP_LEFT);
        StackPane.setMargin(vegIndicator, new Insets(6));
        imgHolder.getChildren().add(vegIndicator);

        VBox info = new VBox(4);
        info.setPadding(new Insets(10, 12, 10, 12));

        Label nameLbl = new Label(m.getName());
        nameLbl.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:13; -fx-font-weight:bold;");
        nameLbl.setWrapText(true);

        Label catLbl = new Label(m.getCategory().getDisplayName());
        catLbl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:10;");

        Label priceLbl = new Label("₹" + String.format("%.2f", m.getPrice()));
        priceLbl.setStyle("-fx-text-fill:" + AMBER + "; -fx-font-size:15; -fx-font-weight:bold;");

        info.getChildren().addAll(nameLbl, catLbl, priceLbl);
        card.getChildren().addAll(imgHolder, info);
        return card;
    }

    private VBox buildOrderPage() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 32, 28, 32));

        VBox hdr = new VBox(4, heading("Place Order"),
                sub("Browse menu · Add to cart · Submit order"));

        VBox custCard = new VBox(14);
        custCard.setStyle(cardCSS());
        TextField custName  = field("Customer name");
        TextField custPhone = field("Phone number");
        TextField custTable = field("Table / Takeaway");
        custName.setMaxWidth(Double.MAX_VALUE);
        custPhone.setMaxWidth(Double.MAX_VALUE);
        custTable.setMaxWidth(Double.MAX_VALUE);
        Label custErr = new Label("");
        custErr.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");
        GridPane cg = new GridPane();
        cg.setHgap(14); cg.setVgap(10);
        cg.getColumnConstraints().addAll(pct(36), pct(30), pct(34));
        cg.add(fLbl("Name"),  0, 0); cg.add(custName,  0, 1);
        cg.add(fLbl("Phone"), 1, 0); cg.add(custPhone, 1, 1);
        cg.add(fLbl("Table"), 2, 0); cg.add(custTable, 2, 1);
        custCard.getChildren().addAll(sLbl("Customer Details"), div(), cg, custErr);

        ToggleGroup filterTg = new ToggleGroup();
        ToggleButton allT    = filterTab("All",        filterTg, true);
        ToggleButton vegT    = filterTab("🟢 Veg",     filterTg, false);
        ToggleButton nonVegT = filterTab("🔴 Non-Veg", filterTg, false);
        HBox fRow = new HBox(6, allT, vegT, nonVegT);

        FlowPane itemPane = new FlowPane(12, 12);
        itemPane.setPadding(new Insets(6));

        VBox cartBox = new VBox(6);
        cartBox.setPadding(new Insets(10));
        cartBox.setStyle("-fx-background-color:#0C0A08; -fx-border-color:" + BORDER + ";"
                       + "-fx-border-radius:8; -fx-background-radius:8; -fx-min-height:260;");
        ScrollPane cartScroll = new ScrollPane(cartBox);
        cartScroll.setFitToWidth(true);
        cartScroll.setPrefHeight(260);
        cartScroll.setStyle("-fx-background-color:transparent; -fx-background:" + BG + ";");

        Label totalLbl = new Label("Total:  ₹0.00");
        totalLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        totalLbl.setStyle("-fx-text-fill:" + AMBER + ";");

        Label orderErr = new Label("");
        orderErr.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");

        Button placeBtn = new Button("✔  Place Order");
        placeBtn.setStyle(btnAmber() + "-fx-font-size:14;");
        placeBtn.setMinWidth(130);
        Button payBtn = new Button("💳  Pay Now");
        payBtn.setStyle(btnBlue() + "-fx-font-size:14;");
        payBtn.setMinWidth(120);
        HBox placeRow = new HBox(12, placeBtn, payBtn);

        Runnable renderItems = () -> {
            ToggleButton sel = (ToggleButton) filterTg.getSelectedToggle();
            List<MenuItem> items =
                    sel == vegT    ? menuService.getVegItems()    :
                    sel == nonVegT ? menuService.getNonVegItems() :
                                     menuService.getAllItems();
            itemPane.getChildren().clear();
            for (MenuItem m : items) {
                VBox card = buildMenuItemCard(m);
                card.setPrefWidth(180);
                if (!m.isAvailable()) {
                    card.setOpacity(0.45);
                } else {
                    Button addBtn = new Button("+ Add");
                    addBtn.setStyle(btnAmber() + "-fx-font-size:11; -fx-padding:6 14;");
                    addBtn.setMaxWidth(Double.MAX_VALUE);
                    final MenuItem fm = m;
                    addBtn.setOnAction(ev -> {
                        if (!fm.isAvailable()) { log("Sorry, " + fm.getName() + " is out of stock."); return; }
                        cart.add(fm);
                        refreshCart(cartBox, totalLbl);
                        log("Added: " + fm.getName());
                    });
                    VBox bottom = new VBox(8);
                    bottom.setPadding(new Insets(0, 12, 10, 12));
                    bottom.getChildren().add(addBtn);
                    card.getChildren().add(bottom);
                }
                itemPane.getChildren().add(card);
            }
        };

        allT.setOnAction(e    -> renderItems.run());
        vegT.setOnAction(e    -> renderItems.run());
        nonVegT.setOnAction(e -> renderItems.run());
        renderItems.run();

        ScrollPane menuScroll = new ScrollPane(itemPane);
        menuScroll.setFitToWidth(true);
        menuScroll.setPrefHeight(380);
        menuScroll.setStyle("-fx-background-color:transparent; -fx-background:" + BG + ";");

        VBox menuPanel = new VBox(12);
        menuPanel.setStyle(cardCSS2());
        menuPanel.getChildren().addAll(
            new HBox(10, sLbl("Menu"), new Region(), fRow), div(), menuScroll);
        HBox.setHgrow(menuPanel, Priority.ALWAYS);

        VBox orderPanel = new VBox(12);
        orderPanel.setStyle(cardCSS());
        orderPanel.setPrefWidth(340);
        orderPanel.setMinWidth(330);
        orderPanel.getChildren().addAll(sLbl("Order Summary"), div(), cartScroll, totalLbl, orderErr, placeRow);

        HBox split = new HBox(16, menuPanel, orderPanel);
        split.setMaxWidth(Double.MAX_VALUE);

        placeBtn.setOnAction(e -> {
            orderErr.setText(""); custErr.setText("");
            try {
                String cn = custName.getText().trim();
                String cp = custPhone.getText().trim();
                String ct = custTable.getText().trim();

                if (cn.isEmpty()) throw new IllegalArgumentException("Customer name is required.");
                if (!cn.matches("[a-zA-Z .'-]+")) throw new IllegalArgumentException("Name must contain only letters.");
                if (!cp.isEmpty() && !cp.matches("\\d{10}")) throw new IllegalArgumentException("Phone must be 10 digits.");
                if (cart.isEmpty()) throw new IllegalArgumentException("Cart is empty — add at least one item.");

                if (ct.isEmpty()) ct = "Takeaway";

                for (MenuItem m : cart) {
                    if (!m.decrementStock()) throw new IllegalArgumentException(m.getName() + " just went out of stock.");
                }

                Customer cust = new Customer(0, cn, cp, ct);
                Order order   = orderService.placeOrder(cust, new ArrayList<>(cart));
                log("Order #" + order.getOrderId() + " placed for " + cn);
                OrderPreparationThread.startPreparation(order);
                cart.clear();
                refreshCart(cartBox, totalLbl);
                custName.clear(); custPhone.clear(); custTable.clear();
                renderItems.run();
            } catch (IllegalArgumentException ex) {
                orderErr.setText("⚠  " + ex.getMessage());
            }
        });

        payBtn.setOnAction(e -> {
            navigateTo(buildPaymentsPage());
        });

        page.getChildren().addAll(hdr, custCard, split);
        VBox.setVgrow(split, Priority.ALWAYS);
        return page;
    }

    private VBox buildThreadDemoPage() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 32, 28, 32));

        VBox hdr = new VBox(4, heading("Live Order Simulation"),
                sub("Demonstrates thread synchronization — multiple users ordering simultaneously"));

        VBox card = new VBox(16);
        card.setStyle(cardCSS());

        Label infoLbl = new Label(
            "Click \"Launch Simulation\" to start 5 concurrent users each trying to order simultaneously.\n"
          + "The synchronized stock counter prevents overselling (race condition protection).");
        infoLbl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:12;");
        infoLbl.setWrapText(true);

        ComboBox<String> itemBox = new ComboBox<>();
        for (MenuItem m : menuService.getAllItems())
            itemBox.getItems().add(m.getItemId() + " — " + m.getName() + " (Stock: " + m.getStock() + ")");
        itemBox.getSelectionModel().selectFirst();
        itemBox.setStyle(inputCSS()); itemBox.setMaxWidth(340);

        TextField usersField = field("Number of simultaneous users  (e.g. 5)");
        usersField.setText("5");
        usersField.setMaxWidth(260);

        Label usersErr = new Label("");
        usersErr.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");

        TextArea simLog = new TextArea();
        simLog.setEditable(false);
        simLog.setPrefHeight(300);
        simLog.setStyle(monoCSS());
        simLog.setText("Simulation log will appear here...\n");

        Label resultLbl = new Label("");
        resultLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        resultLbl.setStyle("-fx-text-fill:" + AMBER + ";");

        Button launchBtn = new Button("🚀  Launch Simulation");
        launchBtn.setStyle(btnAmber() + "-fx-font-size:14;");

        launchBtn.setOnAction(e -> {
            usersErr.setText(""); resultLbl.setText("");
            int numUsers;
            try {
                String ut = usersField.getText().trim();
                if (ut.isEmpty()) throw new IllegalArgumentException("Enter number of users.");
                numUsers = Integer.parseInt(ut);
                if (numUsers < 2 || numUsers > 20)
                    throw new IllegalArgumentException("Users must be between 2 and 20.");
            } catch (NumberFormatException ex) {
                usersErr.setText("⚠  Must be a whole number.");
                return;
            } catch (IllegalArgumentException ex) {
                usersErr.setText("⚠  " + ex.getMessage());
                return;
            }

            String sel = itemBox.getValue();
            if (sel == null) { usersErr.setText("⚠  Select an item."); return; }
            int itemId = Integer.parseInt(sel.split(" ")[0]);
            MenuItem target = menuService.getItemById(itemId);
            if (target == null) { usersErr.setText("⚠  Item not found."); return; }

            simLog.clear();
            simLog.appendText("=== SIMULATION START ===\n");
            simLog.appendText("Item: " + target.getName() + "  |  Stock: " + target.getStock()
                    + "  |  Users: " + numUsers + "\n\n");

            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount    = new AtomicInteger(0);
            ExecutorService pool = Executors.newFixedThreadPool(numUsers);
            final int finalNumUsers = numUsers;

            for (int i = 1; i <= numUsers; i++) {
                final int userId = i;
                pool.submit(() -> {
                    String userName = "User-" + userId;
                    try {
                        Thread.sleep((long)(Math.random() * 200));
                    } catch (InterruptedException ignored) {}

                    boolean got = target.decrementStock();
                    Platform.runLater(() -> {
                        if (got) {
                            successCount.incrementAndGet();
                            simLog.appendText("[Thread " + Thread.currentThread().getName() + "] "
                                    + userName + " → ORDER SUCCESS  (Stock now: " + target.getStock() + ")\n");
                        } else {
                            failCount.incrementAndGet();
                            simLog.appendText("[Thread " + Thread.currentThread().getName() + "] "
                                    + userName + " → OUT OF STOCK  (Stock: " + target.getStock() + ")\n");
                        }

                        if (successCount.get() + failCount.get() == finalNumUsers) {
                            simLog.appendText("\n=== SIMULATION COMPLETE ===\n");
                            simLog.appendText("✔ Successful orders : " + successCount.get() + "\n");
                            simLog.appendText("✖ Rejected (no stock): " + failCount.get() + "\n");
                            resultLbl.setText("✔ Done — " + successCount.get() + " orders placed, "
                                    + failCount.get() + " blocked. Stock never went negative (sync works).");
                            log("Thread sim complete: " + successCount.get() + " success, " + failCount.get() + " failed.");
                        }
                    });
                });
            }
            pool.shutdown();
        });

        card.getChildren().addAll(sLbl("Simulation Setup"), div(), infoLbl,
                fLbl("Select Menu Item"), itemBox,
                fLbl("Simultaneous Users"), usersField, usersErr,
                launchBtn, sLbl("Output"), simLog, resultLbl);

        page.getChildren().addAll(hdr, card);
        return page;
    }

    private VBox buildStockPage() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 32, 28, 32));

        VBox hdr = new VBox(4, heading("Stock Manager"),
                sub("Update item availability and restock quantities"));

        VBox card = new VBox(14);
        card.setStyle(cardCSS());

        VBox stockList = new VBox(8);
        Label stockErr = new Label("");
        stockErr.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;");
        Label stockOk = new Label("");
        stockOk.setStyle("-fx-text-fill:" + VEG + "; -fx-font-size:12;");

        final Runnable[] renderStock = new Runnable[1];
        renderStock[0] = () -> {
            stockList.getChildren().clear();
            for (MenuItem m : menuService.getAllItems()) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(10, 14, 10, 14));
                row.setStyle("-fx-background-color:" + CARD + "; -fx-border-color:" + BORDER + ";"
                           + "-fx-border-radius:8; -fx-background-radius:8;");

                Label dot  = vegDot(m.isVeg());
                Label name = new Label(m.getName());
                name.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:13;");
                name.setMinWidth(160);

                String sc = m.getStock() > 5 ? VEG : m.getStock() > 0 ? WARN : NONVEG;
                Label stockLbl = new Label(m.isAvailable() ? m.getStock() + " in stock" : "OUT OF STOCK");
                stockLbl.setStyle("-fx-text-fill:" + sc + "; -fx-font-size:12; -fx-font-weight:bold;");
                stockLbl.setMinWidth(110);

                Region spc = new Region(); HBox.setHgrow(spc, Priority.ALWAYS);

                TextField qty = new TextField("10");
                qty.setStyle(inputCSS() + "-fx-max-width:80;");
                qty.setMaxWidth(80);

                Button addStock = new Button("+ Restock");
                addStock.setStyle(btnSuccess() + "-fx-font-size:11; -fx-padding:7 12;");
                Button setZero  = new Button("Mark Out");
                setZero.setStyle(btnDanger() + "-fx-font-size:11; -fx-padding:7 12;");
                Button removeBtn = new Button("🗑 Remove");
                removeBtn.setStyle(btnDanger() + "-fx-font-size:11; -fx-padding:7 12;");

                final MenuItem fm = m;
                addStock.setOnAction(e -> {
                    stockErr.setText(""); stockOk.setText("");
                    try {
                        String qt = qty.getText().trim();
                        if (qt.isEmpty()) throw new IllegalArgumentException("Enter quantity to add.");
                        int q;
                        try { q = Integer.parseInt(qt); }
                        catch (NumberFormatException ex) { throw new IllegalArgumentException("Quantity must be a whole number."); }
                        if (q <= 0) throw new IllegalArgumentException("Quantity must be greater than 0.");
                        fm.setStock(fm.getStock() + q);
                        stockOk.setText("✔  Added " + q + " to " + fm.getName());
                        log("Restocked " + fm.getName() + " by " + q);
                        renderStock[0].run();
                    } catch (IllegalArgumentException ex) { stockErr.setText("⚠  " + ex.getMessage()); }
                });
                setZero.setOnAction(e -> {
                    fm.setStock(0);
                    stockOk.setText("✔  " + fm.getName() + " marked as out of stock.");
                    log(fm.getName() + " set to out of stock.");
                    renderStock[0].run();
                });

                removeBtn.setOnAction(e -> {
                    if (menuService.removeItem(fm.getItemId())) {
                        stockOk.setText("✔  " + fm.getName() + " removed from menu.");
                        log(fm.getName() + " removed from menu.");
                        renderStock[0].run();
                    } else {
                        stockErr.setText("⚠  Unable to remove " + fm.getName() + ".");
                    }
                });

                row.getChildren().addAll(dot, name, stockLbl, spc, qty, addStock, setZero, removeBtn);
                stockList.getChildren().add(row);
            }
        };
        renderStock[0].run();

        ScrollPane sp = new ScrollPane(stockList);
        sp.setFitToWidth(true); sp.setPrefHeight(450);
        sp.setStyle("-fx-background-color:transparent; -fx-background:" + BG + ";");

        card.getChildren().addAll(sLbl("All Items"), div(), sp, stockErr, stockOk);
        page.getChildren().addAll(hdr, card);
        return page;
    }

    private VBox buildPaymentsPage() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(28, 32, 28, 32));
        page.setMaxWidth(860);

        VBox hdr = new VBox(4, heading("Payments"), sub("Select a pending order and process payment"));

        VBox pendingCard = new VBox(12);
        pendingCard.setStyle(cardCSS());

        VBox pendingList = new VBox(8);
        pendingList.setStyle("-fx-background-color:#0C0A08; -fx-border-color:" + BORDER + ";"
                           + "-fx-border-radius:8; -fx-background-radius:8; -fx-min-height:120;");
        pendingList.setPadding(new Insets(10));

        VBox payPanel = new VBox(14);
        payPanel.setStyle(cardCSS2());
        payPanel.setVisible(false);
        payPanel.setManaged(false);

        Label selLbl  = new Label(""); selLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        selLbl.setStyle("-fx-text-fill:" + TEXT + ";");
        Label amtLbl  = new Label(""); amtLbl.setStyle("-fx-text-fill:" + AMBER + "; -fx-font-size:28; -fx-font-weight:bold;");
        Label resLbl  = new Label(""); resLbl.setStyle("-fx-font-size:14; -fx-font-weight:bold;");

        Button cashBtn = new Button("💵  Cash");    cashBtn.setStyle(btnSuccess() + "-fx-min-width:130;");
        Button upiBtn  = new Button("📱  UPI");     upiBtn.setStyle(btnBlue()    + "-fx-min-width:130;");
        Button cardBtn = new Button("💳  Card");    cardBtn.setStyle(btnPurple() + "-fx-min-width:130;");
        HBox payBtns   = new HBox(12, cashBtn, upiBtn, cardBtn);

        payPanel.getChildren().addAll(sLbl("Process Payment"), div(), selLbl, amtLbl,
                sLbl("Choose Method"), payBtns, resLbl);
        payPanel.setPadding(new Insets(18));

        final Order[] selOrder = {null};

        Runnable refresh = () -> {
            pendingList.getChildren().clear();
            boolean any = false;
            for (Order o : orderService.getAllOrders()) {
                if (o.isPaid()) continue;
                any = true;
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(10, 14, 10, 14));
                String base2  = "-fx-background-color:" + CARD + "; -fx-border-color:" + BORDER + ";"
                             + "-fx-border-radius:8; -fx-background-radius:8; -fx-cursor:hand;";
                String hover2 = "-fx-background-color:" + CARD2 + "; -fx-border-color:" + AMBER2 + ";"
                             + "-fx-border-radius:8; -fx-background-radius:8; -fx-cursor:hand;";
                row.setStyle(base2);
                row.setOnMouseEntered(ev -> row.setStyle(hover2));
                row.setOnMouseExited( ev -> row.setStyle(base2));

                Label id    = new Label("Order #" + o.getOrderId());
                id.setStyle("-fx-text-fill:" + AMBER + "; -fx-font-weight:bold; -fx-font-size:13;");
                Label cust  = new Label(o.getCustomer().getName());
                cust.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:13;");
                Region spc  = new Region(); HBox.setHgrow(spc, Priority.ALWAYS);
                Label items = new Label(o.getOrderedItems().size() + " items");
                items.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11;");
                Label amt   = new Label("₹" + String.format("%.2f", o.calculateTotal()));
                amt.setStyle("-fx-text-fill:" + AMBER + "; -fx-font-weight:bold; -fx-font-size:14;");
                row.getChildren().addAll(id, cust, spc, items, amt, badge("PENDING", "#3A1A18", NONVEG));

                final Order fo = o;
                row.setOnMouseClicked(ev -> {
                    selOrder[0] = fo;
                    selLbl.setText("Order #" + fo.getOrderId() + " — " + fo.getCustomer().getName()
                            + "  (Table: " + fo.getCustomer().getTableNumber() + ")");
                    amtLbl.setText("₹" + String.format("%.2f", fo.calculateTotal()));
                    resLbl.setText("");
                    payPanel.setVisible(true); payPanel.setManaged(true);
                });
                pendingList.getChildren().add(row);
            }
            if (!any) {
                pendingList.getChildren().add(new Label("No pending payments") {{
                    setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:12;"); }});
                payPanel.setVisible(false); payPanel.setManaged(false);
            }
        };
        refresh.run();

        cashBtn.setOnAction(e -> {
            if (selOrder[0] == null) return;
            orderService.processPayment(selOrder[0].getOrderId(), "Cash");
            resLbl.setText("\u2714  Cash received — PAID");
            resLbl.setStyle("-fx-font-size:14; -fx-font-weight:bold; -fx-text-fill:" + VEG + ";");
            log("Order #" + selOrder[0].getOrderId() + " paid via Cash");
            selOrder[0] = null; refresh.run();
        });
        upiBtn.setOnAction(e -> {
            if (selOrder[0] == null) return;
            if (showUpiDialog(selOrder[0])) {
                resLbl.setText("\u2714  UPI confirmed — PAID");
                resLbl.setStyle("-fx-font-size:14; -fx-font-weight:bold; -fx-text-fill:" + VEG + ";");
                log("Order #" + selOrder[0].getOrderId() + " paid via UPI");
                selOrder[0] = null; refresh.run();
            }
        });
        cardBtn.setOnAction(e -> {
            if (selOrder[0] == null) return;
            if (showCardDialog(selOrder[0])) {
                resLbl.setText("\u2714  Card charged — PAID");
                resLbl.setStyle("-fx-font-size:14; -fx-font-weight:bold; -fx-text-fill:" + VEG + ";");
                log("Order #" + selOrder[0].getOrderId() + " paid via Card");
                selOrder[0] = null; refresh.run();
            }
        });

        Button refreshBtn = new Button("\u21bb Refresh");
        refreshBtn.setStyle(btnGhost() + "-fx-font-size:11;");
        refreshBtn.setOnAction(e -> refresh.run());

        Button historyBtn = new Button("📂  View History");
        historyBtn.setStyle(btnBlue() + "-fx-font-size:11;");
        historyBtn.setOnAction(e -> navigateTo(buildHistoryPage()));

        pendingCard.getChildren().addAll(
                new HBox(10, sLbl("Pending Orders"), new Region(), refreshBtn, historyBtn), div(), pendingList);
        pendingCard.setPadding(new Insets(18));

        page.getChildren().addAll(hdr, pendingCard, payPanel);
        return page;
    }

    private boolean showUpiDialog(Order order) {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("UPI — Order #" + order.getOrderId());
        VBox root = new VBox(18);
        root.setPadding(new Insets(28)); root.setStyle("-fx-background-color:" + SURFACE + ";");
        root.setAlignment(Pos.CENTER); root.setPrefWidth(380);

        Label title = new Label("Scan & Pay via UPI");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill:" + AMBER + ";");
        Label amt = new Label("₹" + String.format("%.2f", order.calculateTotal()));
        amt.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:16; -fx-font-weight:bold;");

        StackPane qrHolder = new StackPane();
        qrHolder.setMinSize(220, 220); qrHolder.setMaxSize(220, 220);
        qrHolder.setStyle("-fx-background-color:" + CARD + "; -fx-border-color:" + BORDER + ";"
                        + "-fx-border-radius:10; -fx-background-radius:10;");

        if (qrFile.exists()) {
            try {
                Image img = new Image(new FileInputStream(qrFile), 200, 200, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(200); iv.setFitHeight(200); iv.setPreserveRatio(true);
                qrHolder.getChildren().add(iv);
            } catch (Exception ex) {
                qrHolder.getChildren().add(new Label("Cannot load qr.png") {{ setStyle("-fx-text-fill:" + MUTED + ";"); }});
            }
        } else {
            VBox ph = new VBox(8); ph.setAlignment(Pos.CENTER);
            Label qi = new Label("\ud83d\udcf1"); qi.setStyle("-fx-font-size:46;");
            Label ht = new Label("Place qr.png in\nproject root folder.");
            ht.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11; -fx-text-alignment:center;");
            ph.getChildren().addAll(qi, ht);
            qrHolder.getChildren().add(ph);
        }

        Label hint = new Label("Ask the customer to scan and pay");
        hint.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11;");

        final boolean[] ok = {false};
        Button confirmBtn = new Button("\u2714  Confirm Payment Received");
        confirmBtn.setStyle(btnSuccess() + "-fx-min-width:240;");
        Button cancelBtn  = new Button("Cancel"); cancelBtn.setStyle(btnGhost());
        confirmBtn.setOnAction(e -> { orderService.processPayment(order.getOrderId(), "UPI"); ok[0] = true; d.close(); });
        cancelBtn.setOnAction(e -> d.close());

        HBox br = new HBox(10, confirmBtn, cancelBtn); br.setAlignment(Pos.CENTER);
        root.getChildren().addAll(title, amt, qrHolder, hint, br);
        d.setScene(new Scene(root)); d.showAndWait();
        return ok[0];
    }

    private boolean showCardDialog(Order order) {
        Stage d = new Stage();
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Card Payment — Order #" + order.getOrderId());
        VBox root = new VBox(13);
        root.setPadding(new Insets(28)); root.setStyle("-fx-background-color:" + SURFACE + ";");
        root.setPrefWidth(440);

        Label title = new Label("Card Payment");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill:" + PURPLE + ";");
        Label amt = new Label("Amount: ₹" + String.format("%.2f", order.calculateTotal()));
        amt.setStyle("-fx-text-fill:" + AMBER + "; -fx-font-size:15; -fx-font-weight:bold;");

        TextField cardNum = field("Card Number (16 digits)"); cardNum.setMaxWidth(Double.MAX_VALUE);
        TextField cardName= field("Cardholder Name");         cardName.setMaxWidth(Double.MAX_VALUE);
        TextField expiry  = field("Expiry  MM/YY");           expiry.setPrefWidth(140);
        PasswordField cvv = new PasswordField(); cvv.setPromptText("CVV"); cvv.setStyle(inputCSS()); cvv.setPrefWidth(100);
        HBox exRow = new HBox(12, expiry, cvv);

        Label errLbl = new Label(""); errLbl.setStyle("-fx-text-fill:" + NONVEG + "; -fx-font-size:12;"); errLbl.setWrapText(true);

        final boolean[] ok = {false};
        Button payBtn = new Button("\ud83d\udcb3  Charge ₹" + String.format("%.2f", order.calculateTotal()));
        payBtn.setStyle(btnPurple() + "-fx-min-width:240;");
        Button cancelBtn = new Button("Cancel"); cancelBtn.setStyle(btnGhost());

        payBtn.setOnAction(e -> {
            errLbl.setText("");
            try {
                String cn  = cardNum.getText().replaceAll("\\s+", "");
                String nm  = cardName.getText().trim();
                String exp = expiry.getText().trim();
                String cv  = cvv.getText().trim();
                if (!cn.matches("\\d{16}"))                   throw new IllegalArgumentException("Card number must be exactly 16 digits.");
                if (nm.isEmpty())                              throw new IllegalArgumentException("Cardholder name is required.");
                if (!nm.matches("[a-zA-Z .]+"))               throw new IllegalArgumentException("Name must contain only letters.");
                if (!exp.matches("(0[1-9]|1[0-2])/\\d{2}"))  throw new IllegalArgumentException("Expiry must be MM/YY format (e.g. 08/27).");
                if (!cv.matches("\\d{3,4}"))                   throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
                orderService.processPayment(order.getOrderId(), "Card");
                ok[0] = true; d.close();
            } catch (IllegalArgumentException ex) { errLbl.setText("⚠  " + ex.getMessage()); }
        });
        cancelBtn.setOnAction(e -> d.close());

        HBox br = new HBox(10, payBtn, cancelBtn);
        Label sec = new Label("\ud83d\udd12  Card details are not stored.");
        sec.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:10;");

        root.getChildren().addAll(title, amt, new Separator(),
                fLbl("Card Number"), cardNum, fLbl("Cardholder Name"), cardName,
                fLbl("Expiry / CVV"), exRow, errLbl, br, sec);
        d.setScene(new Scene(root)); d.showAndWait();
        return ok[0];
    }

    private VBox buildHistoryPage() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(28, 32, 28, 32));
        page.setMaxWidth(860);

        VBox hdr = new VBox(4, heading("Order History"), sub("Review all orders · Load saved receipts"));

        int total  = orderService.getAllOrders().size();
        long paid  = orderService.getAllOrders().stream().filter(Order::isPaid).count();

        HBox stats = new HBox(14,
            statCard("Total",   String.valueOf(total),       AMBER),
            statCard("Paid",    String.valueOf(paid),        VEG),
            statCard("Pending", String.valueOf(total - paid), NONVEG));

        Button activeBtn = new Button("▶  All Orders"); activeBtn.setStyle(btnAmber());
        Button fileBtn   = new Button("📂  Load File"); fileBtn.setStyle(btnGhost());
        HBox btnRow = new HBox(12, activeBtn, fileBtn);

        TextArea area = new TextArea();
        area.setEditable(false); area.setPrefHeight(340); area.setStyle(monoCSS());
        activeBtn.setOnAction(e -> { area.setText(orderService.getAllOrdersDisplay()); log("Orders loaded."); });
        fileBtn.setOnAction(e   -> { area.setText(FileHandler.loadOrdersFromTextFile()); log("File loaded."); });

        VBox card = new VBox(14);
        card.setStyle(cardCSS());
        card.getChildren().addAll(sLbl("Records"), div(), btnRow, area);

        page.getChildren().addAll(hdr, stats, card);
        return page;
    }

    private void refreshCart(VBox cartBox, Label totalLbl) {
        cartBox.getChildren().clear();
        if (cart.isEmpty()) {
            Label e = new Label("Cart is empty");
            e.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:12; -fx-padding:10 0;");
            cartBox.getChildren().add(e);
            totalLbl.setText("Total:  ₹0.00");
            return;
        }
        double total = 0;
        for (int i = 0; i < cart.size(); i++) {
            MenuItem m = cart.get(i);
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(7, 10, 7, 10));
            row.setStyle("-fx-border-color:" + BORDER + "; -fx-border-width:0 0 1 0;");
            Label dot = vegDot(m.isVeg());
            Label nl  = new Label(m.getName()); nl.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:12;"); nl.setMaxWidth(120);
            Region spc = new Region(); HBox.setHgrow(spc, Priority.ALWAYS);
            Label pl  = new Label("₹" + String.format("%.2f", m.getPrice()));
            pl.setStyle("-fx-text-fill:" + AMBER + "; -fx-font-weight:bold; -fx-font-size:12;");
            pl.setMinWidth(58); pl.setAlignment(Pos.CENTER_RIGHT);
            Button rm = new Button("×");
            rm.setStyle("-fx-background-color:transparent; -fx-text-fill:" + NONVEG + ";"
                    + "-fx-font-size:16; -fx-font-weight:bold; -fx-cursor:hand; -fx-padding:0 4;");
            final int idx = i;
            rm.setOnAction(e -> { cart.remove(idx); refreshCart(cartBox, totalLbl); });
            row.getChildren().addAll(dot, nl, spc, pl, rm);
            cartBox.getChildren().add(row);
            total += m.getPrice();
        }
        totalLbl.setText("Total:  ₹" + String.format("%.2f", total));
    }

    private VBox statCard(String title, String value, String accent) {
        VBox c = new VBox(3);
        c.setAlignment(Pos.CENTER_LEFT);
        c.setPadding(new Insets(16, 22, 16, 22));
        c.setStyle("-fx-background-color:" + CARD + "; -fx-border-color:" + accent + ";"
                 + "-fx-border-width:0 0 0 3; -fx-border-radius:0 10 10 0; -fx-background-radius:10;");
        c.setPrefWidth(170);
        Label val = new Label(value);
        val.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        val.setStyle("-fx-text-fill:" + accent + ";");
        Label lbl = new Label(title);
        lbl.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11;");
        c.getChildren().addAll(val, lbl);
        HBox.setHgrow(c, Priority.ALWAYS);
        return c;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
