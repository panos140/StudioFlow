package studioflow;

import javafx.animation.*;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Main extends Application {
    private Label nowPlaying;
    private Label elapsed;
    private ProgressBar progress;
    private Timeline clock;
    private int trackIndex = 0;
    private final String[] tracks = {"Evening News Theme", "City Drive - Instrumental", "Station Ident 01", "Weather Update Bed", "Late Night Mix"};

    @Override public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(buildHeader());
        root.setLeft(buildSidebar());
        root.setCenter(buildWorkspace());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1280, 780);
        scene.getStylesheets().add(getClass().getResource("/studioflow/styles/studio.css").toExternalForm());
        stage.setTitle("StudioFlow | Broadcast Automation");
        stage.setMinWidth(1050); stage.setMinHeight(680);
        stage.setScene(scene); stage.show();
        animateEntrance(root);
        startClock();
    }

    private HBox buildHeader() {
        Label brand = new Label("STUDIOFLOW"); brand.getStyleClass().add("brand");
        Label edition = new Label("BROADCAST AUTOMATION"); edition.getStyleClass().add("eyebrow");
        VBox branding = new VBox(3, brand, edition);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label onAir = new Label("●  ON AIR"); onAir.getStyleClass().add("on-air");
        Label clockLabel = new Label("--:--:--"); clockLabel.getStyleClass().add("header-clock"); clockLabel.setId("clockLabel");
        HBox right = new HBox(22, onAir, clockLabel); right.setAlignment(Pos.CENTER);
        HBox header = new HBox(24, branding, spacer, right); header.setAlignment(Pos.CENTER_LEFT); header.setPadding(new Insets(15, 22, 15, 22)); header.getStyleClass().add("header");
        return header;
    }

    private VBox buildSidebar() {
        VBox side = new VBox(9); side.getStyleClass().add("sidebar"); side.setPadding(new Insets(22, 13, 18, 13)); side.setPrefWidth(205);
        Label section = new Label("WORKSPACE"); section.getStyleClass().add("section-label");
        side.getChildren().addAll(section, nav("▦", "Studio", true), nav("♫", "Media Library", false), nav("▤", "Playlists", false), nav("◷", "Scheduler", false), nav("▣", "Logs & Reports", false));
        Region push = new Region(); VBox.setVgrow(push, Priority.ALWAYS);
        Label system = new Label("SYSTEM STATUS"); system.getStyleClass().add("section-label");
        Label status = new Label("●  PLAYOUT ENGINE READY"); status.getStyleClass().add("system-ready");
        side.getChildren().addAll(push, system, status);
        return side;
    }
    private Button nav(String icon, String name, boolean active) {
        Button b = new Button(icon + "     " + name); b.getStyleClass().add("nav-button"); if (active) b.getStyleClass().add("nav-active");
        b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT);
        b.setOnAction(e -> { for (var n : b.getParent().getChildrenUnmodifiable()) if (n instanceof Button x) x.getStyleClass().remove("nav-active"); b.getStyleClass().add("nav-active"); });
        return b;
    }

    private VBox buildWorkspace() {
        VBox content = new VBox(17); content.setPadding(new Insets(22)); content.getStyleClass().add("workspace");
        HBox titleRow = new HBox(); titleRow.setAlignment(Pos.CENTER_LEFT);
        VBox title = new VBox(4, heading("Studio Control"), subheading("Live playout overview and programme control"));
        Region push = new Region(); HBox.setHgrow(push, Priority.ALWAYS);
        Button load = new Button("＋  IMPORT MEDIA"); load.getStyleClass().add("accent-button");
        load.setOnAction(e -> { Alert a = new Alert(Alert.AlertType.INFORMATION, "Media import is a placeholder in this interface demo."); a.setHeaderText("Import Media"); a.showAndWait(); });
        titleRow.getChildren().addAll(title, push, load);

        HBox deckRow = new HBox(16, buildPlayerCard(), buildNextCard());
        HBox.setHgrow(deckRow.getChildren().get(0), Priority.ALWAYS); HBox.setHgrow(deckRow.getChildren().get(1), Priority.ALWAYS);
        VBox playlist = buildPlaylist(); VBox.setVgrow(playlist, Priority.ALWAYS);
        content.getChildren().addAll(titleRow, deckRow, playlist);
        return content;
    }

    private VBox buildPlayerCard() {
        VBox card = new VBox(13); card.getStyleClass().add("panel"); card.setPadding(new Insets(18));
        HBox top = new HBox(); top.setAlignment(Pos.CENTER_LEFT); top.getChildren().addAll(panelTitle("PROGRAMME OUTPUT")); Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS); Label live = new Label("PLAYING"); live.getStyleClass().add("playing-pill"); top.getChildren().addAll(s, live);
        nowPlaying = new Label(tracks[0]); nowPlaying.getStyleClass().add("track-title");
        Label artist = new Label("STUDIOFLOW DEMO  •  MAIN PLAYOUT"); artist.getStyleClass().add("muted-small");
        progress = new ProgressBar(0.38); progress.setMaxWidth(Double.MAX_VALUE); progress.getStyleClass().add("play-progress");
        HBox times = new HBox(); elapsed = new Label("01:24"); Label duration = new Label("03:42"); elapsed.getStyleClass().add("time-label"); duration.getStyleClass().add("time-label"); Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS); times.getChildren().addAll(elapsed, gap, duration);
        HBox controls = new HBox(10); controls.setAlignment(Pos.CENTER);
        Button previous = controlButton("Ⅱ"); Button stop = controlButton("■"); Button play = new Button("▶"); play.getStyleClass().add("play-button"); Button next = controlButton("▶| ");
        previous.setOnAction(e -> changeTrack(-1)); next.setOnAction(e -> changeTrack(1)); stop.setOnAction(e -> { progress.setProgress(0); elapsed.setText("00:00"); }); play.setOnAction(e -> pulse(play));
        controls.getChildren().addAll(previous, stop, play, next);
        card.getChildren().addAll(top, nowPlaying, artist, progress, times, controls);
        return card;
    }
    private VBox buildNextCard() {
        VBox card = new VBox(13); card.getStyleClass().add("panel"); card.setPadding(new Insets(18));
        Label heading = panelTitle("UP NEXT");
        Label time = new Label("14:30:00"); time.getStyleClass().add("next-time");
        Label programme = new Label("Afternoon Magazine"); programme.getStyleClass().add("track-title");
        Label detail = new Label("LIVE PROGRAMME  •  60 MIN"); detail.getStyleClass().add("muted-small");
        Separator line = new Separator();
        HBox meta = new HBox(); Label source = new Label("SCHEDULED ITEM"); source.getStyleClass().add("muted-small"); Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); Label state = new Label("READY"); state.getStyleClass().add("ready-pill"); meta.getChildren().addAll(source,r,state);
        card.getChildren().addAll(heading, time, programme, detail, line, meta); return card;
    }

    private VBox buildPlaylist() {
        VBox box = new VBox(11); box.getStyleClass().add("panel"); box.setPadding(new Insets(17));
        HBox head = new HBox(); head.setAlignment(Pos.CENTER_LEFT); Label title = panelTitle("PLAYLIST / CART WALL"); Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); Label count = new Label("5 ITEMS"); count.getStyleClass().add("muted-small"); head.getChildren().addAll(title,r,count);
        TableView<String> table = new TableView<>(); table.setItems(FXCollections.observableArrayList(tracks)); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN); table.setPrefHeight(220); table.setPlaceholder(new Label("No media loaded"));
        TableColumn<String,String> name = new TableColumn<>("TITLE"); name.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()));
        TableColumn<String,String> type = new TableColumn<>("TYPE"); type.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().contains("Ident") ? "STATION ID" : "AUDIO")); type.setMaxWidth(120);
        TableColumn<String,String> duration = new TableColumn<>("DURATION"); duration.setCellValueFactory(d -> new SimpleStringProperty("03:42")); duration.setMaxWidth(100);
        TableColumn<String,String> state = new TableColumn<>("STATUS"); state.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().equals(tracks[trackIndex]) ? "▶  CURRENT" : "QUEUED")); state.setMaxWidth(130);
        table.getColumns().addAll(name,type,duration,state); table.getSelectionModel().selectedItemProperty().addListener((o,old,v)->{ if(v!=null){ trackIndex=java.util.Arrays.asList(tracks).indexOf(v); nowPlaying.setText(v); } });
        box.getChildren().addAll(head, table); return box;
    }

    private HBox buildStatusBar() {
        Label left = new Label("●  ENGINE READY"); left.getStyleClass().add("system-ready");
        Label center = new Label("AUDIO DEVICE: DEFAULT OUTPUT"); center.getStyleClass().add("muted-small");
        Label right = new Label("STUDIOFLOW 1.0.0  |  DEMO MODE"); right.getStyleClass().add("muted-small");
        Region a = new Region(); HBox.setHgrow(a,Priority.ALWAYS); Region b = new Region(); HBox.setHgrow(b,Priority.ALWAYS);
        HBox bar = new HBox(12,left,a,center,b,right); bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(10,18,10,18)); bar.getStyleClass().add("status-bar"); return bar;
    }

    private void startClock() {
        Label clockLabel = (Label) ((BorderPane) nowPlaying.getScene().getRoot()).getTop().lookup("#clockLabel");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss");
        clock = new Timeline(new KeyFrame(Duration.ZERO, e -> clockLabel.setText(LocalTime.now().format(f))), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE); clock.play();
    }
    private void changeTrack(int amount) { trackIndex = Math.floorMod(trackIndex + amount, tracks.length); nowPlaying.setText(tracks[trackIndex]); progress.setProgress(0.12); elapsed.setText("00:26"); }
    private void pulse(Button button) { ScaleTransition s = new ScaleTransition(Duration.millis(120),button); s.setFromX(1);s.setFromY(1);s.setToX(1.08);s.setToY(1.08);s.setAutoReverse(true);s.setCycleCount(2);s.play(); }
    private void animateEntrance(Region root) { root.setOpacity(0); FadeTransition f = new FadeTransition(Duration.millis(650),root); f.setFromValue(0);f.setToValue(1);f.play(); }
    private Label heading(String t) { Label l=new Label(t);l.getStyleClass().add("page-title");return l; }
    private Label subheading(String t) { Label l=new Label(t);l.getStyleClass().add("muted-small");return l; }
    private Label panelTitle(String t) { Label l=new Label(t);l.getStyleClass().add("panel-title");return l; }
    private Button controlButton(String t) { Button b=new Button(t);b.getStyleClass().add("control-button");return b; }
    public static void main(String[] args) { launch(args); }
}
