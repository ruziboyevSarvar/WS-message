package uz.dasturlash.authtest;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

public class ContactCell extends ListCell<ChatView.Contact> {
    @Override
    protected void updateItem(ChatView.Contact item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setGraphic(null);
            setText(null);
            return;
        }

        HBox root = new HBox(10);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(8, 10, 8, 10));
        root.setStyle(isSelected()
                ? "-fx-background-color: #1B2B4C; -fx-background-radius: 12; -fx-border-color: #2F6BFF; -fx-border-radius: 12;"
                : "-fx-background-color: #111A2E; -fx-background-radius: 12;");

        StackPane avatar = new StackPane();
        Circle circle = new Circle(20);
        circle.setStyle("-fx-fill: #243553;");
        SVGPath personIcon = new SVGPath();
        personIcon.setContent("M12 12c2.8 0 5-2.2 5-5s-2.2-5-5-5-5 2.2-5 5 2.2 5 5 5zm0 2c-4 0-8 2-8 5v1h16v-1c0-3-4-5-8-5z");
        personIcon.setScaleX(0.7);
        personIcon.setScaleY(0.7);
        personIcon.setStyle("-fx-fill: #DCE6FF;");
        avatar.getChildren().addAll(circle, personIcon);

        Label name = new Label(item.getName());
        name.setStyle("-fx-text-fill: #F8FAFF; -fx-font-size: 14px; -fx-font-weight: 700;");
        Label preview = new Label(item.getLastPreview());
        preview.setStyle("-fx-text-fill: #97A6C4; -fx-font-size: 12px;");
        preview.setTextOverrun(OverrunStyle.ELLIPSIS);
        preview.setMaxWidth(150);
        VBox center = new VBox(3, name, preview);
        center.setMinWidth(0);
        HBox.setHgrow(center, Priority.ALWAYS);

        Label time = new Label(item.getLastTime());
        time.setStyle("-fx-text-fill: #97A6C4; -fx-font-size: 11px;");
        time.setMinWidth(34);
        time.setAlignment(Pos.CENTER_RIGHT);

        VBox right = new VBox(6);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(44);
        right.getChildren().add(time);
        if (item.getUnreadCount() > 0) {
            Label unread = new Label(String.valueOf(item.getUnreadCount()));
            unread.setStyle("-fx-background-color: #2F6BFF; -fx-text-fill: #FFFFFF; -fx-font-size: 11px; -fx-font-weight: 700; -fx-background-radius: 999; -fx-padding: 2 7 2 7;");
            right.getChildren().add(unread);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        root.getChildren().addAll(avatar, center, spacer, right);
        setText(null);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        setStyle("-fx-background-color: transparent; -fx-padding: 3 6 3 6;");
        setGraphic(root);
    }
}
